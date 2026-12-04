-- Executar no banco odontosys depois da criação das tabelas pelo Hibernate.
-- Não apaga nem modifica registros existentes.
BEGIN;
CREATE UNIQUE INDEX IF NOT EXISTS uk_consulta_agendada
    ON public.consultas (dentista_id, data_hora)
    WHERE status = 'AGENDADA';
COMMIT;
-- Conferência da definição e validade do índice:
SELECT indexname, indexdef FROM pg_indexes
WHERE schemaname = 'public' AND tablename = 'consultas'
  AND indexname = 'uk_consulta_agendada';
