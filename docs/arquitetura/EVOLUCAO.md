# Evolução do OdontoSys — Etapa 3

Registro consolidado em 04/12/2026. Responsável: Eduardo Medeiros Lorenceti.

| Planejamento anterior | Decisão implementada | Justificativa e impacto |
|---|---|---|
| React e frontend separado | Spring MVC + Thymeleaf, monólito em camadas | Menor complexidade de integração e implantação para desenvolvimento individual; menor independência do frontend. |
| Bootstrap | CSS próprio local | Evita dependência de CDN e permite identidade visual uniforme; exige manutenção manual da responsividade. |
| Uma evolução por consulta | Uma consulta admite zero ou várias evoluções | Permite complementos sem sobrescrever histórico; primeira evolução finaliza a consulta em transação. |
| Migrations automatizadas consideradas | Hibernate ddl-auto=update e SQL manual versionado | Simplifica o ambiente acadêmico; índice parcial deve ser aplicado manualmente a cada banco novo. Recomenda-se Flyway e validação de schema para produção. |
| Persistência a implementar | Spring Data JPA, Hibernate e PostgreSQL; H2 nos testes | Reaproveitamento da POC e redução de código repetitivo; H2 não substitui testes PostgreSQL. |
| Sprints planejadas de duas semanas | Execução acelerada por camadas | Preserva rastreabilidade dos 74 itens originais; não representa três ciclos de duas semanas efetivamente realizados. |

## Arquitetura preservada
Navegador → Controller → Service → Repository → PostgreSQL. Spring Security protege rotas e perfis. Thymeleaf renderiza HTML. Entidades: Usuario, Dentista, Paciente, Consulta, EvolucaoClinica. O histórico deriva das evoluções, sem tabela de prontuário separada.

## Integridade e segurança
Índice único parcial uk_consulta_agendada para dentista e data_hora quando status AGENDADA; bloqueios transacionais; BCrypt; verificação de dentista ativo; restrição de dados clínicos a dentistas ativos. A criação inicial do usuário de recepção usa variáveis de ambiente.

## Evidências e limitações
Resultados relatados pelo responsável: 5/5 testes POC; 10/10 testes automatizados após ampliação; 35/35 verificações manuais; 2/2 verificações SQL; 14/14 verificações complementares após revalidação da usabilidade. Grupos podem ter sobreposição. Teste manual em duas sessões não comprova sobreposição transacional determinística. Desempenho aprovado pelo responsável, sem medições detalhadas disponibilizadas. Capturas do MVP ainda pendentes. Não se afirma prontidão para produção.

## BUG-001 — Navegação
Ausência de ações explícitas de retorno em algumas telas. Correção proposta: links Thymeleaf para destinos internos conhecidos, sem depender do histórico do navegador; padronização visual dos links existentes. Nenhuma mudança em Controllers, Services, banco ou permissões. Status: correção aplicada e validada pelo responsável em 04/12/2026, com regressão Maven aprovada. BUG-001 encerrado e Q002/Q003/Q006 atualizadas conforme relato. Permanecem as limitações de evidência de desempenho e concorrência descritas acima.
