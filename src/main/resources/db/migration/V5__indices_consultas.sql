-- Bases importadas podem trazer estes três índices do script acadêmico.
-- Aceitar somente a definição esperada; divergências devem interromper a migração.
DO $$
DECLARE
    item record;
    definicao text;
    esperada text;
BEGIN
    FOR item IN SELECT * FROM (VALUES
        ('idx_lote_produto', 'lote', 'id_produto'),
        ('idx_itempedido_pedido', 'itempedido', 'id_pedido'),
        ('idx_produto_categoria', 'produto', 'id_categoria')
    ) AS indices(nome, tabela, coluna)
    LOOP
        esperada := format('CREATE INDEX %I ON public.%I USING btree (%I)',
                           item.nome, item.tabela, item.coluna);
        SELECT indexdef INTO definicao FROM pg_indexes
        WHERE schemaname = 'public' AND indexname = item.nome;
        IF definicao IS NULL THEN
            EXECUTE esperada;
        ELSIF definicao <> esperada THEN
            RAISE EXCEPTION 'Índice % tem definição divergente: %', item.nome, definicao;
        END IF;
    END LOOP;
END $$;

CREATE INDEX idx_movimento_lote_data ON public.movimentacao(id_lote, data_movimentacao);
CREATE INDEX idx_saida_data ON public.movimentacao(data_movimentacao, id) WHERE tipo = 'S';
CREATE INDEX idx_saida_setor_data ON public.movimentacao(id_setor, data_movimentacao) WHERE tipo = 'S';
CREATE INDEX idx_telefone_fornecedor ON public.telefone_fornecedor(id_fornecedor);
CREATE INDEX idx_produto_fornecedor_inverso ON public.produto_fornecedor(id_fornecedor, id_produto);
