# OdontoSys

Sistema acadêmico de gestão de clínicas odontológicas de pequeno porte, desenvolvido na disciplina de Construção de Software — Engenharia de Software, Universidade Estadual de Maringá (UEM).

**Autor:** Eduardo Medeiros Lorenceti.

## Funcionalidades do MVP

- Recepção: cadastro, pesquisa e edição de pacientes; cadastro, inativação e reativação de dentistas; agenda geral, agendamento, reagendamento e cancelamento.
- Dentista: agenda individual, consulta cadastral, registro de evoluções e acesso ao histórico clínico.
- Autenticação por e-mail e senha, autorização por perfil, BCrypt e bloqueio de contas inativas.
- Consultas de 30 minutos em dias úteis, das 08h às 18h; prevenção de duplicidades para o mesmo dentista e horário.
- Primeira evolução finaliza a consulta em uma transação; evoluções complementares preservam o histórico.

## Tecnologias e arquitetura

Java 21, Spring Boot 3.5.16, Spring MVC, Spring Security, Thymeleaf, CSS próprio, Spring Data JPA, Hibernate, PostgreSQL, Maven, JUnit 5 e H2 (testes).

Aplicação monolítica em camadas: navegador → Controller → Service → Repository → PostgreSQL. Thymeleaf renderiza as páginas no servidor; Spring Security controla o acesso.

## Pré-requisitos

- JDK 21 e JAVA_HOME configurado.
- Maven 3.6.3 ou superior.
- PostgreSQL local em execução (porta padrão 5432).
- Git para clonar o projeto.

## Execução local — guia para avaliação (Windows / PowerShell)

### 1. Preparar o ambiente

Instale Java JDK 21, Maven, Git e PostgreSQL (com pgAdmin, se desejar). Verifique no PowerShell:

```powershell
java -version
mvn -version
git --version
Get-Service *postgres*
```

O Maven deve utilizar o JDK 21 e o serviço do PostgreSQL deve estar em execução.

### 2. Clonar o projeto

```powershell
git clone https://github.com/duzinMLo/odontosys.git
cd odontosys
```

Caso o repositório seja privado, utilize uma conta GitHub autorizada. Execute os demais comandos na raiz do projeto, onde se encontra o `pom.xml`.

### 3. Criar o banco de dados

No pgAdmin, conecte-se ao servidor local. Abra o Query Tool no banco `postgres` e execute (somente se o banco ainda não existir):

```sql
CREATE DATABASE odontosys;
```

Utilize um banco vazio de avaliação e uma conta com permissão de criar tabelas e índices. A porta padrão é 5432.

### 4. Configurar as variáveis de ambiente

Copie o arquivo de exemplo:

```powershell
Copy-Item .env.example .env
```

Abra `.env` em um editor e substitua os valores de senha pelos valores locais. O conteúdo esperado é:

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/odontosys
DB_USER=postgres
DB_PASSWORD=ALTERE_AQUI
ODONTO_ADMIN_EMAIL=recepcao@odontosys.local
ODONTO_ADMIN_PASSWORD=Odonto@Teste123
```

`DB_PASSWORD` deve ser a senha do usuário PostgreSQL da máquina do avaliador. A senha da recepção é apenas um exemplo acadêmico; pode ser substituída por outra de pelo menos oito caracteres e no máximo 72 bytes em UTF-8. Não utilize aspas em torno dos valores no `.env`.

**Importante:** o Spring Boot não carrega automaticamente o `.env` nesta configuração. Importe as variáveis para a sessão atual do PowerShell:

```powershell
Get-Content .env | ForEach-Object {
    if ($_ -match '^\s*([^#=\s]+)\s*=(.*)$') {
        [Environment]::SetEnvironmentVariable(
            $matches[1], $matches[2].Trim(), 'Process'
        )
    }
}
```

Repita a importação sempre que abrir um novo terminal. Não publique o `.env` no GitHub.

### 5. Executar os testes e iniciar a aplicação

```powershell
mvn test
mvn spring-boot:run
```

A primeira execução pode levar mais tempo devido ao download de dependências. O Hibernate cria as tabelas automaticamente. Aguarde a mensagem `Started OdontoSysApplication` e mantenha o terminal aberto.

### 6. Criar o índice de integridade (obrigatório para cada banco novo)

Depois de iniciar a aplicação pela primeira vez, abra o Query Tool do pgAdmin conectado ao banco **odontosys** e execute o conteúdo de `docs/database/V001__integridade_agenda.sql`.

Confira o índice:

```sql
SELECT indexname, indexdef
FROM pg_indexes
WHERE schemaname = 'public'
  AND tablename = 'consultas'
  AND indexname = 'uk_consulta_agendada';
```

Deve retornar uma linha com o índice único parcial. Faça isso antes de testar a agenda. Não há necessidade de reiniciar a aplicação. As migrations são manuais; o Hibernate usa `ddl-auto=update`.

### 7. Acessar o sistema

Abra [http://localhost:8080](http://localhost:8080).

| Campo | Valor de exemplo |
|---|---|
| E-mail | `recepcao@odontosys.local` |
| Senha | `Odonto@Teste123` |

Utilize os valores efetivamente configurados no `.env`. A conta inicial é criada automaticamente somente se ainda não existir; alterar a variável de senha não redefine uma conta existente.

### 8. Roteiro rápido de avaliação

1. Entre como recepcionista e cadastre um paciente fictício (por exemplo, Paciente Teste, CPF 123.456.789-09, nascimento 15/05/2000, telefone 44999990000).
2. Pesquise o paciente por nome ou CPF e edite seus dados.
3. Cadastre um dentista fictício (por exemplo, Dentista Teste, CRO PR-TESTE-001, e-mail dentista@example.com e senha de teste própria).
4. Agende uma consulta futura em dia útil, em horário de 30 minutos entre 08h00 e 17h30. Tente duplicar o horário para o mesmo dentista; o sistema deve rejeitar. Teste também reagendamento e cancelamento.
5. Entre como dentista utilizando a conta recém-criada. Confira a agenda individual e o bloqueio das funcionalidades administrativas.
6. Registre uma evolução em uma consulta cujo horário já tenha iniciado. Confira a alteração para REALIZADA, registre um complemento e consulte o histórico clínico. Para preparar esse cenário sem esperar, somente em banco local fictício, pode-se ajustar a data de uma consulta de teste, conforme instruções abaixo.

**Cenário clínico opcional:** crie uma consulta futura pela interface e identifique seu ID com:

```sql
SELECT id, paciente_id, dentista_id, data_hora, status
FROM consultas ORDER BY id DESC;
```

Substitua `123` pelo ID da consulta fictícia escolhida e ajuste para um horário passado livre:

```sql
UPDATE consultas
SET data_hora = CURRENT_DATE - INTERVAL '3 days' + TIME '09:00'
WHERE id = 123 AND status = 'AGENDADA'
RETURNING id, data_hora, status;
```

Confira que apenas o registro escolhido foi alterado. Se houver conflito de horário, escolha outro horário passado livre. Esse ajuste é apenas preparação de dados para avaliação; não é uma funcionalidade do sistema. Nenhum dado clínico real deve ser utilizado.

### Problemas comuns

| Problema | Verificação |
|---|---|
| Falha de autenticação no PostgreSQL | Confira DB_USER, DB_PASSWORD e se as variáveis foram importadas no mesmo terminal. |
| Banco não encontrado | Crie o banco odontosys e confira DB_URL. |
| Porta 8080 ocupada | Encerre a instância anterior da aplicação. |
| Maven não consegue apagar target | Encerre a aplicação e evite pastas sincronizadas pelo OneDrive. |
| Login inicial não funciona | Confira as variáveis ODONTO_ADMIN_* e se a conta já existia no banco. |

Para encerrar a aplicação, pressione `Ctrl+C` no terminal.

## Testes e empacotamento

```powershell
mvn test
mvn package
java -jar target/odontosys-0.1.0-SNAPSHOT.jar
```

Encerre a instância anterior antes de executar o JAR e mantenha as variáveis do banco disponíveis. Os testes automatizados usam H2 e não exigem PostgreSQL. O script `docs/database/teste_integridade_agenda.sql` verifica a restrição específica do PostgreSQL e deve ser usado apenas em ambiente de desenvolvimento com dados fictícios.

Resultados relatados pelo responsável até 04/12/2026:

| Validação | Resultado |
|---|---|
| POC inicial (subconjunto da bateria atual) | 5/5 |
| Testes automatizados atuais | 10/10 |
| Verificações manuais de integração | 35/35 |
| Verificações SQL | 2/2 |
| Verificações complementares | 14/14 após correção e revalidação da usabilidade |

As categorias possuem sobreposição. A verificação manual em duas sessões não comprova concorrência determinística. A avaliação de desempenho foi relatada como aprovada, mas não há medições detalhadas para comprovar formalmente a meta de desempenho. O empacotamento final foi confirmado com BUILD SUCCESS em 04/12/2026.

## Estrutura

- `src/main/java/br/com/odontosys/`: entidades, Repositories, Services, Controllers e configuração.
- `src/main/resources/templates/`: páginas Thymeleaf.
- `src/main/resources/static/css/`: estilos locais.
- `src/test/`: testes automatizados.
- `docs/poc/`: documentação e evidências da prova de conceito.
- `docs/database/`: scripts SQL versionados.
- `docs/arquitetura/EVOLUCAO.md`: decisões e evolução arquitetural.
- `docs/evidencias/`: relatórios e capturas, conforme disponibilidade.

## Planejamento e rastreabilidade

- [Repositório GitHub](https://github.com/duzinMLo/odontosys)
- [Quadro Trello — OdontoSys](https://trello.com/b/zZK0SZxS) (conferir se este ainda é o endereço do quadro utilizado).

Três sprints planejadas de duas semanas cada: fundação e cadastros (US01–US05); agenda (US06–US09); atendimento clínico e qualidade (US10–US11). O backlog original contém 74 tarefas e 44 Story Points para as histórias do MVP. A execução ocorreu de forma acelerada por camadas, não em três ciclos completos de duas semanas.

## Limitações e proteção de dados

Projeto acadêmico, não homologado para produção. Não utilizar dados clínicos reais. Não versionar senhas, tokens, configurações locais com segredos ou informações pessoais reais. O MVP não inclui faturamento, recuperação de senha ou lembretes. A configuração de banco, migrations manuais, testes de concorrência e desempenho precisam de amadurecimento para implantação real.
