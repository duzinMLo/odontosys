# OdontoSys

Projeto acadêmico da disciplina de Construção de Software — Engenharia de Software, Universidade Estadual de Maringá (UEM).

**Autor:** Eduardo Medeiros Lorenceti.

## Objetivo
Centralizar os cadastros, agendamentos e registros de atendimento de clínicas odontológicas de pequeno porte.

## Escopo do MVP
- Autenticação e autorização para recepcionistas e dentistas.
- Cadastro, pesquisa e edição de pacientes.
- Gestão de dentistas, incluindo inativação e reativação.
- Agendamento, visualização, reagendamento e cancelamento de consultas.
- Registro de evoluções clínicas e consulta ao histórico do paciente.

## Arquitetura e tecnologias planejadas
Monólito modular em camadas, com Spring MVC, Controllers, Services, Repositories e entidades de domínio.
Java 21, Spring Boot, Spring Data JPA, Hibernate, Spring Security, Thymeleaf, Bootstrap, PostgreSQL, Maven e JUnit.

## Organização
- `src/main/java/br/com/odontosys/`: código da aplicação (previsto).
- `src/main/resources/`: templates, arquivos estáticos e configurações (previsto).
- `src/test/`: testes (previsto).
- `docs/`: documentação do projeto.

## Planejamento
[Trello — OdontoSys](https://trello.com/b/Y400CJkZ/backlog-odontosys)

Sprint 1: fundação e cadastros; Sprint 2: consultas; Sprint 3: atendimento clínico e integração.

## Estado atual e execução
Projeto em planejamento inicial. As instruções de execução serão incluídas após a criação e validação da aplicação. Não há versão funcional publicada nesta etapa.

## Proteção de dados
Utilizar exclusivamente dados fictícios em testes e demonstrações. Não versionar credenciais, tokens ou informações clínicas reais.
