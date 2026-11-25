-- Execute a primeira criação uma única vez. Use uma transação para não deixar grants pela metade.
BEGIN;
-- Papéis pertencem ao cluster; reutilizar ao provisionar teste ou restauração.
DO $$
DECLARE nome text;
BEGIN
  FOREACH nome IN ARRAY ARRAY['pince_execucao', 'pince_relatorios', 'pince_app', 'pince_leitor'] LOOP
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = nome) THEN
      EXECUTE format('CREATE ROLE %I %s INHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE',
        nome, CASE WHEN nome IN ('pince_app', 'pince_leitor') THEN 'LOGIN' ELSE 'NOLOGIN' END);
    ELSIF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = nome
        AND (rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls
             OR rolcanlogin <> (nome IN ('pince_app', 'pince_leitor')))) THEN
      RAISE EXCEPTION 'Papel % possui privilégios incompatíveis; revisar antes de prosseguir.', nome;
    END IF;
  END LOOP;
END $$;
GRANT pince_execucao TO pince_app;
GRANT pince_relatorios TO pince_leitor;

-- O banco atual é dedicado ao PINCE; o nome pode ser pince ou neondb.
DO $$
BEGIN
  EXECUTE format('REVOKE CONNECT, TEMPORARY ON DATABASE %I FROM PUBLIC', current_database());
  EXECUTE format('GRANT CONNECT ON DATABASE %I TO pince_execucao, pince_relatorios', current_database());
END $$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO pince_execucao, pince_relatorios;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
REVOKE EXECUTE ON ALL ROUTINES IN SCHEMA public FROM PUBLIC;

GRANT SELECT, INSERT, UPDATE, DELETE ON
  public.estado, public.cidade, public.bairro, public.cep,
  public.categoria, public.fornecedor, public.email_fornecedor,
  public.endereco_fornecedor, public.telefone_fornecedor,
  public.localizacao, public.unidade_medida, public.produto,
  public.lote, public.usuario, public.setor, public.pedido,
  public.itempedido, public.produto_fornecedor,
  public.preferencia_usuario
TO pince_execucao;

GRANT SELECT, UPDATE ON public.configuracao_sistema TO pince_execucao;
GRANT SELECT, INSERT ON public.movimentacao, public.auditoria_pedido,
  public.auditoria_custo_inicial TO pince_execucao;
GRANT SELECT ON public.saldo_inicial_migracao TO pince_execucao;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO pince_execucao;

GRANT SELECT ON public.vw_estoque_minimo, public.vw_saidas,
  public.vw_produtos_fornecedores, public.vw_consumo_categoria
TO pince_execucao, pince_relatorios;

GRANT EXECUTE ON PROCEDURE public.registrar_entrada(integer,integer,integer,numeric,numeric,uuid,integer)
TO pince_execucao;
GRANT EXECUTE ON PROCEDURE public.registrar_saida(integer,integer,integer,numeric,uuid)
TO pince_execucao;
GRANT EXECUTE ON FUNCTION public.proteger_historico(), public.auditar_pedido()
TO pince_execucao;

-- Executar como o mesmo proprietário que criará os objetos de futuras migrações.
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE EXECUTE ON ROUTINES FROM PUBLIC;
COMMIT;
