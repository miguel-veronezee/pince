-- Filtros opcionais Java: relatórios 1/3 usam p.id; 2/4 usam produto, setor e período.
-- Início inclusivo e fim exclusivo no início do dia seguinte, antes de GROUP/ORDER BY.
-- 1. Estoque abaixo do mínimo.
SELECT p.id, p.nome, c.nome,
       concat(l.galpao, ' / ', l.corredor, ' / ', l.prateleira, ' / ', l.posicao),
       p.estoque_atual, p.estoque_minimo
FROM public.vw_estoque_minimo v
JOIN public.produto p ON p.id=v.id
JOIN public.categoria c ON c.id=p.id_categoria
JOIN public.localizacao l ON l.id=p.id_localizacao
WHERE p.estoque_atual < p.estoque_minimo
ORDER BY c.nome, p.nome, p.id;

-- 2. Saídas por período (sem filtro nesta execução exploratória).
SELECT m.id, p.nome, c.nome, u.nome, m.quantidade,
       to_char(m.data_movimentacao,'DD/MM/YYYY HH24:MI:SS'), s.nome,
       round(m.quantidade*m.valor_unitario_movimentado,2)
FROM public.vw_saidas m
JOIN public.lote l ON l.id=m.id_lote
JOIN public.produto p ON p.id=l.id_produto
JOIN public.categoria c ON c.id=p.id_categoria
JOIN public.usuario u ON u.id=m.id_usuario
JOIN public.setor s ON s.id=m.id_setor
WHERE m.tipo='S'
ORDER BY m.data_movimentacao DESC, m.id DESC;

-- 3. Produtos e fornecedores: subconsulta evita multiplicar produtos pelos telefones.
SELECT p.id, p.nome, c.nome, f.nome,
       (SELECT string_agg(t.numero, ', ' ORDER BY t.id)
        FROM public.telefone_fornecedor t WHERE t.id_fornecedor=f.id),
       pf.preco_unitario_aquisicao
FROM public.produto p
JOIN public.categoria c ON c.id=p.id_categoria
JOIN public.vw_produtos_fornecedores pf ON pf.id=p.id
JOIN public.fornecedor f ON f.id=pf.id_fornecedor
WHERE 1=1
ORDER BY c.nome, p.nome, p.id, f.id;

-- 4. Consumo: filtrar movimentos antes de agregar e separar unidades de medida.
SELECT c.nome, um.sigla, count(DISTINCT p.id), count(m.id),
       round(sum(m.quantidade*m.valor_unitario_movimentado),2), sum(m.quantidade)
FROM public.categoria c
JOIN public.produto p ON p.id_categoria=c.id
JOIN public.unidade_medida um ON um.id=p.id_unidade_medida
JOIN public.lote l ON l.id_produto=p.id
JOIN public.vw_saidas m ON m.id_lote=l.id
WHERE m.tipo='S'
GROUP BY c.id, c.nome, um.id, um.sigla
ORDER BY 5 DESC, c.id, um.id;
