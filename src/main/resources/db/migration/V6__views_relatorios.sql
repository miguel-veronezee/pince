-- V6: views de relatório com junções.
-- As views de V2 continuam sendo usadas pelas consultas Java. As views abaixo entregam
-- cada relatório já com os nomes descritivos, para que o papel pince_relatorios
-- consulte os relatórios completos sem acesso direto às tabelas.

-- Relatório 1: produtos com saldo abaixo do estoque mínimo.
CREATE VIEW public.vw_relatorio_estoque_minimo AS
SELECT p.id AS id_produto,
       p.codigo_barras,
       p.nome AS produto,
       c.nome AS categoria,
       um.sigla AS unidade,
       concat_ws(' / ', l.galpao, l.corredor, l.prateleira, l.posicao) AS localizacao,
       p.estoque_atual,
       p.estoque_minimo,
       p.estoque_minimo - p.estoque_atual AS quantidade_faltante
FROM public.produto p
JOIN public.categoria c ON c.id = p.id_categoria
JOIN public.unidade_medida um ON um.id = p.id_unidade_medida
JOIN public.localizacao l ON l.id = p.id_localizacao
WHERE p.estoque_atual < p.estoque_minimo;

COMMENT ON VIEW public.vw_relatorio_estoque_minimo IS
    'Relatório 1: produtos abaixo do estoque mínimo, com categoria, unidade e localização.';

-- Relatório 2: saídas detalhadas, base também do relatório de consumo.
CREATE VIEW public.vw_relatorio_saidas AS
SELECT m.id AS id_movimentacao,
       m.data_movimentacao,
       p.id AS id_produto,
       p.nome AS produto,
       c.id AS id_categoria,
       c.nome AS categoria,
       um.id AS id_unidade_medida,
       um.sigla AS unidade,
       lt.numero_lote,
       s.id AS id_setor,
       s.nome AS setor,
       s.centro_custo,
       u.nome AS responsavel,
       m.quantidade,
       m.valor_unitario_movimentado,
       round(m.quantidade * m.valor_unitario_movimentado, 2) AS valor_total
FROM public.movimentacao m
JOIN public.lote lt ON lt.id = m.id_lote
JOIN public.produto p ON p.id = lt.id_produto
JOIN public.categoria c ON c.id = p.id_categoria
JOIN public.unidade_medida um ON um.id = p.id_unidade_medida
JOIN public.setor s ON s.id = m.id_setor
JOIN public.usuario u ON u.id = m.id_usuario
WHERE m.tipo = 'S';

COMMENT ON VIEW public.vw_relatorio_saidas IS
    'Relatório 2: saídas com produto, lote, categoria, unidade, setor, responsável e valor.';

-- Relatório 3: produtos e fornecedores com telefones agregados.
-- A subconsulta evita multiplicar as linhas pelo número de telefones.
CREATE VIEW public.vw_relatorio_produtos_fornecedores AS
SELECT p.id AS id_produto,
       p.nome AS produto,
       c.nome AS categoria,
       f.id AS id_fornecedor,
       f.nome AS fornecedor,
       f.cnpj,
       (SELECT string_agg(t.numero, ', ' ORDER BY t.id)
          FROM public.telefone_fornecedor t
         WHERE t.id_fornecedor = f.id) AS telefones,
       pf.codigo_referencia_fornecedor,
       pf.preco_unitario_aquisicao
FROM public.produto p
JOIN public.categoria c ON c.id = p.id_categoria
JOIN public.produto_fornecedor pf ON pf.id_produto = p.id
JOIN public.fornecedor f ON f.id = pf.id_fornecedor;

COMMENT ON VIEW public.vw_relatorio_produtos_fornecedores IS
    'Relatório 3: produtos, fornecedores, telefones e preço de aquisição.';

-- Relatório 4: consumo total por categoria e unidade de medida.
-- Unidades diferentes não são somadas entre si.
CREATE VIEW public.vw_relatorio_consumo_categoria AS
SELECT s.id_categoria,
       s.categoria,
       s.id_unidade_medida,
       s.unidade,
       count(DISTINCT s.id_produto) AS produtos_com_saida,
       count(*) AS movimentos,
       sum(s.quantidade) AS quantidade,
       sum(s.valor_total) AS valor_total
FROM public.vw_relatorio_saidas s
GROUP BY s.id_categoria, s.categoria, s.id_unidade_medida, s.unidade;

COMMENT ON VIEW public.vw_relatorio_consumo_categoria IS
    'Relatório 4: consumo agregado por categoria e unidade, a partir de vw_relatorio_saidas.';

-- Relatório 5: acompanhamento dos pedidos de compra.
CREATE VIEW public.vw_relatorio_pedidos AS
SELECT pe.id AS id_pedido,
       pe.data_pedido,
       pe.status,
       f.id AS id_fornecedor,
       f.nome AS fornecedor,
       count(i.id) AS itens,
       sum(i.quantidade) AS quantidade_pedida,
       sum(i.quantidade_recebida) AS quantidade_recebida,
       round(sum(i.quantidade * i.preco_unitario), 2) AS valor_total,
       round(100 * sum(i.quantidade_recebida) / nullif(sum(i.quantidade), 0), 1) AS percentual_recebido
FROM public.pedido pe
JOIN public.fornecedor f ON f.id = pe.id_fornecedor
LEFT JOIN public.itempedido i ON i.id_pedido = pe.id
GROUP BY pe.id, pe.data_pedido, pe.status, f.id, f.nome;

COMMENT ON VIEW public.vw_relatorio_pedidos IS
    'Relatório 5: pedidos de compra com fornecedor, totais e percentual recebido.';

-- Os grants dependem dos papéis de sql/08_acessos.sql. Em bases sem esses papéis
-- (primeira instalação), o script de acessos concede os mesmos privilégios depois.
DO $$
BEGIN
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pince_execucao')
       AND EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'pince_relatorios') THEN
        GRANT SELECT ON public.vw_relatorio_estoque_minimo, public.vw_relatorio_saidas,
            public.vw_relatorio_produtos_fornecedores, public.vw_relatorio_consumo_categoria,
            public.vw_relatorio_pedidos
        TO pince_execucao, pince_relatorios;
    END IF;
    -- No Supabase, os privilégios padrão concedem acesso a anon e authenticated.
    IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'anon')
       AND EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'authenticated') THEN
        REVOKE ALL ON public.vw_relatorio_estoque_minimo, public.vw_relatorio_saidas,
            public.vw_relatorio_produtos_fornecedores, public.vw_relatorio_consumo_categoria,
            public.vw_relatorio_pedidos
        FROM anon, authenticated;
    END IF;
END $$;
