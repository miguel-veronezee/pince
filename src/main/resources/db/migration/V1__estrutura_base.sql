CREATE TABLE estado (
    id SERIAL NOT NULL, 
    nome varchar(50) NOT NULL, 
    sigla char(2) NOT NULL, 
    CONSTRAINT estado_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE estado IS 'Tabela do estado.';
COMMENT ON COLUMN estado.id IS 'Id do estado';
COMMENT ON COLUMN estado.nome IS 'Nome do estado.';
COMMENT ON COLUMN estado.sigla IS 'Sigla do estado.';

CREATE TABLE cidade (
    id SERIAL NOT NULL, 
    nome varchar(100) NOT NULL UNIQUE, 
    id_estado int4 NOT NULL,
    CONSTRAINT cidade_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE cidade IS 'Tabela da cidade.';
COMMENT ON COLUMN cidade.id IS 'Id da cidade.';
COMMENT ON COLUMN cidade.nome IS 'Nome de la cidade.';

CREATE TABLE bairro (
    id SERIAL NOT NULL, 
    nome varchar(100) NOT NULL UNIQUE, 
    id_cidade int4 NOT NULL,
    CONSTRAINT bairro_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE bairro IS 'Tabela do bairro.';
COMMENT ON COLUMN bairro.id IS 'Id do bairro.';
COMMENT ON COLUMN bairro.nome IS 'Nome do bairro.';

CREATE TABLE categoria (
    id SERIAL NOT NULL, 
    nome varchar(60) NOT NULL UNIQUE, 
    descricao varchar(255), 
    CONSTRAINT categoria_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE categoria IS 'Tabela da categoria do produto.';
COMMENT ON COLUMN categoria.id IS 'Id da categoria.';
COMMENT ON COLUMN categoria.nome IS 'Nome da categoria.';
COMMENT ON COLUMN categoria.descricao IS 'Descrição da categoria.';

CREATE TABLE cep (
    codigo_cep char(8) NOT NULL, 
    logradouro varchar(120) NOT NULL, 
    id_bairro int4 NOT NULL, 
    CONSTRAINT cep_pkey PRIMARY KEY (codigo_cep)
);
COMMENT ON TABLE cep IS 'Tabela do CEP.';
COMMENT ON COLUMN cep.codigo_cep IS 'Código do CEP.';
COMMENT ON COLUMN cep.logradouro IS 'Logradouro do cep.';

CREATE TABLE fornecedor (
    id SERIAL NOT NULL, 
    cnpj varchar(14) NOT NULL, 
    nome varchar(100) NOT NULL, 
    descrição varchar(500) NOT NULL, 
    CONSTRAINT fornecedor_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE fornecedor IS 'Tabela do fornecedor.';
COMMENT ON COLUMN fornecedor.id IS 'Id do fornecedor.';
COMMENT ON COLUMN fornecedor.cnpj IS 'CNPJ do fornecedor.';
COMMENT ON COLUMN fornecedor.nome IS 'Nome do fornecedor.';
COMMENT ON COLUMN fornecedor.descrição IS 'Descrição do fornecedor.';

CREATE TABLE email_fornecedor (
    id_fornecedor int4 NOT NULL, 
    id SERIAL NOT NULL, 
    email varchar(100) NOT NULL, 
    CONSTRAINT email_fornecedor_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE email_fornecedor IS 'Tabela de email do fornecedor.';
COMMENT ON COLUMN email_fornecedor.id IS 'Id do email do fornecedor.';
COMMENT ON COLUMN email_fornecedor.email IS 'Email do fornecedor.';

CREATE TABLE endereco_fornecedor (
    id SERIAL NOT NULL, 
    numero varchar(20), 
    complemento varchar(50), 
    codigo_cep char(8) NOT NULL, 
    id_fornecedor int4 NOT NULL, 
    CONSTRAINT endereco_fornecedor_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE endereco_fornecedor IS 'Tabela do endereço do fornecedor.';
COMMENT ON COLUMN endereco_fornecedor.id IS 'Id do endereço do fornecedor.';
COMMENT ON COLUMN endereco_fornecedor.numero IS 'Número do endereço do fornecedor.';
COMMENT ON COLUMN endereco_fornecedor.complemento IS 'Complemento do endereço.';

CREATE TABLE itempedido (
    id SERIAL CONSTRAINT itempedido_pkey PRIMARY KEY,
    quantidade int4 NOT NULL, 
    preco_unitario numeric(10, 2) NOT NULL, 
    id_pedido int4 NOT NULL, 
    id_produto int4 NOT NULL
);
COMMENT ON TABLE itempedido IS 'Tabela do item pedido.';
COMMENT ON COLUMN itempedido.quantidade IS 'Quantidade de item pedido.';
COMMENT ON COLUMN itempedido.preco_unitario IS 'Preço por unidade de item pedido.';

CREATE TABLE localizacao (
    id SERIAL NOT NULL, 
    galpao varchar(50) NOT NULL, 
    corredor varchar(30) NOT NULL, 
    prateleira varchar(30) NOT NULL, 
    posicao varchar(30) NOT NULL, 
    CONSTRAINT localizacao_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE localizacao IS 'Tabela da localização.';
COMMENT ON COLUMN localizacao.id IS 'Id da localização.';
COMMENT ON COLUMN localizacao.galpao IS 'Galpão da localização.';
COMMENT ON COLUMN localizacao.corredor IS 'Corredor da localização.';
COMMENT ON COLUMN localizacao.prateleira IS 'Prateleira da localização.';
COMMENT ON COLUMN localizacao.posicao IS 'Posição na prateleira.';

CREATE TABLE unidade_medida (
    id SERIAL NOT NULL, 
    sigla varchar(10) NOT NULL UNIQUE, 
    nome varchar(50) NOT NULL, 
    CONSTRAINT unidade_medida_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE unidade_medida IS 'Tabela da unidade de medida do produto.';
COMMENT ON COLUMN unidade_medida.id IS 'Id unidade medida.';
COMMENT ON COLUMN unidade_medida.sigla IS 'Sigla da unidade de medida.';
COMMENT ON COLUMN unidade_medida.nome IS 'Nome da unidade de medida.';

CREATE TABLE produto (
    id SERIAL NOT NULL, 
    nome varchar(100) NOT NULL, 
    descricao varchar(255) NOT NULL, 
    codigo_barras varchar(50) NOT NULL UNIQUE, 
    estoque_atual int4 NOT NULL, 
    estoque_minimo int4 NOT NULL, 
    id_categoria int4 NOT NULL, 
    id_unidade_medida int4 NOT NULL, 
    id_localizacao int4 NOT NULL, 
    CONSTRAINT produto_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE produto IS 'Tabela do produto.';
COMMENT ON COLUMN produto.id IS 'Id produto.';
COMMENT ON COLUMN produto.nome IS 'Nome do produto.';
COMMENT ON COLUMN produto.descricao IS 'Descrição produto.';
COMMENT ON COLUMN produto.codigo_barras IS 'Código de barras do produto.';
COMMENT ON COLUMN produto.estoque_atual IS 'Estoque atual do produto.';
COMMENT ON COLUMN produto.estoque_minimo IS 'Estoque minpimo do produto.';

CREATE TABLE lote (
    id SERIAL NOT NULL, 
    numero_lote varchar(50) NOT NULL, 
    data_de_vencimento date NOT NULL, 
    quantidade int4 NOT NULL, 
    data_fabricacao date NOT NULL, 
    id_localizacao int4 NOT NULL, 
    id_produto int4 NOT NULL, 
    CONSTRAINT lote_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE lote IS 'Tabela do lote.';
COMMENT ON COLUMN lote.id IS 'Id do lote.';
COMMENT ON COLUMN lote.numero_lote IS 'Número do lote.';
COMMENT ON COLUMN lote.data_de_vencimento IS 'Data de Vencimento.';
COMMENT ON COLUMN lote.quantidade IS 'Quantidade de lote.';
COMMENT ON COLUMN lote.data_fabricacao IS 'Data de fabricação.';

CREATE TABLE usuario (
    id SERIAL NOT NULL, 
    nome varchar(60) NOT NULL, 
    senha varchar(255) NOT NULL,
    login varchar(60) NOT NULL CONSTRAINT usuario_login_key UNIQUE,
    ativo boolean NOT NULL DEFAULT FALSE,
    nivel_acesso varchar(20) NOT NULL, 
    CONSTRAINT usuario_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE usuario IS 'Tabela do Usuário.';
COMMENT ON COLUMN usuario.id IS 'Id do Usuário.';
COMMENT ON COLUMN usuario.nome IS 'Nome do usuário.';

COMMENT ON COLUMN usuario.nivel_acesso IS 'Nível de acesso do usuário.';

CREATE TABLE setor (
    id SERIAL NOT NULL, 
    nome varchar(100) NOT NULL UNIQUE, 
    centro_custo varchar(10) NOT NULL UNIQUE, 
    CONSTRAINT setor_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE setor IS 'Tabela do setor.';
COMMENT ON COLUMN setor.id IS 'Id do setor.';
COMMENT ON COLUMN setor.nome IS 'Nome do setor.';
COMMENT ON COLUMN setor.centro_custo IS 'centro custo.';

CREATE TABLE movimentacao (
    id SERIAL NOT NULL, 
    data_movimentacao timestamp NOT NULL, 
    quantidade int4 NOT NULL, 
    tipo char(1) NOT NULL CHECK(tipo in ('S', 'E')), 
    id_lote int4 NOT NULL, 
    id_usuario int4 NOT NULL, 
    id_setor int4 NOT NULL, 
    valor_unitario_movimentado numeric(10, 2) NOT NULL, 
    CONSTRAINT movimentacao_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE movimentacao IS 'Tabela da movimentação.';
COMMENT ON COLUMN movimentacao.id IS 'Id movimentação.';
COMMENT ON COLUMN movimentacao.data_movimentacao IS 'Data da movimentação.';
COMMENT ON COLUMN movimentacao.quantidade IS 'Quantidade da movimentação.';
COMMENT ON COLUMN movimentacao.tipo IS 'Tipo da movimentação, E para entrada ou S para saída.';
COMMENT ON COLUMN movimentacao.valor_unitario_movimentado IS 'Valor unitário movimentado.';

CREATE TABLE pedido (
    id SERIAL NOT NULL, 
    data_pedido timestamp NOT NULL, 
    status varchar(20) NOT NULL, 
    id_fornecedor int4 NOT NULL, 
    CONSTRAINT pedido_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE pedido IS 'Tabela de ordem de compra de pedidos.';
COMMENT ON COLUMN pedido.id IS 'Id do pedido.';
COMMENT ON COLUMN pedido.data_pedido IS 'Data e horário do pedido.';
COMMENT ON COLUMN pedido.status IS 'Status do pedido. ABERTO PENDENTE PARCIAL RECEBIDO CANCELADO';

CREATE TABLE produto_fornecedor (
    id_produto int4 NOT NULL, 
    id_fornecedor int4 NOT NULL, 
    preco_unitario_aquisicao numeric(10, 2) NOT NULL, 
    codigo_referencia_fornecedor varchar(50) NOT NULL, 
    CONSTRAINT produto_fornecedor_pkey PRIMARY KEY (id_produto, id_fornecedor)
);
COMMENT ON TABLE produto_fornecedor IS 'Tabela de produtos com fornecedor.';
COMMENT ON COLUMN produto_fornecedor.preco_unitario_aquisicao IS 'Proço por unidade de aquisição.';
COMMENT ON COLUMN produto_fornecedor.codigo_referencia_fornecedor IS 'Para unificar tipos que não são universais.';

CREATE TABLE telefone_fornecedor (
    id SERIAL NOT NULL, 
    tipo varchar(20) NOT NULL, 
    numero varchar(20) NOT NULL, 
    id_fornecedor int4 NOT NULL, 
    CONSTRAINT telefone_fornecedor_pkey PRIMARY KEY (id)
);
COMMENT ON TABLE telefone_fornecedor IS 'Tabela do telefone do fornecedor.';
COMMENT ON COLUMN telefone_fornecedor.id IS 'Id do telefone.';
COMMENT ON COLUMN telefone_fornecedor.tipo IS 'Tipo do telefone, se é fixo, celular ou outro.';
COMMENT ON COLUMN telefone_fornecedor.numero IS 'Número do fornecedor.';


ALTER TABLE cidade ADD CONSTRAINT cidade_fkey_estado FOREIGN KEY (id_estado) REFERENCES estado (id);
ALTER TABLE bairro ADD CONSTRAINT bairro_fkey_cidade FOREIGN KEY (id_cidade) REFERENCES cidade (id);
ALTER TABLE cep ADD CONSTRAINT cep_fkey_bairro FOREIGN KEY (id_bairro) REFERENCES bairro (id);
ALTER TABLE email_fornecedor ADD CONSTRAINT email_fornecedor_fkey_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id);
ALTER TABLE endereco_fornecedor ADD CONSTRAINT endereco_fornecedor_fkey_cep FOREIGN KEY (codigo_cep) REFERENCES cep (codigo_cep);
ALTER TABLE endereco_fornecedor ADD CONSTRAINT endereco_fornecedor_fkey_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id);
ALTER TABLE itempedido ADD CONSTRAINT itempedido_fkey_pedido FOREIGN KEY (id_pedido) REFERENCES pedido (id);
ALTER TABLE itempedido ADD CONSTRAINT itempedido_fkey_produto FOREIGN KEY (id_produto) REFERENCES produto (id);
ALTER TABLE lote ADD CONSTRAINT lote_fkey_localizacao FOREIGN KEY (id_localizacao) REFERENCES localizacao (id);
ALTER TABLE lote ADD CONSTRAINT lote_fkey_produto FOREIGN KEY (id_produto) REFERENCES produto (id);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_fkey_lote FOREIGN KEY (id_lote) REFERENCES lote (id);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_fkey_setor FOREIGN KEY (id_setor) REFERENCES setor (id);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_fkey_usuario FOREIGN KEY (id_usuario) REFERENCES usuario (id);
ALTER TABLE pedido ADD CONSTRAINT pedido_fkey_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id);
ALTER TABLE produto ADD CONSTRAINT produto_fkey_categoria FOREIGN KEY (id_categoria) REFERENCES categoria (id);
ALTER TABLE produto ADD CONSTRAINT produto_fkey_localizacao FOREIGN KEY (id_localizacao) REFERENCES localizacao (id);
ALTER TABLE produto ADD CONSTRAINT produto_fkey_unidade_medida FOREIGN KEY (id_unidade_medida) REFERENCES unidade_medida (id);
ALTER TABLE produto_fornecedor ADD CONSTRAINT produto_fornecedor_fkey_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id);
ALTER TABLE produto_fornecedor ADD CONSTRAINT produto_fornecedor_fkey_produto FOREIGN KEY (id_produto) REFERENCES produto (id); 
ALTER TABLE telefone_fornecedor ADD CONSTRAINT telefone_fornecedor_fkey_fornecedor FOREIGN KEY (id_fornecedor) REFERENCES fornecedor (id);
-- Complementos de integridade para a evolução integrada.
ALTER TABLE produto ADD CONSTRAINT produto_saldos_check CHECK (estoque_atual >= 0 AND estoque_minimo >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_quantidade_check CHECK (quantidade >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_datas_check CHECK (data_de_vencimento >= data_fabricacao);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_quantidade_check CHECK (quantidade > 0);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_valor_check CHECK (valor_unitario_movimentado >= 0);
ALTER TABLE itempedido ADD CONSTRAINT itempedido_quantidade_check CHECK (quantidade > 0);
ALTER TABLE itempedido ADD CONSTRAINT itempedido_preco_check CHECK (preco_unitario >= 0);
ALTER TABLE produto_fornecedor ADD CONSTRAINT produto_fornecedor_preco_check CHECK (preco_unitario_aquisicao >= 0);
ALTER TABLE pedido ADD CONSTRAINT pedido_status_check CHECK (status IN ('ABERTO', 'PENDENTE', 'PARCIAL', 'RECEBIDO', 'CANCELADO'));
ALTER TABLE usuario ADD CONSTRAINT usuario_login_check CHECK (login = lower(btrim(login)) AND length(login) > 0);

COMMENT ON COLUMN usuario.senha IS 'Hash codificado de senha; nunca armazenar senha em texto simples. Ampliar o campo nao converte valores antigos.';
COMMENT ON COLUMN usuario.login IS 'Identificador unico de autenticacao, em minusculas e sem espacos nas extremidades.';
COMMENT ON COLUMN usuario.ativo IS 'Conta liberada para autenticacao somente apos provisionamento de credenciais validas.';
COMMENT ON COLUMN itempedido.id IS 'Identificador unico do item; repeticao de produto no pedido depende da regra da aplicacao.';
