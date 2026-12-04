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

## Execução local (Windows / PowerShell)

1. Clone o repositório e abra sua raiz:

   ```powershell
   git clone https://github.com/duzinMLo/odontosys.git
   cd odontosys
   ```

2. Crie um banco vazio chamado `odontosys` no PostgreSQL, por exemplo pelo pgAdmin. Use uma conta local com permissões de criação de tabelas e índices nesse banco. A conta `postgres` abaixo é apenas um exemplo de desenvolvimento.

3. Configure as variáveis na sessão atual do PowerShell. Substitua os marcadores por credenciais próprias, sem salvar valores reais no código:

   ```powershell
   $env:DB_URL="jdbc:postgresql://localhost:5432/odontosys"
   $env:DB_USER="postgres"
   $env:DB_PASSWORD="SUA_SENHA_DO_BANCO"
   $env:ODONTO_ADMIN_EMAIL="recepcao@odontosys.local"
   $env:ODONTO_ADMIN_PASSWORD="SUA_SENHA_DE_TESTE"
   ```

   A senha inicial deve ter pelo menos oito caracteres e no máximo 72 bytes. A conta de recepção é criada somente se ainda não existir; mudar a variável não redefine a senha de uma conta existente. As duas variáveis `ODONTO_ADMIN_*` podem ser removidas juntas depois da criação da conta. As variáveis devem ser configuradas novamente em uma nova sessão do terminal quando necessárias.

4. Execute os testes e inicie a aplicação:

   ```powershell
   mvn test
   mvn spring-boot:run
   ```

5. **Antes de utilizar a agenda**, execute `docs/database/V001__integridade_agenda.sql` no banco `odontosys` pelo Query Tool do pgAdmin, depois de o Hibernate criar as tabelas. Confirme a presença do índice `uk_consulta_agendada`. Repita esse procedimento para cada banco novo. As migrations são manuais; o Hibernate usa `ddl-auto=update`.

6. Abra http://localhost:8080 e entre com a conta de recepção configurada. Cadastre dentistas e pacientes fictícios pela interface. Use a conta do dentista para testar os fluxos clínicos.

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

As categorias possuem sobreposição. A verificação manual em duas sessões não comprova concorrência determinística. A avaliação de desempenho foi relatada como aprovada, mas não há medições detalhadas para comprovar formalmente a meta de desempenho. O empacotamento foi validado antes da correção visual; recomenda-se repetir `mvn package` na versão final.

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
