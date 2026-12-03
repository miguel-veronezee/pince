# Dicionário de dados atual

Extraído em 30/11/2026 dos catálogos PostgreSQL da base de validação com Flyway V1–V5; a seção final descreve as views de V6 (01/12/2026). Não inclui dados de usuários nem credenciais. Tipos, nulabilidade, padrões, restrições e índices refletem o esquema aplicado. Descrições existentes vêm de COMMENT ON; as ausentes foram complementadas a partir das migrações e dos serviços. `-` na coluna de padrão indica ausência de DEFAULT; a geração IDENTITY está explicitada. A descrição de negócio complementar está no [modelo relacional](diagrama.md).

## auditoria_custo_inicial

Sem descrição registrada.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | bigint | Não | GENERATED ALWAYS AS IDENTITY | Identificador único gerado para o registro de auditoria. |
| id_lote | integer | Não | - | Lote associado ao registro. |
| id_usuario | integer | Não | - | Usuário responsável pelo registro. |
| custo | numeric(14,6) | Não | - | Custo unitário inicial definido pelo administrador. |
| instante | timestamp with time zone | Não | CURRENT_TIMESTAMP | Instante de registro com fuso horário. |

Restrições:

- `auditoria_custo_inicial_custo_check`: `CHECK ((custo >= (0)::numeric))`
- `auditoria_custo_inicial_custo_not_null`: `NOT NULL custo`
- `auditoria_custo_inicial_id_lote_fkey`: `FOREIGN KEY (id_lote) REFERENCES lote(id)`
- `auditoria_custo_inicial_id_lote_key`: `UNIQUE (id_lote)`
- `auditoria_custo_inicial_id_lote_not_null`: `NOT NULL id_lote`
- `auditoria_custo_inicial_id_not_null`: `NOT NULL id`
- `auditoria_custo_inicial_id_usuario_fkey`: `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`
- `auditoria_custo_inicial_id_usuario_not_null`: `NOT NULL id_usuario`
- `auditoria_custo_inicial_instante_not_null`: `NOT NULL instante`
- `auditoria_custo_inicial_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX auditoria_custo_inicial_id_lote_key ON public.auditoria_custo_inicial USING btree (id_lote)`
- `CREATE UNIQUE INDEX auditoria_custo_inicial_pkey ON public.auditoria_custo_inicial USING btree (id)`

## auditoria_pedido

Sem descrição registrada.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | bigint | Não | GENERATED ALWAYS AS IDENTITY | Identificador único gerado para o registro de auditoria. |
| id_pedido | integer | Não | - | Pedido ao qual o registro pertence. |
| id_usuario | integer | Não | - | Usuário responsável pelo registro. |
| instante | timestamp with time zone | Não | CURRENT_TIMESTAMP | Instante de registro com fuso horário. |
| estado_anterior | character varying(20) | Sim | - | Estado antes da mudança; nulo na criação. |
| estado_novo | character varying(20) | Não | - | Estado depois da criação ou transição. |

Restrições:

- `auditoria_pedido_estado_novo_not_null`: `NOT NULL estado_novo`
- `auditoria_pedido_id_not_null`: `NOT NULL id`
- `auditoria_pedido_id_pedido_fkey`: `FOREIGN KEY (id_pedido) REFERENCES pedido(id)`
- `auditoria_pedido_id_pedido_not_null`: `NOT NULL id_pedido`
- `auditoria_pedido_id_usuario_fkey`: `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`
- `auditoria_pedido_id_usuario_not_null`: `NOT NULL id_usuario`
- `auditoria_pedido_instante_not_null`: `NOT NULL instante`
- `auditoria_pedido_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE INDEX auditoria_pedido_busca ON public.auditoria_pedido USING btree (id_pedido, instante)`
- `CREATE UNIQUE INDEX auditoria_pedido_pkey ON public.auditoria_pedido USING btree (id)`

## bairro

Tabela do bairro.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('bairro_id_seq'::regclass) | Id do bairro. |
| nome | character varying(100) | Não | - | Nome do bairro. |
| id_cidade | integer | Não | - | Referência ao cadastro de cidade. |

Restrições:

- `bairro_cidade_nome_key`: `UNIQUE (id_cidade, nome)`
- `bairro_fkey_cidade`: `FOREIGN KEY (id_cidade) REFERENCES cidade(id)`
- `bairro_id_cidade_not_null`: `NOT NULL id_cidade`
- `bairro_id_not_null`: `NOT NULL id`
- `bairro_nome_not_null`: `NOT NULL nome`
- `bairro_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX bairro_cidade_nome_key ON public.bairro USING btree (id_cidade, nome)`
- `CREATE UNIQUE INDEX bairro_pkey ON public.bairro USING btree (id)`

## categoria

Tabela da categoria do produto.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('categoria_id_seq'::regclass) | Id da categoria. |
| nome | character varying(60) | Não | - | Nome da categoria. |
| descricao | character varying(255) | Sim | - | Descrição da categoria. |

Restrições:

- `categoria_id_not_null`: `NOT NULL id`
- `categoria_nome_key`: `UNIQUE (nome)`
- `categoria_nome_not_null`: `NOT NULL nome`
- `categoria_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX categoria_nome_key ON public.categoria USING btree (nome)`
- `CREATE UNIQUE INDEX categoria_pkey ON public.categoria USING btree (id)`

## cep

Tabela do CEP.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| codigo_cep | character(8) | Não | - | Código do CEP. |
| logradouro | character varying(120) | Não | - | Logradouro do cep. |
| id_bairro | integer | Não | - | Referência ao cadastro de bairro. |

Restrições:

- `cep_codigo_cep_not_null`: `NOT NULL codigo_cep`
- `cep_fkey_bairro`: `FOREIGN KEY (id_bairro) REFERENCES bairro(id)`
- `cep_id_bairro_not_null`: `NOT NULL id_bairro`
- `cep_logradouro_not_null`: `NOT NULL logradouro`
- `cep_pkey`: `PRIMARY KEY (codigo_cep)`

Índices:

- `CREATE UNIQUE INDEX cep_pkey ON public.cep USING btree (codigo_cep)`

## cidade

Tabela da cidade.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('cidade_id_seq'::regclass) | Id da cidade. |
| nome | character varying(100) | Não | - | Nome de la cidade. |
| id_estado | integer | Não | - | Referência ao cadastro de estado. |

Restrições:

- `cidade_estado_nome_key`: `UNIQUE (id_estado, nome)`
- `cidade_fkey_estado`: `FOREIGN KEY (id_estado) REFERENCES estado(id)`
- `cidade_id_estado_not_null`: `NOT NULL id_estado`
- `cidade_id_not_null`: `NOT NULL id`
- `cidade_nome_not_null`: `NOT NULL nome`
- `cidade_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX cidade_estado_nome_key ON public.cidade USING btree (id_estado, nome)`
- `CREATE UNIQUE INDEX cidade_pkey ON public.cidade USING btree (id)`

## configuracao_sistema

Configuração global única da instalação.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | smallint | Não | - | Chave fixa 1 para impedir múltiplas configurações globais. |
| nome_organizacao | character varying(80) | Não | - | Nome exibido no cabeçalho das páginas autenticadas. |

Restrições:

- `configuracao_sistema_id_check`: `CHECK ((id = 1))`
- `configuracao_sistema_id_not_null`: `NOT NULL id`
- `configuracao_sistema_nome_organizacao_check`: `CHECK (((length(btrim((nome_organizacao)::text)) >= 1) AND (length(btrim((nome_organizacao)::text)) <= 80)))`
- `configuracao_sistema_nome_organizacao_not_null`: `NOT NULL nome_organizacao`
- `configuracao_sistema_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX configuracao_sistema_pkey ON public.configuracao_sistema USING btree (id)`

## email_fornecedor

Tabela de email do fornecedor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_fornecedor | integer | Não | - | Referência ao cadastro de fornecedor. |
| id | integer | Não | nextval('email_fornecedor_id_seq'::regclass) | Id do email do fornecedor. |
| email | character varying(100) | Não | - | Email do fornecedor. |

Restrições:

- `email_fornecedor_email_not_null`: `NOT NULL email`
- `email_fornecedor_fkey_fornecedor`: `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`
- `email_fornecedor_id_fornecedor_not_null`: `NOT NULL id_fornecedor`
- `email_fornecedor_id_not_null`: `NOT NULL id`
- `email_fornecedor_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX email_fornecedor_pkey ON public.email_fornecedor USING btree (id)`

## endereco_fornecedor

Tabela do endereço do fornecedor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('endereco_fornecedor_id_seq'::regclass) | Id do endereço do fornecedor. |
| numero | character varying(20) | Sim | - | Número do endereço do fornecedor. |
| complemento | character varying(50) | Sim | - | Complemento do endereço. |
| codigo_cep | character(8) | Não | - | CEP do endereço, referenciando o cadastro de CEP. |
| id_fornecedor | integer | Não | - | Referência ao cadastro de fornecedor. |

Restrições:

- `endereco_fornecedor_codigo_cep_not_null`: `NOT NULL codigo_cep`
- `endereco_fornecedor_fkey_cep`: `FOREIGN KEY (codigo_cep) REFERENCES cep(codigo_cep)`
- `endereco_fornecedor_fkey_fornecedor`: `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`
- `endereco_fornecedor_id_fornecedor_not_null`: `NOT NULL id_fornecedor`
- `endereco_fornecedor_id_not_null`: `NOT NULL id`
- `endereco_fornecedor_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX endereco_fornecedor_pkey ON public.endereco_fornecedor USING btree (id)`

## estado

Tabela do estado.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('estado_id_seq'::regclass) | Id do estado |
| nome | character varying(50) | Não | - | Nome do estado. |
| sigla | character(2) | Não | - | Sigla do estado. |

Restrições:

- `estado_id_not_null`: `NOT NULL id`
- `estado_nome_not_null`: `NOT NULL nome`
- `estado_pkey`: `PRIMARY KEY (id)`
- `estado_sigla_key`: `UNIQUE (sigla)`
- `estado_sigla_not_null`: `NOT NULL sigla`

Índices:

- `CREATE UNIQUE INDEX estado_pkey ON public.estado USING btree (id)`
- `CREATE UNIQUE INDEX estado_sigla_key ON public.estado USING btree (sigla)`

## fornecedor

Tabela do fornecedor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('fornecedor_id_seq'::regclass) | Id do fornecedor. |
| cnpj | character varying(14) | Não | - | CNPJ do fornecedor. |
| nome | character varying(100) | Não | - | Nome do fornecedor. |
| descricao | character varying(500) | Não | - | Descrição do fornecedor. |

Restrições:

- `fornecedor_cnpj_key`: `UNIQUE (cnpj)`
- `fornecedor_cnpj_not_null`: `NOT NULL cnpj`
- `fornecedor_descrição_not_null`: `NOT NULL descricao`
- `fornecedor_id_not_null`: `NOT NULL id`
- `fornecedor_nome_not_null`: `NOT NULL nome`
- `fornecedor_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX fornecedor_cnpj_key ON public.fornecedor USING btree (cnpj)`
- `CREATE UNIQUE INDEX fornecedor_pkey ON public.fornecedor USING btree (id)`
- `CREATE INDEX idx_fornecedor_cnpj ON public.fornecedor USING btree (cnpj)`
- `CREATE INDEX idx_fornecedor_nome ON public.fornecedor USING btree (nome)`

## itempedido

Tabela do item pedido.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('itempedido_id_seq'::regclass) | Identificador unico do item; repeticao de produto no pedido depende da regra da aplicacao. |
| quantidade | numeric(14,3) | Não | - | Quantidade de item pedido. |
| preco_unitario | numeric(10,2) | Não | - | Preço por unidade de item pedido. |
| id_pedido | integer | Não | - | Pedido ao qual o registro pertence. |
| id_produto | integer | Não | - | Referência ao cadastro de produto. |
| quantidade_recebida | numeric(14,3) | Não | 0 | Total recebido para o item, limitado à quantidade pedida. |

Restrições:

- `item_recebido_check`: `CHECK (((quantidade_recebida >= (0)::numeric) AND (quantidade_recebida <= quantidade)))`
- `itempedido_fkey_pedido`: `FOREIGN KEY (id_pedido) REFERENCES pedido(id)`
- `itempedido_fkey_produto`: `FOREIGN KEY (id_produto) REFERENCES produto(id)`
- `itempedido_id_not_null`: `NOT NULL id`
- `itempedido_id_pedido_not_null`: `NOT NULL id_pedido`
- `itempedido_id_produto_not_null`: `NOT NULL id_produto`
- `itempedido_pkey`: `PRIMARY KEY (id)`
- `itempedido_preco_check`: `CHECK ((preco_unitario >= (0)::numeric))`
- `itempedido_preco_unitario_not_null`: `NOT NULL preco_unitario`
- `itempedido_quantidade_check`: `CHECK ((quantidade > (0)::numeric))`
- `itempedido_quantidade_not_null`: `NOT NULL quantidade`
- `itempedido_quantidade_recebida_not_null`: `NOT NULL quantidade_recebida`

Índices:

- `CREATE INDEX idx_itempedido_pedido ON public.itempedido USING btree (id_pedido)`
- `CREATE INDEX idx_itempedido_produto ON public.itempedido USING btree (id_produto)`
- `CREATE UNIQUE INDEX itempedido_pkey ON public.itempedido USING btree (id)`

## localizacao

Tabela da localização.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('localizacao_id_seq'::regclass) | Id da localização. |
| galpao | character varying(50) | Não | - | Galpão da localização. |
| corredor | character varying(30) | Não | - | Corredor da localização. |
| prateleira | character varying(30) | Não | - | Prateleira da localização. |
| posicao | character varying(30) | Não | - | Posição na prateleira. |

Restrições:

- `localizacao_corredor_not_null`: `NOT NULL corredor`
- `localizacao_galpao_not_null`: `NOT NULL galpao`
- `localizacao_id_not_null`: `NOT NULL id`
- `localizacao_pkey`: `PRIMARY KEY (id)`
- `localizacao_posicao_key`: `UNIQUE (galpao, corredor, prateleira, posicao)`
- `localizacao_posicao_not_null`: `NOT NULL posicao`
- `localizacao_prateleira_not_null`: `NOT NULL prateleira`

Índices:

- `CREATE UNIQUE INDEX localizacao_pkey ON public.localizacao USING btree (id)`
- `CREATE UNIQUE INDEX localizacao_posicao_key ON public.localizacao USING btree (galpao, corredor, prateleira, posicao)`

## lote

Tabela do lote.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('lote_id_seq'::regclass) | Id do lote. |
| numero_lote | character varying(50) | Não | - | Número do lote. |
| data_de_vencimento | date | Sim | - | Data de Vencimento. |
| quantidade | numeric(14,3) | Não | - | Quantidade de lote. |
| data_fabricacao | date | Sim | - | Data de fabricação. |
| id_localizacao | integer | Não | - | Referência ao cadastro de localizacao. |
| id_produto | integer | Não | - | Referência ao cadastro de produto. |
| custo_medio | numeric(14,6) | Sim | - | Custo médio ponderado do lote; nulo quando o legado ainda precisa de definição. |

Restrições:

- `lote_custo_check`: `CHECK ((custo_medio >= (0)::numeric))`
- `lote_datas_check`: `CHECK ((data_de_vencimento >= data_fabricacao))`
- `lote_fkey_localizacao`: `FOREIGN KEY (id_localizacao) REFERENCES localizacao(id)`
- `lote_fkey_produto`: `FOREIGN KEY (id_produto) REFERENCES produto(id)`
- `lote_id_localizacao_not_null`: `NOT NULL id_localizacao`
- `lote_id_not_null`: `NOT NULL id`
- `lote_id_produto_not_null`: `NOT NULL id_produto`
- `lote_numero_lote_not_null`: `NOT NULL numero_lote`
- `lote_pkey`: `PRIMARY KEY (id)`
- `lote_quantidade_check`: `CHECK ((quantidade >= (0)::numeric))`
- `lote_quantidade_not_null`: `NOT NULL quantidade`

Índices:

- `CREATE INDEX idx_lote_localizacao ON public.lote USING btree (id_localizacao)`
- `CREATE INDEX idx_lote_numero ON public.lote USING btree (numero_lote)`
- `CREATE INDEX idx_lote_produto ON public.lote USING btree (id_produto)`
- `CREATE INDEX idx_lote_vencimento ON public.lote USING btree (data_de_vencimento)`
- `CREATE UNIQUE INDEX lote_pkey ON public.lote USING btree (id)`

## movimentacao

Tabela da movimentação.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('movimentacao_id_seq'::regclass) | Id movimentação. |
| data_movimentacao | timestamp without time zone | Não | - | Data da movimentação. |
| quantidade | numeric(14,3) | Não | - | Quantidade da movimentação. |
| tipo | character(1) | Não | - | Tipo da movimentação, E para entrada ou S para saída. |
| id_lote | integer | Não | - | Lote associado ao registro. |
| id_usuario | integer | Não | - | Usuário responsável pelo registro. |
| id_setor | integer | Não | - | Referência ao cadastro de setor. |
| valor_unitario_movimentado | numeric(10,2) | Não | - | Valor unitário movimentado. |
| chave_operacao | uuid | Sim | - | UUID de idempotência. Registros históricos podem não ter chave; novas operações exigem chave. |
| id_item_pedido | integer | Sim | - | Item de compra recebido; nulo em movimentações avulsas. |

Restrições:

- `movimentacao_chave_operacao_key`: `UNIQUE (chave_operacao)`
- `movimentacao_data_movimentacao_not_null`: `NOT NULL data_movimentacao`
- `movimentacao_fkey_lote`: `FOREIGN KEY (id_lote) REFERENCES lote(id)`
- `movimentacao_fkey_setor`: `FOREIGN KEY (id_setor) REFERENCES setor(id)`
- `movimentacao_fkey_usuario`: `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`
- `movimentacao_id_item_pedido_fkey`: `FOREIGN KEY (id_item_pedido) REFERENCES itempedido(id)`
- `movimentacao_id_lote_not_null`: `NOT NULL id_lote`
- `movimentacao_id_not_null`: `NOT NULL id`
- `movimentacao_id_setor_not_null`: `NOT NULL id_setor`
- `movimentacao_id_usuario_not_null`: `NOT NULL id_usuario`
- `movimentacao_pkey`: `PRIMARY KEY (id)`
- `movimentacao_quantidade_check`: `CHECK ((quantidade > (0)::numeric))`
- `movimentacao_quantidade_not_null`: `NOT NULL quantidade`
- `movimentacao_tipo_check`: `CHECK ((tipo = ANY (ARRAY['S'::bpchar, 'E'::bpchar])))`
- `movimentacao_tipo_not_null`: `NOT NULL tipo`
- `movimentacao_valor_check`: `CHECK ((valor_unitario_movimentado >= (0)::numeric))`
- `movimentacao_valor_unitario_movimentado_not_null`: `NOT NULL valor_unitario_movimentado`

Índices:

- `CREATE INDEX idx_movimentacao_data ON public.movimentacao USING btree (data_movimentacao)`
- `CREATE INDEX idx_movimentacao_lote ON public.movimentacao USING btree (id_lote)`
- `CREATE INDEX idx_movimentacao_setor ON public.movimentacao USING btree (id_setor)`
- `CREATE INDEX idx_movimentacao_tipo ON public.movimentacao USING btree (tipo)`
- `CREATE INDEX idx_movimentacao_tipo_data ON public.movimentacao USING btree (tipo, data_movimentacao)`
- `CREATE INDEX idx_movimentacao_usuario ON public.movimentacao USING btree (id_usuario)`
- `CREATE INDEX idx_movimento_lote_data ON public.movimentacao USING btree (id_lote, data_movimentacao)`
- `CREATE INDEX idx_saida_data ON public.movimentacao USING btree (data_movimentacao, id) WHERE (tipo = 'S'::bpchar)`
- `CREATE INDEX idx_saida_setor_data ON public.movimentacao USING btree (id_setor, data_movimentacao) WHERE (tipo = 'S'::bpchar)`
- `CREATE UNIQUE INDEX movimentacao_chave_operacao_key ON public.movimentacao USING btree (chave_operacao)`
- `CREATE UNIQUE INDEX movimentacao_pkey ON public.movimentacao USING btree (id)`

## pedido

Tabela de ordem de compra de pedidos.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('pedido_id_seq'::regclass) | Id do pedido. |
| data_pedido | timestamp without time zone | Não | - | Data e horário do pedido. |
| status | character varying(20) | Não | - | Status do pedido. ABERTO PENDENTE PARCIAL RECEBIDO CANCELADO |
| id_fornecedor | integer | Não | - | Referência ao cadastro de fornecedor. |
| legado | boolean | Não | false | Indica pedido anterior à migração, bloqueado para alteração automática. |

Restrições:

- `pedido_data_pedido_not_null`: `NOT NULL data_pedido`
- `pedido_fkey_fornecedor`: `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`
- `pedido_id_fornecedor_not_null`: `NOT NULL id_fornecedor`
- `pedido_id_not_null`: `NOT NULL id`
- `pedido_legado_not_null`: `NOT NULL legado`
- `pedido_pkey`: `PRIMARY KEY (id)`
- `pedido_status_check`: `CHECK (((status)::text = ANY (ARRAY[('ABERTO'::character varying)::text, ('PENDENTE'::character varying)::text, ('PARCIAL'::character varying)::text, ('RECEBIDO'::character varying)::text, ('CANCELADO'::character varying)::text])))`
- `pedido_status_not_null`: `NOT NULL status`

Índices:

- `CREATE INDEX idx_pedido_data ON public.pedido USING btree (data_pedido)`
- `CREATE INDEX idx_pedido_data_status ON public.pedido USING btree (data_pedido, status)`
- `CREATE INDEX idx_pedido_fornecedor ON public.pedido USING btree (id_fornecedor)`
- `CREATE INDEX idx_pedido_status ON public.pedido USING btree (status)`
- `CREATE UNIQUE INDEX pedido_pkey ON public.pedido USING btree (id)`

## preferencia_usuario

Preferências visuais por usuário.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_usuario | integer | Não | - | PK e FK da conta proprietária das preferências. |
| tema | character varying(10) | Não | 'claro'::character varying | Tema visual: claro ou escuro. |
| densidade | character varying(12) | Não | 'confortavel'::character varying | Espaçamento das células das tabelas. |

Restrições:

- `preferencia_usuario_densidade_check`: `CHECK (((densidade)::text = ANY ((ARRAY['confortavel'::character varying, 'compacta'::character varying])::text[])))`
- `preferencia_usuario_densidade_not_null`: `NOT NULL densidade`
- `preferencia_usuario_id_usuario_fkey`: `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`
- `preferencia_usuario_id_usuario_not_null`: `NOT NULL id_usuario`
- `preferencia_usuario_pkey`: `PRIMARY KEY (id_usuario)`
- `preferencia_usuario_tema_check`: `CHECK (((tema)::text = ANY ((ARRAY['claro'::character varying, 'escuro'::character varying])::text[])))`
- `preferencia_usuario_tema_not_null`: `NOT NULL tema`

Índices:

- `CREATE UNIQUE INDEX preferencia_usuario_pkey ON public.preferencia_usuario USING btree (id_usuario)`

## produto

Tabela do produto.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('produto_id_seq'::regclass) | Id produto. |
| nome | character varying(100) | Não | - | Nome do produto. |
| descricao | character varying(255) | Não | - | Descrição produto. |
| codigo_barras | character varying(50) | Não | - | Código de barras do produto. |
| estoque_atual | numeric(14,3) | Não | - | Estoque atual do produto. |
| estoque_minimo | numeric(14,3) | Não | - | Estoque minpimo do produto. |
| id_categoria | integer | Não | - | Referência ao cadastro de categoria. |
| id_unidade_medida | integer | Não | - | Referência ao cadastro de unidade medida. |
| id_localizacao | integer | Não | - | Referência ao cadastro de localizacao. |

Restrições:

- `produto_codigo_barras_key`: `UNIQUE (codigo_barras)`
- `produto_codigo_barras_not_null`: `NOT NULL codigo_barras`
- `produto_descricao_not_null`: `NOT NULL descricao`
- `produto_estoque_atual_not_null`: `NOT NULL estoque_atual`
- `produto_estoque_minimo_not_null`: `NOT NULL estoque_minimo`
- `produto_fkey_categoria`: `FOREIGN KEY (id_categoria) REFERENCES categoria(id)`
- `produto_fkey_localizacao`: `FOREIGN KEY (id_localizacao) REFERENCES localizacao(id)`
- `produto_fkey_unidade_medida`: `FOREIGN KEY (id_unidade_medida) REFERENCES unidade_medida(id)`
- `produto_id_categoria_not_null`: `NOT NULL id_categoria`
- `produto_id_localizacao_not_null`: `NOT NULL id_localizacao`
- `produto_id_not_null`: `NOT NULL id`
- `produto_id_unidade_medida_not_null`: `NOT NULL id_unidade_medida`
- `produto_nome_not_null`: `NOT NULL nome`
- `produto_pkey`: `PRIMARY KEY (id)`
- `produto_saldos_check`: `CHECK (((estoque_atual >= (0)::numeric) AND (estoque_minimo >= (0)::numeric)))`

Índices:

- `CREATE INDEX idx_produto_categoria ON public.produto USING btree (id_categoria)`
- `CREATE INDEX idx_produto_codigo_barras ON public.produto USING btree (codigo_barras)`
- `CREATE INDEX idx_produto_estoque ON public.produto USING btree (estoque_atual, estoque_minimo)`
- `CREATE INDEX idx_produto_localizacao ON public.produto USING btree (id_localizacao)`
- `CREATE INDEX idx_produto_nome ON public.produto USING btree (nome)`
- `CREATE UNIQUE INDEX produto_codigo_barras_key ON public.produto USING btree (codigo_barras)`
- `CREATE UNIQUE INDEX produto_pkey ON public.produto USING btree (id)`

## produto_fornecedor

Tabela de produtos com fornecedor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_produto | integer | Não | - | Referência ao cadastro de produto. |
| id_fornecedor | integer | Não | - | Referência ao cadastro de fornecedor. |
| preco_unitario_aquisicao | numeric(10,2) | Não | - | Proço por unidade de aquisição. |
| codigo_referencia_fornecedor | character varying(50) | Não | - | Para unificar tipos que não são universais. |

Restrições:

- `produto_fornecedor_codigo_referencia_fornecedor_not_null`: `NOT NULL codigo_referencia_fornecedor`
- `produto_fornecedor_fkey_fornecedor`: `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`
- `produto_fornecedor_fkey_produto`: `FOREIGN KEY (id_produto) REFERENCES produto(id)`
- `produto_fornecedor_id_fornecedor_not_null`: `NOT NULL id_fornecedor`
- `produto_fornecedor_id_produto_not_null`: `NOT NULL id_produto`
- `produto_fornecedor_pkey`: `PRIMARY KEY (id_produto, id_fornecedor)`
- `produto_fornecedor_preco_check`: `CHECK ((preco_unitario_aquisicao >= (0)::numeric))`
- `produto_fornecedor_preco_unitario_aquisicao_not_null`: `NOT NULL preco_unitario_aquisicao`

Índices:

- `CREATE INDEX idx_produto_fornecedor_fornecedor ON public.produto_fornecedor USING btree (id_fornecedor)`
- `CREATE INDEX idx_produto_fornecedor_inverso ON public.produto_fornecedor USING btree (id_fornecedor, id_produto)`
- `CREATE INDEX idx_produto_fornecedor_produto ON public.produto_fornecedor USING btree (id_produto)`
- `CREATE UNIQUE INDEX produto_fornecedor_pkey ON public.produto_fornecedor USING btree (id_produto, id_fornecedor)`

## saldo_inicial_migracao

Sem descrição registrada.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_lote | integer | Não | - | Identificador do lote fotografado; chave primária sem FK por preservar o retrato da migração. |
| quantidade | numeric(14,3) | Sim | - | Saldo fotografado no momento da migração. |
| custo_medio | numeric(14,6) | Sim | - | Custo médio conhecido na migração; pode ser nulo. |
| instante | timestamp with time zone | Sim | - | Instante da fotografia inicial da migração V2. |

Restrições:

- `saldo_inicial_migracao_id_lote_not_null`: `NOT NULL id_lote`
- `saldo_inicial_migracao_pkey`: `PRIMARY KEY (id_lote)`

Índices:

- `CREATE UNIQUE INDEX saldo_inicial_migracao_pkey ON public.saldo_inicial_migracao USING btree (id_lote)`

## setor

Tabela do setor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('setor_id_seq'::regclass) | Id do setor. |
| nome | character varying(100) | Não | - | Nome do setor. |
| centro_custo | character varying(10) | Não | - | centro custo. |

Restrições:

- `setor_centro_custo_key`: `UNIQUE (centro_custo)`
- `setor_centro_custo_not_null`: `NOT NULL centro_custo`
- `setor_id_not_null`: `NOT NULL id`
- `setor_nome_key`: `UNIQUE (nome)`
- `setor_nome_not_null`: `NOT NULL nome`
- `setor_pkey`: `PRIMARY KEY (id)`

Índices:

- `CREATE UNIQUE INDEX setor_centro_custo_key ON public.setor USING btree (centro_custo)`
- `CREATE UNIQUE INDEX setor_nome_key ON public.setor USING btree (nome)`
- `CREATE UNIQUE INDEX setor_pkey ON public.setor USING btree (id)`

## telefone_fornecedor

Tabela do telefone do fornecedor.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('telefone_fornecedor_id_seq'::regclass) | Id do telefone. |
| tipo | character varying(20) | Não | - | Tipo do telefone, se é fixo, celular ou outro. |
| numero | character varying(20) | Não | - | Número do fornecedor. |
| id_fornecedor | integer | Não | - | Referência ao cadastro de fornecedor. |

Restrições:

- `telefone_fornecedor_fkey_fornecedor`: `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`
- `telefone_fornecedor_id_fornecedor_not_null`: `NOT NULL id_fornecedor`
- `telefone_fornecedor_id_not_null`: `NOT NULL id`
- `telefone_fornecedor_numero_not_null`: `NOT NULL numero`
- `telefone_fornecedor_pkey`: `PRIMARY KEY (id)`
- `telefone_fornecedor_tipo_not_null`: `NOT NULL tipo`

Índices:

- `CREATE INDEX idx_telefone_fornecedor ON public.telefone_fornecedor USING btree (id_fornecedor)`
- `CREATE UNIQUE INDEX telefone_fornecedor_pkey ON public.telefone_fornecedor USING btree (id)`

## unidade_medida

Tabela da unidade de medida do produto.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('unidade_medida_id_seq'::regclass) | Id unidade medida. |
| sigla | character varying(10) | Não | - | Sigla da unidade de medida. |
| nome | character varying(50) | Não | - | Nome da unidade de medida. |

Restrições:

- `unidade_medida_id_not_null`: `NOT NULL id`
- `unidade_medida_nome_not_null`: `NOT NULL nome`
- `unidade_medida_pkey`: `PRIMARY KEY (id)`
- `unidade_medida_sigla_key`: `UNIQUE (sigla)`
- `unidade_medida_sigla_not_null`: `NOT NULL sigla`

Índices:

- `CREATE UNIQUE INDEX unidade_medida_pkey ON public.unidade_medida USING btree (id)`
- `CREATE UNIQUE INDEX unidade_medida_sigla_key ON public.unidade_medida USING btree (sigla)`

## usuario

Tabela do Usuário.

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('usuario_id_seq'::regclass) | Id do Usuário. |
| nome | character varying(60) | Não | - | Nome do usuário. |
| senha | character varying(255) | Não | - | Hash codificado de senha; nunca armazenar senha em texto simples. Ampliar o campo nao converte valores antigos. |
| login | character varying(60) | Não | - | Identificador unico de autenticacao, em minusculas e sem espacos nas extremidades. |
| ativo | boolean | Não | false | Conta liberada para autenticacao somente apos provisionamento de credenciais validas. |
| nivel_acesso | character varying(20) | Não | - | Nível de acesso do usuário. |

Restrições:

- `usuario_ativo_not_null`: `NOT NULL ativo`
- `usuario_id_not_null`: `NOT NULL id`
- `usuario_login_check`: `CHECK ((((login)::text = lower(btrim((login)::text))) AND (length((login)::text) > 0)))`
- `usuario_login_key`: `UNIQUE (login)`
- `usuario_login_not_null`: `NOT NULL login`
- `usuario_nivel_acesso_not_null`: `NOT NULL nivel_acesso`
- `usuario_nome_not_null`: `NOT NULL nome`
- `usuario_pkey`: `PRIMARY KEY (id)`
- `usuario_senha_not_null`: `NOT NULL senha`

Índices:

- `CREATE UNIQUE INDEX usuario_login_key ON public.usuario USING btree (login)`
- `CREATE UNIQUE INDEX usuario_pkey ON public.usuario USING btree (id)`

## Views

| View | Migração | Finalidade | Principais colunas |
|---|---|---|---|
| `vw_estoque_minimo` | V2 | Produtos abaixo do mínimo, usada pela aplicação | id, nome, estoque_atual, estoque_minimo |
| `vw_saidas` | V2 | Movimentações de saída, usada pela aplicação | colunas de movimentacao com tipo = 'S' |
| `vw_produtos_fornecedores` | V2 | Vínculo produto × fornecedor, usada pela aplicação | id, nome, id_fornecedor, preco_unitario_aquisicao |
| `vw_consumo_categoria` | V2 | Consumo agregado por categoria e unidade | id_categoria, id_unidade_medida, quantidade, valor |
| `vw_relatorio_estoque_minimo` | V6 | Relatório 1 completo | id_produto, codigo_barras, produto, categoria, unidade, localizacao, estoque_atual, estoque_minimo, quantidade_faltante |
| `vw_relatorio_saidas` | V6 | Relatório 2 completo | id_movimentacao, data_movimentacao, produto, categoria, unidade, numero_lote, setor, centro_custo, responsavel, quantidade, valor_unitario_movimentado, valor_total |
| `vw_relatorio_produtos_fornecedores` | V6 | Relatório 3 completo | id_produto, produto, categoria, fornecedor, cnpj, telefones, codigo_referencia_fornecedor, preco_unitario_aquisicao |
| `vw_relatorio_consumo_categoria` | V6 | Relatório 4 completo | categoria, unidade, produtos_com_saida, movimentos, quantidade, valor_total |
| `vw_relatorio_pedidos` | V6 | Relatório 5: compras | id_pedido, data_pedido, status, fornecedor, itens, quantidade_pedida, quantidade_recebida, valor_total, percentual_recebido |
