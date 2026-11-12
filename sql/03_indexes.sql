-- ==========================================
-- Índices da tabela produto
-- ==========================================

CREATE INDEX idx_produto_nome
    ON produto (nome);

CREATE INDEX idx_produto_categoria
    ON produto (id_categoria);

CREATE INDEX idx_produto_localizacao
    ON produto (id_localizacao);

CREATE INDEX idx_produto_codigo_barras
    ON produto (codigo_barras);

-- Índice composto para relatório de estoque
CREATE INDEX idx_produto_estoque
    ON produto (estoque_atual, estoque_minimo);

-- ==========================================
-- Índices da tabela fornecedor
-- ==========================================

CREATE INDEX idx_fornecedor_nome
    ON fornecedor (nome);

CREATE INDEX idx_fornecedor_cnpj
    ON fornecedor (cnpj);

-- ==========================================
-- Índices da tabela pedido
-- ==========================================

CREATE INDEX idx_pedido_fornecedor
    ON pedido (id_fornecedor);

CREATE INDEX idx_pedido_data
    ON pedido (data_pedido);

CREATE INDEX idx_pedido_status
    ON pedido (status);

-- Índice composto para consultas de pedidos
CREATE INDEX idx_pedido_data_status
    ON pedido (data_pedido, status);

-- ==========================================
-- Índices da tabela itempedido
-- ==========================================

CREATE INDEX idx_itempedido_pedido
    ON itempedido (id_pedido);

CREATE INDEX idx_itempedido_produto
    ON itempedido (id_produto);

-- ==========================================
-- Índices da tabela lote
-- ==========================================

CREATE INDEX idx_lote_produto
    ON lote (id_produto);

CREATE INDEX idx_lote_localizacao
    ON lote (id_localizacao);

CREATE INDEX idx_lote_vencimento
    ON lote (data_de_vencimento);

CREATE INDEX idx_lote_numero
    ON lote (numero_lote);

-- ==========================================
-- Índices da tabela movimentacao
-- ==========================================

CREATE INDEX idx_movimentacao_lote
    ON movimentacao (id_lote);

CREATE INDEX idx_movimentacao_usuario
    ON movimentacao (id_usuario);

CREATE INDEX idx_movimentacao_setor
    ON movimentacao (id_setor);

CREATE INDEX idx_movimentacao_data
    ON movimentacao (data_movimentacao);

CREATE INDEX idx_movimentacao_tipo
    ON movimentacao (tipo);

-- Índice composto para relatórios de movimentação
CREATE INDEX idx_movimentacao_tipo_data
    ON movimentacao (tipo, data_movimentacao);

-- ==========================================
-- Índices da tabela produto_fornecedor
-- ==========================================

CREATE INDEX idx_produto_fornecedor_produto
    ON produto_fornecedor (id_produto);

CREATE INDEX idx_produto_fornecedor_fornecedor
    ON produto_fornecedor (id_fornecedor);
