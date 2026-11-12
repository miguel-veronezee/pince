-- Executar após 06_dados_demonstracao.sql, dentro da mesma transação de teste.
DO $validar$
DECLARE tabela text; total bigint;
BEGIN
    FOREACH tabela IN ARRAY ARRAY['estado','cidade','bairro','cep','categoria','unidade_medida',
      'localizacao','setor','fornecedor','telefone_fornecedor','email_fornecedor','endereco_fornecedor',
      'usuario','produto','produto_fornecedor','lote','pedido','itempedido','movimentacao',
      'auditoria_pedido','auditoria_custo_inicial'] LOOP
        EXECUTE format('SELECT count(*) FROM %I',tabela) INTO total;
        IF total < 5 THEN RAISE EXCEPTION 'Tabela % possui apenas % registros',tabela,total; END IF;
    END LOOP;
    IF (SELECT count(*) FROM produto WHERE codigo_barras LIKE 'PINCE-DEMO-%') <> 5 THEN
        RAISE EXCEPTION 'Esperados cinco produtos de demonstração';
    END IF;
    IF EXISTS(SELECT 1 FROM produto p WHERE p.codigo_barras LIKE 'PINCE-DEMO-%'
        AND p.estoque_atual<>(SELECT coalesce(sum(l.quantidade),0) FROM lote l WHERE l.id_produto=p.id)) THEN
        RAISE EXCEPTION 'Saldo de produto diferente dos lotes';
    END IF;
    IF EXISTS(SELECT 1 FROM lote l JOIN produto p ON p.id=l.id_produto WHERE p.codigo_barras LIKE 'PINCE-DEMO-%'
        AND l.quantidade<>(SELECT coalesce(sum(CASE WHEN m.tipo='E' THEN m.quantidade ELSE -m.quantidade END),0)
                          FROM movimentacao m WHERE m.id_lote=l.id)) THEN
        RAISE EXCEPTION 'Saldo de lote diferente do histórico';
    END IF;
    IF (SELECT count(DISTINCT pe.status) FROM pedido pe JOIN itempedido i ON i.id_pedido=pe.id
        JOIN produto p ON p.id=i.id_produto WHERE p.codigo_barras LIKE 'PINCE-DEMO-%')<>5 THEN
        RAISE EXCEPTION 'Os cinco estados de pedido não foram demonstrados';
    END IF;
END
$validar$;
