--Listar itens com quantidade em estoque abaixo do mínimo

SELECT 
    p.id AS codigo_item,
    p.descricao AS descricao_item,
    c.nome AS categoria,
    concat('Galpão: ', l.galpao, ' | Corr: ', l.corredor, ' | Prat: ', l.prateleira, ' | Pos: ', l.posicao) AS localizacao_almoxarifado,
    p.estoque_atual,
    p.estoque_minimo
FROM produto p
INNER JOIN categoria c ON p.id_categoria = c.id
INNER JOIN localizacao l ON p.id_localizacao = l.id
WHERE p.estoque_atual < p.estoque_minimo
ORDER BY 
    c.nome ASC, 
    p.descricao ASC;

-- Movimentações de saídas no mês atual
SELECT 
    m.id AS numero_movimentacao,
    p.nome AS nome_item,
    c.nome AS categoria,
    u.nome AS responsavel_retirada,
    m.quantidade AS quantidade_retirada,
    m.data_movimentacao AS data,
    s.nome AS setor_destino
FROM movimentacao m
INNER JOIN lote lt ON m.id_lote = lt.id
INNER JOIN produto p ON lt.id_produto = p.id
INNER JOIN categoria c ON p.id_categoria = c.id
INNER JOIN usuario u ON m.id_usuario = u.id
INNER JOIN setor s ON m.id_setor = s.id
WHERE m.tipo = 'S'
  AND m.data_movimentacao >= DATE_TRUNC('month', CURRENT_DATE)
  AND m.data_movimentacao < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'
ORDER BY m.data_movimentacao DESC;

--Itens cadastrados com seus fornecedores
SELECT 
    p.id AS codigo_item,
    p.descricao AS descricao_item,
    c.nome AS categoria,
    f.nome AS nome_fornecedor,
    tf.numero AS telefone_contato,
    pf.preco_unitario_aquisicao
FROM produto p
INNER JOIN categoria c ON p.id_categoria = c.id
INNER JOIN produto_fornecedor pf ON p.id = pf.id_produto
INNER JOIN fornecedor f ON pf.id_fornecedor = f.id
LEFT JOIN telefone_fornecedor tf ON f.id = tf.id_fornecedor
ORDER BY 
    c.nome ASC, 
    p.descricao ASC;

--sumarização por categoria
SELECT 
    c.nome AS categoria,
    COUNT(DISTINCT p.id) AS total_itens_cadastrados,
    COUNT(m.id) AS total_movimentacoes_saida,
    SUM(m.quantidade * m.valor_unitario_movimentado) AS valor_total_movimentado, 
    SUM(m.quantidade) AS quantidade_total_unidades_retiradas
FROM categoria c
INNER JOIN produto p ON c.id = p.id_categoria
INNER JOIN lote lt ON p.id = lt.id_produto
INNER JOIN movimentacao m ON lt.id = m.id_lote
WHERE m.tipo = 'S'
  AND m.data_movimentacao >= DATE_TRUNC('month', CURRENT_DATE)
  AND m.data_movimentacao < DATE_TRUNC('month', CURRENT_DATE) + INTERVAL '1 month'
GROUP BY c.id, c.nome
HAVING COUNT(m.id) >= 1
ORDER BY valor_total_movimentado DESC;  -- ordenar pelo valor movimentado de fomra decrescente
