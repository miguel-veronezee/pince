



INSERT INTO estado (nome, sigla) VALUES 
('São Paulo', 'SP'),
('Rio de Janeiro', 'RJ');


INSERT INTO cidade (nome, id_estado) VALUES 
('São Paulo', 1),
('Niteroi', 2);


INSERT INTO bairro (nome, id_cidade) VALUES 
('Centro SP', 1),
('Vila Mariana', 1),
('Copacabana', 2),
('Centro RJ', 2);


INSERT INTO cep (codigo_cep, logradouro, id_bairro) VALUES 
('01001000', 'Praça da Sé', 1),
('04001001', 'Rua Vergueiro', 2),
('22020001', 'Avenida Atlântica', 3),
('20010000', 'Rua Primeiro de Março', 4);


INSERT INTO categoria (nome, descricao) VALUES 
('Eletrônicos', 'Dispositivos eletrônicos e gadgets'),
('Escritório', 'Materiais de escritório e papelaria'),
('Informática', 'Acessórios e componentes de computadores');


INSERT INTO unidade_medida (sigla, nome) VALUES 
('UN', 'Unidade'),
('CX', 'Caixa'),
('PCT', 'Pacote');


INSERT INTO localizacao (galpao, corredor, prateleira, posicao) VALUES 
('Galpão A', 'Corredor 01', 'Prateleira 05', 'A-12'),
('Galpão A', 'Corredor 02', 'Prateleira 01', 'B-03'),
('Galpão B', 'Corredor 01', 'Prateleira 03', 'C-08'),
('Galpão B', 'Corredor 03', 'Prateleira 02', 'D-01');


INSERT INTO fornecedor (cnpj, nome, descrição) VALUES 
('12345678000199', 'Tech Distribuidora Ltda', 'Fornecedor de componentes eletrônicos'),
('98765432000188', 'Papelaria Central S.A.', 'Fornecedor de materiais de escritório gerais'),
('55556666000177', 'Logix Componentes', 'Importador e fornecedor de hardware');


INSERT INTO email_fornecedor (id_fornecedor, email) VALUES 
(1, 'vendas@techdistribuidora.com'),
(1, 'suporte@techdistribuidora.com'),
(2, 'comercial@papelariacentral.com'),
(3, 'contato@logix.com');


INSERT INTO telefone_fornecedor (tipo, numero, id_fornecedor) VALUES 
('Comercial', '1133334444', 1),
('Celular', '11999998888', 1),
('Fixo', '2122223333', 2),
('Comercial', '1140045555', 3);


INSERT INTO endereco_fornecedor (numero, complemento, codigo_cep, id_fornecedor) VALUES 
('100', 'Bloco B', '01001000', 1),
('1500', 'Loja 4', '04001001', 2),
('45', 'Fundos', '22020001', 3);


-- Marcadores NAO sao hashes nem senhas utilizaveis. Contas inativas para dados de teste.
-- Provisionar hash valido pela futura aplicacao Java antes de ativar qualquer conta.
INSERT INTO usuario (nome, login, senha, nivel_acesso, ativo) VALUES
('Carlos Silva', 'carlos.silva', '!CREDENCIAL_NAO_PROVISIONADA!', 'Administrador', FALSE),
('Ana Souza', 'ana.souza', '!CREDENCIAL_NAO_PROVISIONADA!', 'Operador', FALSE),
('Marcos Lima', 'marcos.lima', '!CREDENCIAL_NAO_PROVISIONADA!', 'Gerente', FALSE);


INSERT INTO setor (nome, centro_custo) VALUES 
('Tecnologia da Informação', 'TI001'),
('Recursos Humanos', 'RH002'),
('Logística e Estoque', 'LOG003');


INSERT INTO produto (nome, descricao, codigo_barras, estoque_atual, estoque_minimo, id_categoria, id_unidade_medida, id_localizacao) VALUES 
('Mouse Sem Fio', 'Mouse óptico sem fio ergonômico', '7891234567890', 50, 10, 3, 1, 1),
('Teclado Mecânico', 'Teclado mecânico RGB Switch Blue', '7891234567891', 30, 5, 3, 1, 1),
('Caderno Universitário', 'Caderno 10 matérias capa dura 200 folhas', '7891234567892', 120, 20, 2, 1, 2),
('Caneta Esferográfica Azul', 'Caixa com 50 unidades de canetas azuis', '7891234567893', 1, 10, 2, 2, 2), 
('Fita Isolante 20m', 'Fita isolante preta de alta aderência 20 metros', '7891234567899', 0, 5, 1, 1, 4); 


INSERT INTO produto_fornecedor (id_produto, id_fornecedor, preco_unitario_aquisicao, codigo_referencia_fornecedor) VALUES 
(1, 1, 35.00, 'REF-MS-01'),
(2, 1, 120.00, 'REF-TM-02'),
(3, 2, 12.50, 'PAP-CD-10'),
(4, 2, 25.00, 'PAP-CX-CA'),
(5, 3, 8.50, 'REF-FT-99');


INSERT INTO lote (numero_lote, data_de_vencimento, quantidade, data_fabricacao, id_localizacao, id_produto) VALUES 
('LOT-MOU-001', '2029-12-31', 50, '2025-01-15', 1, 1),
('LOT-TEC-001', '2029-12-31', 30, '2025-02-10', 1, 2),
('LOT-CAD-022', '2034-01-01', 120, '2024-11-20', 2, 3),
('LOT-CAN-099', '2028-06-30', 1, '2024-05-18', 2, 4),
('LOT-FIT-001', '2030-01-01', 0, '2025-05-10', 4, 5);


INSERT INTO pedido (data_pedido, status, id_fornecedor) VALUES 
('2026-06-01 10:30:00', 'RECEBIDO', 1),
('2026-06-02 14:00:00', 'ABERTO', 2);


INSERT INTO itempedido (quantidade, preco_unitario, id_pedido, id_produto) VALUES 
(50, 35.00, 1, 1),
(30, 120.00, 1, 2),
(100, 12.50, 2, 3);


INSERT INTO movimentacao (data_movimentacao, quantidade, tipo, id_lote, id_usuario, id_setor, valor_unitario_movimentado) VALUES 
('2026-06-05 08:00:00', 50, 'E', 1, 2, 3, 35.00), -- Entrada
('2026-06-05 08:30:00', 30, 'E', 2, 2, 3, 120.00), -- Entrada
('2026-06-11 09:15:00', 5, 'S', 1, 2, 1, 35.00),   -- Saída do lote 1 (Informática)
('2026-06-12 14:20:00', 10, 'S', 3, 2, 2, 12.50);  -- Saída do lote 3 (Escritório)