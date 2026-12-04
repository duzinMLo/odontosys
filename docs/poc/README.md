# POC — Spring Data JPA + Repository

Base da Etapa 3, não o MVP concluído. Java 21, Maven 3.6.3+, Spring Boot 3.5.16.

## Executar no Windows

Na raiz do projeto, execute `java -version`, `mvn -version` e `mvn test`. Os testes usam H2 em memória; não exigem PostgreSQL instalado. O SQL aparece no terminal. O relatório fica em `target/surefire-reports/`.

Para verificar compilação e empacotamento: `mvn clean package`.

## PostgreSQL (opcional nesta POC)

Crie um banco vazio chamado `odontosys` para desenvolvimento. No PowerShell, configure `$env:DB_URL='jdbc:postgresql://localhost:5432/odontosys'`, `$env:DB_USER='postgres'` e `$env:DB_PASSWORD='SUA_SENHA_LOCAL'`. Execute `mvn spring-boot:run`. Esta versão não possui interface web nem servidor HTTP; a execução inicializa o contexto e pode encerrar normalmente. O Hibernate cria/atualiza tabelas no banco de desenvolvimento. Não use banco real ou de produção.

## Demonstração

1. `mvn -Dtest=PersistenciaTest#cadastraEPesquisaPaciente test` — entidade, save, consulta derivada.
2. `mvn -Dtest=PersistenciaTest#rejeitaCpfDuplicadoEInvalido test` — validação de CPF.
3. `mvn -Dtest=PersistenciaTest#primeiraEvolucaoFinalizaEComplementarPreservaHistorico test` — relacionamentos e transação.
4. `mvn -Dtest=PersistenciaTest#rollbackReverteEvolucaoEStatus test` — simulação explícita de falha na transação externa, reversão de ambas as operações.

## Limites e próximos passos

Não há autenticação real, controllers, páginas, agendamento, inativação, reagendamento, cancelamento nem autorização de leitura clínica. O e-mail passado ao serviço de evolução é um parâmetro interno de teste; deverá vir do principal autenticado, nunca de campo de formulário. Os hashes fictícios não são credenciais válidas. As fixtures de consultas são criadas diretamente pelos testes. A garantia de concorrência, índice parcial e migrações deverão ser implementados/testados no PostgreSQL na Etapa 3. H2 não valida equivalência com PostgreSQL. O ddl-auto=update é temporário para desenvolvimento. Não utilizar dados reais. Não marcar histórias completas no Trello com base apenas nesta POC.

Referências: https://docs.spring.io/spring-data/jpa/reference/jpa/transactions.html ; https://docs.spring.io/spring-data/jpa/reference/jpa/locking.html ; https://martinfowler.com/eaaCatalog/repository.html
