-- Executar somente no banco LOCAL de desenvolvimento, sem dados reais.
-- Os dados fictícios são removidos pelo ROLLBACK (sequências podem avançar).
BEGIN;
DO $$
DECLARE
    u bigint; d bigint; p bigint; c bigint;
    horario timestamp := date_trunc('day', localtimestamp) + interval '1 day 8 hours';
    sufixo text := txid_current()::text;
    restricao text;
BEGIN
    INSERT INTO public.usuarios (email, senha_hash, perfil)
    VALUES ('teste-agenda-' || sufixo || '@example.invalid', 'SEM-LOGIN', 'DENTISTA') RETURNING id INTO u;
    INSERT INTO public.dentistas (usuario_id, nome, cro, ativo)
    VALUES (u, 'Dentista fictício', 'TESTE-' || sufixo, true) RETURNING id INTO d;
    -- CPF fictício reservado apenas para teste; aborta se já existir.
    INSERT INTO public.pacientes (nome, cpf, data_nascimento, telefone)
    VALUES ('Paciente fictício', '00000000000', DATE '2000-01-01', '00000000000') RETURNING id INTO p;
    INSERT INTO public.consultas (paciente_id, dentista_id, data_hora, status)
    VALUES (p, d, horario, 'AGENDADA') RETURNING id INTO c;
    BEGIN
        INSERT INTO public.consultas (paciente_id, dentista_id, data_hora, status)
        VALUES (p, d, horario, 'AGENDADA');
        RAISE EXCEPTION 'FALHA: duplicidade aceita';
    EXCEPTION WHEN unique_violation THEN
        GET STACKED DIAGNOSTICS restricao = CONSTRAINT_NAME;
        IF restricao <> 'uk_consulta_agendada' THEN RAISE; END IF;
        RAISE NOTICE 'PASSOU: duplicidade rejeitada pelo índice';
    END;
    UPDATE public.consultas SET status = 'CANCELADA' WHERE id = c;
    INSERT INTO public.consultas (paciente_id, dentista_id, data_hora, status)
    VALUES (p, d, horario, 'AGENDADA');
    RAISE NOTICE 'PASSOU: horário liberado após cancelamento';
END $$;
ROLLBACK;
