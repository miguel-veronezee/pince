# Modelo relacional atual

Conferido com as migrações V1–V6 em 01/12/2026. Quantidades são numeric(14,3); custo médio é numeric(14,6). A movimentação pode não pertencer a item de compra. Cada lote possui no máximo uma definição auditada de custo inicial. A fotografia saldo_inicial_migracao não tem FK. V4 acrescenta preferências por usuário e configuração global; V5 acrescenta índices e V6 acrescenta views de relatório, sem novas entidades. VPP/PDF/HTML são históricos.

```mermaid
erDiagram

    ESTADO ||--o{ CIDADE : possui
    CIDADE ||--o{ BAIRRO : possui
    BAIRRO ||--o{ CEP : possui
    CEP ||--o{ ENDERECO_FORNECEDOR : localiza

    FORNECEDOR ||--o{ ENDERECO_FORNECEDOR : possui
    FORNECEDOR ||--o{ EMAIL_FORNECEDOR : possui
    FORNECEDOR ||--o{ TELEFONE_FORNECEDOR : possui

    CATEGORIA ||--o{ PRODUTO : classifica
    UNIDADE_MEDIDA ||--o{ PRODUTO : utiliza
    LOCALIZACAO ||--o{ PRODUTO : armazena

    PRODUTO ||--o{ PRODUTO_FORNECEDOR : possui
    FORNECEDOR ||--o{ PRODUTO_FORNECEDOR : fornece

    FORNECEDOR ||--o{ PEDIDO : recebe

    PEDIDO ||--o{ ITEMPEDIDO : contem
    PRODUTO ||--o{ ITEMPEDIDO : participa

    PRODUTO ||--o{ LOTE : possui
    LOCALIZACAO ||--o{ LOTE : armazena

    LOTE ||--o{ MOVIMENTACAO : gera

    USUARIO ||--o{ MOVIMENTACAO : registra

    SETOR ||--o{ MOVIMENTACAO : recebe

    ITEMPEDIDO |o--o{ MOVIMENTACAO : recebimento
    PEDIDO ||--o{ AUDITORIA_PEDIDO : historico
    USUARIO ||--o{ AUDITORIA_PEDIDO : responsavel
    LOTE ||--o| AUDITORIA_CUSTO_INICIAL : custo_inicial
    USUARIO ||--o{ AUDITORIA_CUSTO_INICIAL : define
    USUARIO ||--o| PREFERENCIA_USUARIO : personaliza

    PREFERENCIA_USUARIO {
        INT id_usuario PK,FK
        VARCHAR tema
        VARCHAR densidade
    }
    CONFIGURACAO_SISTEMA {
        SMALLINT id PK
        VARCHAR nome_organizacao
    }

    AUDITORIA_PEDIDO {
        BIGINT id PK
        INT id_pedido FK
        INT id_usuario FK
        TIMESTAMPTZ instante
        VARCHAR estado_anterior
        VARCHAR estado_novo
    }
    AUDITORIA_CUSTO_INICIAL {
        BIGINT id PK
        INT id_lote FK,UK
        INT id_usuario FK
        NUMERIC custo
        TIMESTAMPTZ instante
    }
    SALDO_INICIAL_MIGRACAO {
        INT id_lote PK
        NUMERIC quantidade
        NUMERIC custo_medio
        TIMESTAMPTZ instante
    }
    ESTADO {
        SERIAL id PK
        VARCHAR nome
        CHAR sigla
    }

    CIDADE {
        SERIAL id PK
        VARCHAR nome
        INT id_estado FK
    }

    BAIRRO {
        SERIAL id PK
        VARCHAR nome
        INT id_cidade FK
    }

    CEP {
        CHAR codigo_cep PK
        VARCHAR logradouro
        INT id_bairro FK
    }

    FORNECEDOR {
        SERIAL id PK
        VARCHAR cnpj
        VARCHAR nome
        VARCHAR descricao
    }

    EMAIL_FORNECEDOR {
        SERIAL id PK
        VARCHAR email
        INT id_fornecedor FK
    }

    TELEFONE_FORNECEDOR {
        SERIAL id PK
        VARCHAR numero
        VARCHAR tipo
        INT id_fornecedor FK
    }

    ENDERECO_FORNECEDOR {
        SERIAL id PK
        VARCHAR numero
        VARCHAR complemento
        CHAR codigo_cep FK
        INT id_fornecedor FK
    }

    CATEGORIA {
        SERIAL id PK
        VARCHAR nome
        VARCHAR descricao
    }

    UNIDADE_MEDIDA {
        SERIAL id PK
        VARCHAR sigla
        VARCHAR nome
    }

    LOCALIZACAO {
        SERIAL id PK
        VARCHAR galpao
        VARCHAR corredor
        VARCHAR prateleira
        VARCHAR posicao
    }

    PRODUTO {
        SERIAL id PK
        VARCHAR nome
        VARCHAR descricao
        VARCHAR codigo_barras
        NUMERIC estoque_atual
        NUMERIC estoque_minimo
        INT id_categoria FK
        INT id_unidade_medida FK
        INT id_localizacao FK
    }

    PRODUTO_FORNECEDOR {
        INT id_produto PK
        INT id_fornecedor PK
        NUMERIC preco_unitario_aquisicao
        VARCHAR codigo_referencia_fornecedor
    }

    PEDIDO {
        SERIAL id PK
        TIMESTAMP data_pedido
        VARCHAR status
        BOOLEAN legado
        INT id_fornecedor FK
    }

    ITEMPEDIDO {
        SERIAL id PK
        INT id_pedido FK
        INT id_produto FK
        NUMERIC quantidade
        NUMERIC preco_unitario
        NUMERIC quantidade_recebida
    }

    LOTE {
        SERIAL id PK
        VARCHAR numero_lote
        NUMERIC custo_medio
        DATE data_fabricacao
        DATE data_de_vencimento
        NUMERIC quantidade
        INT id_produto FK
        INT id_localizacao FK
    }

    USUARIO {
        SERIAL id PK
        VARCHAR nome
        VARCHAR login UK
        BOOLEAN ativo
        VARCHAR senha
        VARCHAR nivel_acesso
    }

    SETOR {
        SERIAL id PK
        VARCHAR nome
        VARCHAR centro_custo
    }

    MOVIMENTACAO {
        SERIAL id PK
        TIMESTAMP data_movimentacao
        NUMERIC quantidade
        CHAR tipo
        NUMERIC valor_unitario_movimentado
        INT id_lote FK
        INT id_usuario FK
        INT id_setor FK
        UUID chave_operacao UK
        INT id_item_pedido FK
    }
```

## Relacionamentos e Cardinalidades

estado (1:N) cidade
- Um estado pode possuir várias cidades, mas cada cidade pertence a apenas um estado.

cidade (1:N) bairro
- Uma cidade pode possuir vários bairros, mas cada bairro pertence a apenas uma cidade.

bairro (1:N) cep
- Um bairro pode possuir vários CEPs, porém cada CEP está vinculado a um único bairro.

cep (1:N) endereco_fornecedor
- Um CEP pode estar associado a vários endereços de fornecedores, mas cada endereço possui apenas um CEP.

fornecedor (1:N) endereco_fornecedor
- Um fornecedor pode possuir mais de um endereço, como matriz e filiais.

fornecedor (1:N) email_fornecedor
- Um fornecedor pode possuir diversos e-mails para diferentes departamentos ou contatos.

fornecedor (1:N) telefone_fornecedor
- Um fornecedor pode possuir múltiplos telefones de contato.

categoria (1:N) produto
- Uma categoria agrupa diversos produtos, enquanto cada produto pertence a uma única categoria.

unidade_medida (1:N) produto
- Uma unidade de medida pode ser utilizada por diversos produtos.

localizacao (1:N) produto
- Uma localização pode armazenar diversos produtos.

produto (N:N) fornecedor
- Um produto pode ser fornecido por vários fornecedores e um fornecedor pode fornecer vários produtos.
- Este relacionamento foi implementado pela entidade associativa produto_fornecedor.

fornecedor (1:N) pedido
- Um fornecedor pode receber diversos pedidos de compra ao longo do tempo.

pedido (1:N) itempedido
- Um pedido pode conter vários itens.

produto (1:N) itempedido
- Um produto pode estar presente em diversos pedidos diferentes.

produto (1:N) lote
- Um produto pode possuir vários lotes distintos para rastreabilidade e controle de validade.

localizacao (1:N) lote
- Uma localização pode armazenar diversos lotes de produtos.

lote (1:N) movimentacao
- Um lote pode sofrer várias movimentações de entrada e saída ao longo de sua existência.

usuario (1:N) movimentacao
- Um usuário pode registrar várias movimentações de estoque.

setor (1:N) movimentacao
- Um setor pode solicitar ou receber diversas movimentações de materiais.

---

## Normalização

O modelo de dados do PINCE encontra-se normalizado até a **Terceira Forma Normal (3FN)**, garantindo integridade, consistência e redução de redundâncias.

### 1FN - Primeira Forma Normal

- Todos os atributos são atômicos.
- Não existem grupos repetitivos.
- Informações multivaloradas foram separadas em entidades próprias, como:
  - telefone_fornecedor
  - email_fornecedor
  - endereco_fornecedor

### 2FN - Segunda Forma Normal

- Todas as tabelas encontram-se na Primeira Forma Normal.
- Não existem dependências parciais de chave.
- Nas tabelas associativas, os atributos dependem integralmente da chave composta.
- Exemplo:
  - produto_fornecedor(id_produto, id_fornecedor)
  - preco_unitario_aquisicao e codigo_referencia_fornecedor dependem da combinação completa das duas chaves.

### 3FN - Terceira Forma Normal

- Não existem dependências transitivas entre atributos não-chave.
- Informações geográficas foram separadas em:
  - estado
  - cidade
  - bairro
  - cep
- Informações de classificação e organização foram isoladas em entidades próprias:
  - categoria
  - unidade_medida
  - localizacao
- Dados de contato dos fornecedores foram separados para evitar redundância.

### Conclusão

O banco de dados encontra-se na Terceira Forma Normal (3FN), apresentando baixo nível de redundância, boa integridade referencial e estrutura adequada para suportar as operações de controle de estoque, compras, rastreabilidade de lotes e movimentações do sistema PINCE.


## Saldos materializados

`configuracao_sistema` é independente das contas e possui chave fixa `id = 1`. Cada conta possui zero ou uma linha em `preferencia_usuario`; na ausência dela, o serviço aplica os padrões. As relações do diagrama representam as FKs do banco; a regra de manter pelo menos um item em um pedido novo é aplicada pelo serviço de compras.

Saldo de produto, saldo de lote, custo médio e quantidade recebida são agregados armazenados deliberadamente. As procedures mantêm sua consistência transacional; a normalização dos cadastros não significa ausência total de redundância no modelo operacional.
