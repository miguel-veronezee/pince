# PINCE — Plataforma Integrada de Controle de Estoque

**Trabalho Final Integrado de Programação II, Engenharia de Software I e Banco de Dados II** — Ciência da Computação, UNOESC São Miguel do Oeste.

| Integrante | Matrícula |
|---|---|
| André Gabriel Sikorski Boeno | 438957 |
| Ismael Stefanello Signor | 453522 |
| Matheus Guaresi Furlan | 448865 |
| Miguel Veroneze Rodrigues | 446131 |

## Resumo

O PINCE é uma aplicação web para controlar os materiais de um almoxarifado. Reúne produtos, fornecedores, lotes, entradas, saídas e pedidos de compra em uma mesma base de dados. Cada movimentação identifica o usuário responsável e o setor envolvido, e os relatórios permitem localizar materiais, acompanhar o consumo e identificar produtos que precisam de reposição. O sistema foi desenvolvido em Java 21 com Spring Boot e PostgreSQL. As regras de estoque combinam validação em Java com procedures transacionais no banco de dados, e o histórico é protegido por triggers. Este artigo descreve o modelo de negócio, as telas, o banco de dados (modelo relacional, normalização, dicionário de dados, scripts, relatórios, privilégios e backup), os modelos UML, o planejamento e os resultados do projeto.

**Palavras-chave:** almoxarifado; controle de estoque; programação orientada a objetos; banco de dados relacional; UML.

## Sumário

1. [Introdução](#1-introdução)
2. [Modelo de negócio](#2-modelo-de-negócio)
3. [Planejamento e atividades desenvolvidas](#3-planejamento-e-atividades-desenvolvidas)
4. [Requisitos](#4-requisitos)
5. [Desenvolvimento da aplicação](#5-desenvolvimento-da-aplicação)
6. [Telas do sistema](#6-telas-do-sistema)
7. [Banco de dados](#7-banco-de-dados)
8. [Scripts dos relatórios (SELECTs)](#8-scripts-dos-relatórios-selects)
9. [Diagramas UML](#9-diagramas-uml)
10. [Resultados e testes](#10-resultados-e-testes)
11. [Conclusões](#11-conclusões)
12. [Como executar](#12-como-executar)
13. [Referências](#referências)

## 1 Introdução

Um almoxarifado precisa saber o que tem disponível, onde cada material está e como o saldo mudou ao longo do tempo. Quando esse controle é feito sem um sistema, é comum que o saldo registrado divirja do saldo físico, que a origem de uma retirada não possa ser rastreada e que a necessidade de reposição só seja percebida quando o material acaba.

O objetivo do trabalho é construir um sistema que organize esse fluxo, do cadastro do produto até a compra e a distribuição aos setores, aplicando de forma integrada os conteúdos das três disciplinas: **Programação II** (orientação a objetos, persistência e documentação de código), **Engenharia de Software I** (requisitos, modelagem UML e planejamento) e **Banco de Dados II** (modelo relacional, SQL avançado, segurança e backup). O projeto evolui o trabalho desenvolvido em Banco de Dados I.

## 2 Modelo de negócio

O PINCE apoia o controle de materiais de um almoxarifado: identificar produtos, conhecer saldo e localização, registrar entradas e saídas para setores e acompanhar compras. Os relatórios ajudam a identificar necessidade de reposição e consumo. Não há mensuração documentada de redução de custos ou desperdícios.

### 2.1 Participantes

| Perfil | Responsabilidades implementadas |
|---|---|
| Administrador | Gerenciar usuários, cadastros de apoio e custo inicial; executar também as operações dos demais perfis |
| Operador | Manter produtos, fornecedores, contatos, endereços, vínculos e lotes; registrar movimentações |
| Gestor | Gerenciar pedidos, recebimentos, auditoria de status e relatórios |
| Todos os usuários ativos | Consultar estoque, disponibilidade e histórico; alterar a própria senha e encerrar a sessão |

### 2.2 Fluxo operacional

1. Cadastrar dados de apoio, produtos, fornecedores, vínculos de fornecimento e lotes.
2. Registrar entrada direta ou criar um pedido `ABERTO` com pelo menos um item vinculado ao fornecedor.
3. Confirmar o pedido (`PENDENTE`) e receber seus itens, parcial ou integralmente.
4. Atualizar saldos de produto e lote na mesma transação da movimentação.
5. Registrar saída para um setor, identificando o usuário responsável e utilizando o custo médio do lote.
6. Consultar o histórico e os relatórios de estoque mínimo, saídas, fornecimento e consumo.

### 2.3 Regras principais

- Quantidades movimentadas devem ser positivas, com até três casas decimais. Valores monetários informados não podem ser negativos.
- Saídas exigem saldo suficiente, custo conhecido e lote não vencido.
- Uma chave UUID identifica cada operação: o reenvio com dados iguais retorna a operação já registrada, e dados diferentes são recusados. Isso evita lançamentos duplicados.
- Pedidos só permitem edição de itens quando estão `ABERTO`. Os estados `PARCIAL` e `RECEBIDO` decorrem das quantidades recebidas, e um pedido com recebimento não pode ser cancelado.
- Movimentações e auditorias não podem ser alteradas ou excluídas. Pedidos anteriores à migração permanecem somente para consulta.
- O estoque mínimo sinaliza a necessidade de reposição, mas não cria pedido de compra automaticamente.
- A localização do produto é a referência padrão; cada lote possui sua própria localização física.

### 2.4 Limites do escopo

Não há fluxo de venda, faturamento, devolução, transferência entre lotes ou cancelamento do saldo pendente de um pedido parcialmente recebido.

## 3 Planejamento e atividades desenvolvidas

### 3.1 Metodologia: Kanban

O planejamento das atividades das três disciplinas adota o método **Kanban**, em um único quadro com as colunas abaixo. Um cartão registra título, requisito relacionado (RF/RNF/RT), responsável, critério de aceite, datas reais de início e conclusão, revisor e link para a evidência (commit, arquivo ou teste).

| Coluna | Critério para entrar | Limite de cartões em trabalho |
|---|---|---|
| A fazer | Necessidade descrita e priorizada | Sem limite |
| Pronto | Objetivo, aceite, responsável e dependências definidos | 5 |
| Em andamento | Há uma pessoa trabalhando na atividade | 3 na equipe |
| Em revisão | Resultado disponível para outro integrante conferir | 2 |
| Concluído | Critério de aceite verificado, com evidência vinculada | Sem limite |

Ao atingir o limite de uma coluna, a equipe ajuda a concluir ou revisar antes de iniciar outra atividade. A cada ciclo, o grupo demonstra o que foi entregue, registra dificuldades e escolhe uma melhoria para o ciclo seguinte. O detalhamento da rotina está em [docs/planejamento/planejamento-kanban.md](docs/planejamento/planejamento-kanban.md).

### 3.2 Versionamento e linha do tempo

O código e a documentação são versionados com Git no repositório GitHub [miguel-veronezee/pince](https://github.com/miguel-veronezee/pince). O histórico de commits registra os ciclos de trabalho:

| Período | Entregas registradas no histórico Git |
|---|---|
| 12 a 13/11/2026 | Organização inicial do projeto e primeiras alterações da aplicação |
| 23 a 25/11/2026 | Login seguro e configurações persistentes; temas, densidade e layout responsivo; relatórios consultando views e validação de índices; separação dos acessos SQL, automação de backup e preparação do Docker |
| 27 a 30/11/2026 | Diagramas UML (casos de uso, sequência, atividades, estados, classes); alteração de estrutura e visual; banco de dados compartilhado no Supabase |
| 01 a 02/12/2026 | Modificações no banco, correção de bugs e testes, edição e exclusão de unidades de medida, documentação e JavaDoc |

### 3.3 Atividades por integrante

| Integrante | Atividades registradas |
|---|---|
| Ismael Stefanello Signor | Estrutura inicial do projeto; autenticação e perfis; configurações e preferências; temas e layout; views de relatório e índices; políticas de acesso SQL; scripts de backup e restauração; imagem Docker; documentação |
| Miguel Veroneze Rodrigues | Banco de dados compartilhado no Supabase; ajustes e migrações do banco; correção de bugs e testes; cadastro e manutenção das unidades de medida |
| Matheus Guaresi Furlan | Modelagem UML e produção dos diagramas em `docs/diagramas` |
| André Gabriel Sikorski Boeno | Atividades a serem descritas pelo próprio integrante |

As contribuições individuais devem ser explicadas por cada integrante na apresentação oral.

## 4 Requisitos

O catálogo completo, com identificadores, critérios de aceite e requisitos técnicos, está em [docs/requisitos/requisitos.md](docs/requisitos/requisitos.md).

### 4.1 Requisitos funcionais

| Área | Funcionalidades | Requisitos |
|---|---|---|
| Cadastros | Produtos, categorias, unidades, localizações, fornecedores, contatos, setores e usuários | RF01–RF10, RF12–RF13 |
| Estoque | Disponibilidade, localização, entrada, saída e histórico por lote | RF11, RF14–RF21, RF29–RF30, RF34–RF35 |
| Compras | Pedidos, itens, recebimento parcial, transições de estado e auditoria | RF22–RF24, RF38–RF39 |
| Relatórios | Estoque mínimo, saídas, fornecimento, consumo e exportação CSV | RF25–RF28, RF36–RF37 |
| Acesso | Login, logout, troca de senha e permissões por perfil | RF31–RF33 |

### 4.2 Requisitos não funcionais (principais)

| ID | Requisito |
|---|---|
| RNF04 | Integridade referencial garantida pelo banco |
| RNF07, RNF25 | Consistência por transações; sem gravações parciais, perda de atualização ou saldo negativo em operações concorrentes |
| RNF12 | Banco na Terceira Forma Normal (3FN) |
| RNF18 | Senhas armazenadas somente como hash BCrypt (custo 12) |
| RNF19, RNF20 | Operações negadas sem autorização; consultas parametrizadas e credenciais fora do código versionado |
| RNF21 | Auditoria preservada: alteração e exclusão restritas por triggers |
| RNF22 | Recuperação por backup e restauração testada |
| RNF26 | Valores decimais sem perda de precisão (`BigDecimal` em Java e `NUMERIC` no PostgreSQL) |

Metas de desempenho (RNF05) dependem de volume e tempo de resposta definidos pelo cliente e não foram medidas.

## 5 Desenvolvimento da aplicação

### 5.1 Tecnologias

| Tecnologia | Uso no projeto |
|---|---|
| Java 21 | Regras de negócio e aplicação |
| Spring Boot e Spring Security | Inicialização, rotas, transações e controle de acesso |
| Thymeleaf, HTML, CSS e JavaScript | Interface web |
| JDBC e PostgreSQL | Consultas e persistência |
| Flyway | Aplicação ordenada das migrações do banco (V1 a V6) |
| JUnit e MockMvc | Testes de regras, serviços e rotas |
| PlantUML e Mermaid | Diagramas UML e modelo relacional |
| Maven | Compilação, testes e empacotamento |
| Docker | Imagem para execução da aplicação |

### 5.2 Arquitetura

A aplicação separa interface, regras de negócio e persistência, em pacotes organizados por responsabilidade:

| Pacote (`br.edu.unoesc.pince`) | Responsabilidade |
|---|---|
| `web` | Controllers (rotas), formatação, tratamento de erros e modelo comum dos templates |
| `cadastro`, `estoque`, `compra`, `consulta`, `relatorio`, `configuracao` | Serviços e repositórios de cada área |
| `dominio` | Regras independentes da interface (`SaldoEstoque`, `PedidoCompra`, `Validacao`, `RegraNegocioException`) |
| `seguranca` | Autenticação, perfis, configuração do Spring Security e provisionamento do administrador |

Os controllers recebem as requisições; os serviços verificam permissões e coordenam as operações. A persistência utiliza JDBC (`JdbcTemplate`) sem entidades JPA. Os cadastros e as consultas possuem repositórios próprios, enquanto os serviços de estoque e compras executam SQL diretamente.

![Arquitetura em componentes](docs/diagramas/png/componentes.png)

*Figura 1 — Arquitetura da aplicação. Fonte: elaborado pelos autores (2026).*

### 5.3 Programação orientada a objetos

**Encapsulamento.** A classe `SaldoEstoque` mantém a quantidade privada e não possui *setter*: o estado só muda por `adicionar` e `retirar`, que validam os valores e preservam o saldo quando falham. `PedidoCompra` controla suas transições (`confirmar`, `cancelar`, `atualizarRecebimento`) e impede mudanças inválidas.

```java
/** Encapsula o saldo: não existe setter que permita contornar entrada e saída. */
public final class SaldoEstoque {
  private BigDecimal quantidade;

  public void retirar(BigDecimal saida) {
    Validacao.quantidade(saida, false);
    if (saida.compareTo(quantidade) > 0)
      throw new RegraNegocioException("Saldo insuficiente para a retirada.");
    quantidade = quantidade.subtract(saida);
  }
  // ...
}
```

**Herança e polimorfismo.** A classe abstrata `Relatorio` define o contrato `preparar(filtro)`. As quatro especializações (`RelatorioEstoqueMinimo`, `RelatorioSaidasPeriodo`, `RelatorioProdutosFornecedores` e `RelatorioConsumoCategoria`) montam consultas distintas. O `RelatorioService` recebe a lista de todos os `Relatorio` registrados e usa apenas o contrato comum para exibir e exportar os resultados, sem conhecer cada tipo.

```java
public abstract class Relatorio {
  private final String codigo;
  private final String titulo;
  private final List<String> colunas;

  protected Relatorio(String codigo, String titulo, List<String> colunas) { /* ... */ }

  public abstract ConsultaRelatorio preparar(FiltroRelatorio filtro);
}

@Component
public final class RelatorioEstoqueMinimo extends Relatorio {
  @Override
  public ConsultaRelatorio preparar(FiltroRelatorio filtro) { /* SELECT específico */ }
}
```

Os demais recursos de orientação a objetos usados são enumerações com comportamento (`TipoCadastro`, `PedidoCompra.Status`), *records* imutáveis (`Pagina`, `FiltroRelatorio`, `ConsultaRelatorio`) e injeção de dependências pelo Spring.

### 5.4 Documentação do código (JavaDoc) e convenções

Todos os arquivos Java do pacote principal possuem comentários JavaDoc em classes, construtores e métodos públicos, com `@param`, `@return` e `@throws` quando aplicável. O gerador, executado com `-Xdoclint:all` para a API pública e protegida, não aponta classe, método ou campo sem comentário; restam apenas avisos de estilo, como os construtores padrão implícitos de algumas classes. Para gerar o HTML:

```bash
./mvnw javadoc:javadoc
# resultado em target/reports/apidocs/index.html
```

O código segue as convenções Java: pacotes em minúsculas por responsabilidade, classes em `UpperCamelCase`, métodos e atributos em `lowerCamelCase`, constantes em `MAIUSCULAS_COM_SUBLINHADO` e nomes de domínio em português, de forma consistente.

### 5.5 Persistência

Os dados são persistidos em PostgreSQL. A estrutura é criada e evoluída pelo Flyway a partir das migrações `V1` a `V6` (seção 7.4). As operações que alteram saldos executam em transação: o serviço Java valida a requisição e chama as procedures `registrar_entrada` e `registrar_saida`, que revalidam os dados sob bloqueio de linhas.

### 5.6 Recursos adicionais

- **Exportação CSV** dos relatórios (UTF-8, ponto e vírgula, até 10.000 linhas, com proteção contra fórmulas de planilha).
- **Preferências de aparência** por usuário (tema claro/escuro e densidade da tabela) e nome da organização configurável.
- **Recebimento parcial** de pedidos, preservando a quantidade pendente.
- **Auditoria** de mudanças de status dos pedidos e do custo inicial dos lotes.
- **Idempotência** das movimentações por chave de operação, que impede lançamento duplicado.
- **Perfil de demonstração** para apresentar o sistema localmente sem login, e imagem **Docker**.

## 6 Telas do sistema

O catálogo completo, com rotas, perfis de acesso e arquivos HTML, está em [docs/sistema/telas.md](docs/sistema/telas.md). As capturas abaixo foram feitas com dados fictícios em base isolada, e mostram a área visível de cada tela.

![Acesso ao sistema](docs/sistema/imagens/login.png)

*Figura 2 — Tela de login. Todos os perfis usam a mesma tela; as permissões dependem da conta. Fonte: captura da aplicação (01/12/2026).*

![Página inicial](docs/sistema/imagens/inicio.png)

*Figura 3 — Página inicial, com busca de produtos por nome ou código de barras e atalhos. Fonte: captura da aplicação (01/12/2026).*

![Cadastro de produtos](docs/sistema/imagens/produtos.png)

*Figura 4 — Cadastro de produtos. Fonte: captura da aplicação (01/12/2026).*

![Entrada e saída de materiais](docs/sistema/imagens/estoque.png)

*Figura 5 — Registro de entrada e saída. A saída usa o custo médio do lote e o sistema revalida saldo e validade antes de gravar. Fonte: captura da aplicação (01/12/2026).*

![Histórico de movimentações](docs/sistema/imagens/historico.png)

*Figura 6 — Histórico de movimentações com filtros e paginação. Fonte: captura da aplicação (01/12/2026).*

![Pedidos de compra](docs/sistema/imagens/pedidos.png)

*Figura 7 — Pedidos de compra, com itens, confirmação, recebimento e auditoria de status. Fonte: captura da aplicação (01/12/2026).*

![Relatórios](docs/sistema/imagens/relatorios.png)

*Figura 8 — Relatórios com filtros, paginação e exportação CSV. Fonte: captura da aplicação (01/12/2026).*

## 7 Banco de dados

### 7.1 Diagrama do modelo relacional

O modelo possui 24 tabelas. O diagrama abaixo mostra as entidades e seus relacionamentos (a descrição de cada coluna está no dicionário de dados, seção 7.3). A versão com todos os atributos está em [docs/banco-de-dados/diagrama.md](docs/banco-de-dados/diagrama.md).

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

    CONFIGURACAO_SISTEMA {
        SMALLINT id PK
        VARCHAR nome_organizacao
    }

    SALDO_INICIAL_MIGRACAO {
        INT id_lote PK
        NUMERIC quantidade
        NUMERIC custo_medio
        TIMESTAMPTZ instante
    }
```

*Figura 9 — Modelo relacional do PINCE. Fonte: elaborado pelos autores (2026).*

Principais relacionamentos: um fornecedor possui vários telefones, e-mails e endereços; categoria, unidade de medida e localização classificam os produtos; produto e fornecedor se relacionam por uma entidade associativa (`produto_fornecedor`, N:N); um pedido contém itens; cada produto possui lotes; cada lote tem movimentações registradas por um usuário para um setor; uma movimentação pode corresponder ao recebimento de um item de pedido.

### 7.2 Normalização

- **1FN:** cada coluna armazena um valor por registro. Telefones, e-mails e endereços de um fornecedor ficam em tabelas próprias, sem colunas repetidas como `telefone1` e `telefone2`.
- **2FN:** em `produto_fornecedor`, o preço de aquisição e a referência comercial dependem da combinação produto + fornecedor, não de apenas um deles. Os demais cadastros usam identificadores simples.
- **3FN:** o produto referencia categoria, unidade e localização em vez de repetir seus dados descritivos; o endereço referencia CEP, bairro, cidade e estado. Alterar o nome de uma categoria ou cidade exige atualizar um único registro.
- **Redundâncias deliberadas:** `produto.estoque_atual`, `lote.quantidade`, `lote.custo_medio` e `itempedido.quantidade_recebida` são valores armazenados para apoiar as operações. As procedures os atualizam junto da movimentação, na mesma transação, e verificam a consistência entre o saldo do produto e a soma dos lotes antes de alterá-los.
- `saldo_inicial_migracao` guarda uma fotografia do saldo anterior à migração, sem chave estrangeira, e não representa o saldo atual.

### 7.3 Dicionário de dados

O dicionário abaixo foi extraído do catálogo do PostgreSQL com as migrações aplicadas. Está também em [docs/banco-de-dados/dicionario-atual.md](docs/banco-de-dados/dicionario-atual.md), que inclui os índices de cada tabela.

<details>
<summary><strong>Dicionário de dados completo (24 tabelas)</strong></summary>

#### `auditoria_custo_inicial`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | bigint | Não | GENERATED ALWAYS AS IDENTITY | Identificador único gerado para o registro de auditoria. |
| id_lote | integer | Não | — | Lote associado ao registro. |
| id_usuario | integer | Não | — | Usuário responsável pelo registro. |
| custo | numeric(14,6) | Não | — | Custo unitário inicial definido pelo administrador. |
| instante | timestamp with time zone | Não | CURRENT_TIMESTAMP | Instante de registro com fuso horário. |

**Restrições:** `CHECK ((custo >= (0)::numeric))`; `FOREIGN KEY (id_lote) REFERENCES lote(id)`; `UNIQUE (id_lote)`; `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`; `PRIMARY KEY (id)`

#### `auditoria_pedido`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | bigint | Não | GENERATED ALWAYS AS IDENTITY | Identificador único gerado para o registro de auditoria. |
| id_pedido | integer | Não | — | Pedido ao qual o registro pertence. |
| id_usuario | integer | Não | — | Usuário responsável pelo registro. |
| instante | timestamp with time zone | Não | CURRENT_TIMESTAMP | Instante de registro com fuso horário. |
| estado_anterior | character varying(20) | Sim | — | Estado antes da mudança; nulo na criação. |
| estado_novo | character varying(20) | Não | — | Estado depois da criação ou transição. |

**Restrições:** `FOREIGN KEY (id_pedido) REFERENCES pedido(id)`; `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`; `PRIMARY KEY (id)`

#### `bairro`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('bairro_id_seq'::regclass) | Id do bairro. |
| nome | character varying(100) | Não | — | Nome do bairro. |
| id_cidade | integer | Não | — | Referência ao cadastro de cidade. |

**Restrições:** `UNIQUE (id_cidade, nome)`; `FOREIGN KEY (id_cidade) REFERENCES cidade(id)`; `PRIMARY KEY (id)`

#### `categoria`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('categoria_id_seq'::regclass) | Id da categoria. |
| nome | character varying(60) | Não | — | Nome da categoria. |
| descricao | character varying(255) | Sim | — | Descrição da categoria. |

**Restrições:** `UNIQUE (nome)`; `PRIMARY KEY (id)`

#### `cep`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| codigo_cep | character(8) | Não | — | Código do CEP. |
| logradouro | character varying(120) | Não | — | Logradouro do cep. |
| id_bairro | integer | Não | — | Referência ao cadastro de bairro. |

**Restrições:** `FOREIGN KEY (id_bairro) REFERENCES bairro(id)`; `PRIMARY KEY (codigo_cep)`

#### `cidade`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('cidade_id_seq'::regclass) | Id da cidade. |
| nome | character varying(100) | Não | — | Nome de la cidade. |
| id_estado | integer | Não | — | Referência ao cadastro de estado. |

**Restrições:** `UNIQUE (id_estado, nome)`; `FOREIGN KEY (id_estado) REFERENCES estado(id)`; `PRIMARY KEY (id)`

#### `configuracao_sistema`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | smallint | Não | — | Chave fixa 1 para impedir múltiplas configurações globais. |
| nome_organizacao | character varying(80) | Não | — | Nome exibido no cabeçalho das páginas autenticadas. |

**Restrições:** `CHECK ((id = 1))`; `CHECK (((length(btrim((nome_organizacao)::text)) >= 1) AND (length(btrim((nome_organizacao)::text)) <= 80)))`; `PRIMARY KEY (id)`

#### `email_fornecedor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_fornecedor | integer | Não | — | Referência ao cadastro de fornecedor. |
| id | integer | Não | nextval('email_fornecedor_id_seq'::regclass) | Id do email do fornecedor. |
| email | character varying(100) | Não | — | Email do fornecedor. |

**Restrições:** `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`; `PRIMARY KEY (id)`

#### `endereco_fornecedor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('endereco_fornecedor_id_seq'::regclass) | Id do endereço do fornecedor. |
| numero | character varying(20) | Sim | — | Número do endereço do fornecedor. |
| complemento | character varying(50) | Sim | — | Complemento do endereço. |
| codigo_cep | character(8) | Não | — | CEP do endereço, referenciando o cadastro de CEP. |
| id_fornecedor | integer | Não | — | Referência ao cadastro de fornecedor. |

**Restrições:** `FOREIGN KEY (codigo_cep) REFERENCES cep(codigo_cep)`; `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`; `PRIMARY KEY (id)`

#### `estado`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('estado_id_seq'::regclass) | Id do estado |
| nome | character varying(50) | Não | — | Nome do estado. |
| sigla | character(2) | Não | — | Sigla do estado. |

**Restrições:** `PRIMARY KEY (id)`; `UNIQUE (sigla)`

#### `fornecedor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('fornecedor_id_seq'::regclass) | Id do fornecedor. |
| cnpj | character varying(14) | Não | — | CNPJ do fornecedor. |
| nome | character varying(100) | Não | — | Nome do fornecedor. |
| descricao | character varying(500) | Não | — | Descrição do fornecedor. |

**Restrições:** `UNIQUE (cnpj)`; `PRIMARY KEY (id)`

#### `itempedido`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('itempedido_id_seq'::regclass) | Identificador unico do item; repeticao de produto no pedido depende da regra da aplicacao. |
| quantidade | numeric(14,3) | Não | — | Quantidade de item pedido. |
| preco_unitario | numeric(10,2) | Não | — | Preço por unidade de item pedido. |
| id_pedido | integer | Não | — | Pedido ao qual o registro pertence. |
| id_produto | integer | Não | — | Referência ao cadastro de produto. |
| quantidade_recebida | numeric(14,3) | Não | 0 | Total recebido para o item, limitado à quantidade pedida. |

**Restrições:** `CHECK (((quantidade_recebida >= (0)::numeric) AND (quantidade_recebida <= quantidade)))`; `FOREIGN KEY (id_pedido) REFERENCES pedido(id)`; `FOREIGN KEY (id_produto) REFERENCES produto(id)`; `PRIMARY KEY (id)`; `CHECK ((preco_unitario >= (0)::numeric))`; `CHECK ((quantidade > (0)::numeric))`

#### `localizacao`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('localizacao_id_seq'::regclass) | Id da localização. |
| galpao | character varying(50) | Não | — | Galpão da localização. |
| corredor | character varying(30) | Não | — | Corredor da localização. |
| prateleira | character varying(30) | Não | — | Prateleira da localização. |
| posicao | character varying(30) | Não | — | Posição na prateleira. |

**Restrições:** `PRIMARY KEY (id)`; `UNIQUE (galpao, corredor, prateleira, posicao)`

#### `lote`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('lote_id_seq'::regclass) | Id do lote. |
| numero_lote | character varying(50) | Não | — | Número do lote. |
| data_de_vencimento | date | Sim | — | Data de Vencimento. |
| quantidade | numeric(14,3) | Não | — | Quantidade de lote. |
| data_fabricacao | date | Sim | — | Data de fabricação. |
| id_localizacao | integer | Não | — | Referência ao cadastro de localizacao. |
| id_produto | integer | Não | — | Referência ao cadastro de produto. |
| custo_medio | numeric(14,6) | Sim | — | Custo médio ponderado do lote; nulo quando o legado ainda precisa de definição. |

**Restrições:** `CHECK ((custo_medio >= (0)::numeric))`; `CHECK ((data_de_vencimento >= data_fabricacao))`; `FOREIGN KEY (id_localizacao) REFERENCES localizacao(id)`; `FOREIGN KEY (id_produto) REFERENCES produto(id)`; `PRIMARY KEY (id)`; `CHECK ((quantidade >= (0)::numeric))`

#### `movimentacao`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('movimentacao_id_seq'::regclass) | Id movimentação. |
| data_movimentacao | timestamp without time zone | Não | — | Data da movimentação. |
| quantidade | numeric(14,3) | Não | — | Quantidade da movimentação. |
| tipo | character(1) | Não | — | Tipo da movimentação, E para entrada ou S para saída. |
| id_lote | integer | Não | — | Lote associado ao registro. |
| id_usuario | integer | Não | — | Usuário responsável pelo registro. |
| id_setor | integer | Não | — | Referência ao cadastro de setor. |
| valor_unitario_movimentado | numeric(10,2) | Não | — | Valor unitário movimentado. |
| chave_operacao | uuid | Sim | — | UUID de idempotência. Registros históricos podem não ter chave; novas operações exigem chave. |
| id_item_pedido | integer | Sim | — | Item de compra recebido; nulo em movimentações avulsas. |

**Restrições:** `UNIQUE (chave_operacao)`; `FOREIGN KEY (id_lote) REFERENCES lote(id)`; `FOREIGN KEY (id_setor) REFERENCES setor(id)`; `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`; `FOREIGN KEY (id_item_pedido) REFERENCES itempedido(id)`; `PRIMARY KEY (id)`; `CHECK ((quantidade > (0)::numeric))`; `CHECK ((tipo = ANY (ARRAY['S'::bpchar, 'E'::bpchar])))`; `CHECK ((valor_unitario_movimentado >= (0)::numeric))`

#### `pedido`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('pedido_id_seq'::regclass) | Id do pedido. |
| data_pedido | timestamp without time zone | Não | — | Data e horário do pedido. |
| status | character varying(20) | Não | — | Status do pedido. ABERTO PENDENTE PARCIAL RECEBIDO CANCELADO |
| id_fornecedor | integer | Não | — | Referência ao cadastro de fornecedor. |
| legado | boolean | Não | false | Indica pedido anterior à migração, bloqueado para alteração automática. |

**Restrições:** `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`; `PRIMARY KEY (id)`; `CHECK (((status)::text = ANY (ARRAY[('ABERTO'::character varying)::text, ('PENDENTE'::character varying)::text, ('PARCIAL'::character varying)::text, ('RECEBIDO'::character varying)::text, ('CANCELADO'::character varying)::text])))`

#### `preferencia_usuario`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_usuario | integer | Não | — | PK e FK da conta proprietária das preferências. |
| tema | character varying(10) | Não | 'claro'::character varying | Tema visual: claro ou escuro. |
| densidade | character varying(12) | Não | 'confortavel'::character varying | Espaçamento das células das tabelas. |

**Restrições:** `CHECK (((densidade)::text = ANY ((ARRAY['confortavel'::character varying, 'compacta'::character varying])::text[])))`; `FOREIGN KEY (id_usuario) REFERENCES usuario(id)`; `PRIMARY KEY (id_usuario)`; `CHECK (((tema)::text = ANY ((ARRAY['claro'::character varying, 'escuro'::character varying])::text[])))`

#### `produto`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('produto_id_seq'::regclass) | Id produto. |
| nome | character varying(100) | Não | — | Nome do produto. |
| descricao | character varying(255) | Não | — | Descrição produto. |
| codigo_barras | character varying(50) | Não | — | Código de barras do produto. |
| estoque_atual | numeric(14,3) | Não | — | Estoque atual do produto. |
| estoque_minimo | numeric(14,3) | Não | — | Estoque minpimo do produto. |
| id_categoria | integer | Não | — | Referência ao cadastro de categoria. |
| id_unidade_medida | integer | Não | — | Referência ao cadastro de unidade medida. |
| id_localizacao | integer | Não | — | Referência ao cadastro de localizacao. |

**Restrições:** `UNIQUE (codigo_barras)`; `FOREIGN KEY (id_categoria) REFERENCES categoria(id)`; `FOREIGN KEY (id_localizacao) REFERENCES localizacao(id)`; `FOREIGN KEY (id_unidade_medida) REFERENCES unidade_medida(id)`; `PRIMARY KEY (id)`; `CHECK (((estoque_atual >= (0)::numeric) AND (estoque_minimo >= (0)::numeric)))`

#### `produto_fornecedor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_produto | integer | Não | — | Referência ao cadastro de produto. |
| id_fornecedor | integer | Não | — | Referência ao cadastro de fornecedor. |
| preco_unitario_aquisicao | numeric(10,2) | Não | — | Proço por unidade de aquisição. |
| codigo_referencia_fornecedor | character varying(50) | Não | — | Para unificar tipos que não são universais. |

**Restrições:** `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`; `FOREIGN KEY (id_produto) REFERENCES produto(id)`; `PRIMARY KEY (id_produto, id_fornecedor)`; `CHECK ((preco_unitario_aquisicao >= (0)::numeric))`

#### `saldo_inicial_migracao`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id_lote | integer | Não | — | Identificador do lote fotografado; chave primária sem FK por preservar o retrato da migração. |
| quantidade | numeric(14,3) | Sim | — | Saldo fotografado no momento da migração. |
| custo_medio | numeric(14,6) | Sim | — | Custo médio conhecido na migração; pode ser nulo. |
| instante | timestamp with time zone | Sim | — | Instante da fotografia inicial da migração V2. |

**Restrições:** `PRIMARY KEY (id_lote)`

#### `setor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('setor_id_seq'::regclass) | Id do setor. |
| nome | character varying(100) | Não | — | Nome do setor. |
| centro_custo | character varying(10) | Não | — | centro custo. |

**Restrições:** `UNIQUE (centro_custo)`; `UNIQUE (nome)`; `PRIMARY KEY (id)`

#### `telefone_fornecedor`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('telefone_fornecedor_id_seq'::regclass) | Id do telefone. |
| tipo | character varying(20) | Não | — | Tipo do telefone, se é fixo, celular ou outro. |
| numero | character varying(20) | Não | — | Número do fornecedor. |
| id_fornecedor | integer | Não | — | Referência ao cadastro de fornecedor. |

**Restrições:** `FOREIGN KEY (id_fornecedor) REFERENCES fornecedor(id)`; `PRIMARY KEY (id)`

#### `unidade_medida`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('unidade_medida_id_seq'::regclass) | Id unidade medida. |
| sigla | character varying(10) | Não | — | Sigla da unidade de medida. |
| nome | character varying(50) | Não | — | Nome da unidade de medida. |

**Restrições:** `PRIMARY KEY (id)`; `UNIQUE (sigla)`

#### `usuario`

| Coluna | Tipo | Aceita NULL | Padrão | Descrição |
|---|---|---|---|---|
| id | integer | Não | nextval('usuario_id_seq'::regclass) | Id do Usuário. |
| nome | character varying(60) | Não | — | Nome do usuário. |
| senha | character varying(255) | Não | — | Hash codificado de senha; nunca armazenar senha em texto simples. Ampliar o campo nao converte valores antigos. |
| login | character varying(60) | Não | — | Identificador unico de autenticacao, em minusculas e sem espacos nas extremidades. |
| ativo | boolean | Não | false | Conta liberada para autenticacao somente apos provisionamento de credenciais validas. |
| nivel_acesso | character varying(20) | Não | — | Nível de acesso do usuário. |

**Restrições:** `CHECK ((((login)::text = lower(btrim((login)::text))) AND (length((login)::text) > 0)))`; `UNIQUE (login)`; `PRIMARY KEY (id)`

</details>

**Views**

| View | Migração | Finalidade |
|---|---|---|
| `vw_estoque_minimo` | V2 | Produtos abaixo do mínimo, usada pela aplicação |
| `vw_saidas` | V2 | Movimentações de saída, usada pela aplicação |
| `vw_produtos_fornecedores` | V2 | Vínculo produto × fornecedor, usada pela aplicação |
| `vw_consumo_categoria` | V2 | Consumo agregado por categoria e unidade |
| `vw_relatorio_estoque_minimo` | V6 | Relatório 1 completo, com junções |
| `vw_relatorio_saidas` | V6 | Relatório 2 completo, com junções |
| `vw_relatorio_produtos_fornecedores` | V6 | Relatório 3 completo, com junções |
| `vw_relatorio_consumo_categoria` | V6 | Relatório 4 completo (agrega `vw_relatorio_saidas`) |
| `vw_relatorio_pedidos` | V6 | Relatório 5: acompanhamento de compras |

### 7.4 Scripts de criação da base de dados

Em uma instalação nova, crie uma base vazia e deixe o Flyway aplicar as migrações ao iniciar a aplicação. Os scripts `sql/01` a `sql/05` documentam a versão acadêmica inicial e **não devem ser executados sobre a base da aplicação**.

| Script | Conteúdo |
|---|---|
| [sql/01_create_database.sql](sql/01_create_database.sql) | Criação do banco |
| [V1__estrutura_base.sql](src/main/resources/db/migration/V1__estrutura_base.sql) | Tabelas, chaves primárias e estrangeiras, constraints e comentários |
| [V2__operacoes_estoque_e_auditoria.sql](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql) | Ajuste de tipos, procedures, triggers, auditoria e views de apoio |
| [V3__auditoria_custo_inicial.sql](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql) | Proteção do histórico de custo inicial |
| [V4__configuracoes.sql](src/main/resources/db/migration/V4__configuracoes.sql) | Preferências por usuário e configuração da organização |
| [V5__indices_consultas.sql](src/main/resources/db/migration/V5__indices_consultas.sql) | Índices para as consultas |
| [V6__views_relatorios.sql](src/main/resources/db/migration/V6__views_relatorios.sql) | Cinco views de relatório com junções |
| [sql/08_acessos.sql](sql/08_acessos.sql) | Usuários, grupos e privilégios |

**Criação do banco**

```sql
-- Cria uma base acadêmica nova; recusa se já existir, sem apagar dados.
CREATE DATABASE pince;
```

**Tabelas principais (V1)** — `produto`, `lote` e `movimentacao`. A migração V2 altera as quantidades para `numeric(14,3)` e acrescenta `custo_medio`, `chave_operacao` e `id_item_pedido`.

```sql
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
```

<details>
<summary><strong>Script completo V1 — estrutura base (tabelas, chaves e constraints)</strong></summary>

```sql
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
```

</details>

<details>
<summary><strong>Script completo V2 — evolução, auditoria, procedures, triggers e views de apoio</strong></summary>

```sql
-- Evolucao preservando registros e saldos existentes. Flyway executa em transacao.
ALTER TABLE produto ALTER COLUMN estoque_atual TYPE numeric(14,3), ALTER COLUMN estoque_minimo TYPE numeric(14,3);
ALTER TABLE lote ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE movimentacao ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE itempedido ALTER COLUMN quantidade TYPE numeric(14,3);
ALTER TABLE fornecedor RENAME COLUMN descrição TO descricao;
ALTER TABLE lote ALTER COLUMN data_fabricacao DROP NOT NULL, ALTER COLUMN data_de_vencimento DROP NOT NULL;
ALTER TABLE lote ADD COLUMN custo_medio numeric(14,6);
-- Custo inicial e estimado apenas quando existem entradas historicas documentadas.
UPDATE lote l SET custo_medio=(SELECT round(sum(m.quantidade*m.valor_unitario_movimentado)/sum(m.quantidade),6)
 FROM movimentacao m WHERE m.id_lote=l.id AND m.tipo='E');
UPDATE lote SET custo_medio=0 WHERE quantidade=0 AND custo_medio IS NULL;
ALTER TABLE lote ADD CONSTRAINT lote_custo_check CHECK(custo_medio>=0);
ALTER TABLE itempedido ADD COLUMN quantidade_recebida numeric(14,3) NOT NULL DEFAULT 0;
ALTER TABLE itempedido ADD CONSTRAINT item_recebido_check CHECK(quantidade_recebida>=0 AND quantidade_recebida<=quantidade);
-- Pedidos historicos mantem status; recebimento automatico exige reconciliacao explicita.
ALTER TABLE pedido ADD COLUMN legado boolean NOT NULL DEFAULT true;
ALTER TABLE pedido ALTER COLUMN legado SET DEFAULT false;
ALTER TABLE movimentacao ADD COLUMN chave_operacao uuid UNIQUE;
ALTER TABLE movimentacao ADD COLUMN id_item_pedido integer REFERENCES itempedido(id);
CREATE TABLE auditoria_pedido (
 id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
 id_pedido integer NOT NULL REFERENCES pedido(id), id_usuario integer NOT NULL REFERENCES usuario(id),
 instante timestamptz NOT NULL DEFAULT current_timestamp, estado_anterior varchar(20), estado_novo varchar(20) NOT NULL
);
CREATE INDEX auditoria_pedido_busca ON auditoria_pedido(id_pedido,instante);
CREATE TABLE saldo_inicial_migracao AS SELECT l.id AS id_lote,l.quantidade,l.custo_medio,current_timestamp AS instante FROM lote l;
ALTER TABLE saldo_inicial_migracao ADD PRIMARY KEY(id_lote);
ALTER TABLE cidade DROP CONSTRAINT IF EXISTS cidade_nome_key;
ALTER TABLE cidade ADD CONSTRAINT cidade_estado_nome_key UNIQUE(id_estado,nome);
ALTER TABLE bairro DROP CONSTRAINT IF EXISTS bairro_nome_key;
ALTER TABLE bairro ADD CONSTRAINT bairro_cidade_nome_key UNIQUE(id_cidade,nome);
ALTER TABLE estado ADD CONSTRAINT estado_sigla_key UNIQUE(sigla);
ALTER TABLE fornecedor ADD CONSTRAINT fornecedor_cnpj_key UNIQUE(cnpj);
ALTER TABLE localizacao ADD CONSTRAINT localizacao_posicao_key UNIQUE(galpao,corredor,prateleira,posicao);

CREATE FUNCTION proteger_historico() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN RAISE EXCEPTION 'Historico nao pode ser alterado ou excluido'; END $$;
CREATE TRIGGER movimento_imutavel BEFORE UPDATE OR DELETE ON movimentacao FOR EACH ROW EXECUTE FUNCTION proteger_historico();
CREATE TRIGGER auditoria_imutavel BEFORE UPDATE OR DELETE ON auditoria_pedido FOR EACH ROW EXECUTE FUNCTION proteger_historico();

CREATE FUNCTION auditar_pedido() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE autor integer;
BEGIN
 IF TG_OP='UPDATE' AND OLD.status=NEW.status THEN RETURN NEW; END IF;
 autor:=nullif(current_setting('pince.usuario_id',true),'')::integer;
 IF autor IS NULL OR NOT EXISTS(SELECT 1 FROM usuario WHERE id=autor AND ativo) THEN
  RAISE EXCEPTION 'Responsavel ativo obrigatorio para alterar pedido';
 END IF;
 IF TG_OP='UPDATE' AND NOT ((OLD.status='ABERTO' AND NEW.status IN ('PENDENTE','CANCELADO'))
  OR (OLD.status='PENDENTE' AND NEW.status IN ('PARCIAL','RECEBIDO','CANCELADO'))
  OR (OLD.status='PARCIAL' AND NEW.status='RECEBIDO')) THEN RAISE EXCEPTION 'Transicao de pedido invalida'; END IF;
 INSERT INTO auditoria_pedido(id_pedido,id_usuario,estado_anterior,estado_novo)
 VALUES(NEW.id,autor,CASE WHEN TG_OP='UPDATE' THEN OLD.status ELSE NULL END,NEW.status);
 RETURN NEW;
END $$;
CREATE TRIGGER pedido_auditoria AFTER INSERT OR UPDATE OF status ON pedido FOR EACH ROW EXECUTE FUNCTION auditar_pedido();

CREATE PROCEDURE registrar_entrada(p_lote integer,p_usuario integer,p_setor integer,p_quantidade numeric,p_valor numeric,p_chave uuid,p_item integer DEFAULT NULL)
LANGUAGE plpgsql AS $$
DECLARE produto_id integer; saldo numeric; custo numeric; anterior movimentacao%ROWTYPE; item itempedido%ROWTYPE; compra pedido%ROWTYPE;
BEGIN
 IF p_chave IS NULL OR p_quantidade IS NULL OR p_quantidade<=0 OR p_quantidade<>round(p_quantidade,3)
 OR p_valor IS NULL OR p_valor<0 OR p_valor<>round(p_valor,2) THEN RAISE EXCEPTION 'Quantidade, valor ou chave invalidos'; END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 SELECT * INTO anterior FROM movimentacao WHERE chave_operacao=p_chave;
 IF FOUND THEN
  IF anterior.tipo<>'E' OR anterior.id_lote IS DISTINCT FROM p_lote OR anterior.id_usuario IS DISTINCT FROM p_usuario
   OR anterior.id_setor IS DISTINCT FROM p_setor OR anterior.quantidade IS DISTINCT FROM p_quantidade
   OR anterior.valor_unitario_movimentado IS DISTINCT FROM p_valor OR anterior.id_item_pedido IS DISTINCT FROM p_item
  THEN RAISE EXCEPTION 'Chave reutilizada com dados diferentes'; END IF;
  RETURN;
 END IF;
 IF NOT EXISTS(SELECT 1 FROM usuario WHERE id=p_usuario AND ativo) THEN RAISE EXCEPTION 'Usuario inativo'; END IF;
 IF NOT EXISTS(SELECT 1 FROM setor WHERE id=p_setor) THEN RAISE EXCEPTION 'Setor inexistente'; END IF;
 IF p_item IS NOT NULL THEN
  SELECT * INTO item FROM itempedido WHERE id=p_item;
  IF NOT FOUND THEN RAISE EXCEPTION 'Item inexistente'; END IF;
  SELECT * INTO compra FROM pedido WHERE id=item.id_pedido FOR UPDATE;
  SELECT * INTO item FROM itempedido WHERE id=p_item FOR UPDATE;
  IF compra.legado OR compra.status NOT IN ('PENDENTE','PARCIAL') OR item.quantidade_recebida+p_quantidade>item.quantidade
   OR p_valor<>item.preco_unitario THEN RAISE EXCEPTION 'Recebimento incompativel com pedido'; END IF;
 END IF;
 SELECT id_produto INTO produto_id FROM lote WHERE id=p_lote;
 IF produto_id IS NULL THEN RAISE EXCEPTION 'Lote inexistente'; END IF;
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio INTO saldo,custo FROM lote WHERE id=p_lote FOR UPDATE;
 IF p_item IS NOT NULL AND item.id_produto<>produto_id THEN RAISE EXCEPTION 'Produto do lote difere do item'; END IF;
 IF saldo>0 AND custo IS NULL THEN RAISE EXCEPTION 'Informe o custo inicial do lote antes de movimentar'; END IF;
 IF (SELECT estoque_atual FROM produto WHERE id=produto_id)<>(SELECT coalesce(sum(quantidade),0) FROM lote WHERE id_produto=produto_id)
 THEN RAISE EXCEPTION 'Saldo de produto e lotes divergente'; END IF;
 UPDATE lote SET quantidade=saldo+p_quantidade,custo_medio=round((saldo*coalesce(custo,0)+p_quantidade*p_valor)/(saldo+p_quantidade),6) WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual+p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(data_movimentacao,quantidade,tipo,id_lote,id_usuario,id_setor,valor_unitario_movimentado,chave_operacao,id_item_pedido)
 VALUES(localtimestamp,p_quantidade,'E',p_lote,p_usuario,p_setor,p_valor,p_chave,p_item);
 IF p_item IS NOT NULL THEN UPDATE itempedido SET quantidade_recebida=quantidade_recebida+p_quantidade WHERE id=p_item; END IF;
END $$;

CREATE PROCEDURE registrar_saida(p_lote integer,p_usuario integer,p_setor integer,p_quantidade numeric,p_chave uuid)
LANGUAGE plpgsql AS $$
DECLARE produto_id integer; saldo numeric; custo numeric; validade date; anterior movimentacao%ROWTYPE;
BEGIN
 IF p_chave IS NULL OR p_quantidade IS NULL OR p_quantidade<=0 OR p_quantidade<>round(p_quantidade,3) THEN RAISE EXCEPTION 'Quantidade ou chave invalidas'; END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 SELECT * INTO anterior FROM movimentacao WHERE chave_operacao=p_chave;
 IF FOUND THEN
  IF anterior.tipo<>'S' OR anterior.id_lote IS DISTINCT FROM p_lote OR anterior.id_usuario IS DISTINCT FROM p_usuario
   OR anterior.id_setor IS DISTINCT FROM p_setor OR anterior.quantidade IS DISTINCT FROM p_quantidade
  THEN RAISE EXCEPTION 'Chave reutilizada com dados diferentes'; END IF;
  RETURN;
 END IF;
 IF NOT EXISTS(SELECT 1 FROM usuario WHERE id=p_usuario AND ativo) THEN RAISE EXCEPTION 'Usuario inativo'; END IF;
 IF NOT EXISTS(SELECT 1 FROM setor WHERE id=p_setor) THEN RAISE EXCEPTION 'Setor inexistente'; END IF;
 SELECT id_produto INTO produto_id FROM lote WHERE id=p_lote;
 IF produto_id IS NULL THEN RAISE EXCEPTION 'Lote inexistente'; END IF;
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio,data_de_vencimento INTO saldo,custo,validade FROM lote WHERE id=p_lote FOR UPDATE;
 IF custo IS NULL THEN RAISE EXCEPTION 'Informe o custo inicial do lote antes de movimentar'; END IF;
 IF saldo<p_quantidade THEN RAISE EXCEPTION 'Saldo insuficiente'; END IF;
 IF validade<current_date THEN RAISE EXCEPTION 'Lote vencido'; END IF;
 IF (SELECT estoque_atual FROM produto WHERE id=produto_id)<>(SELECT coalesce(sum(quantidade),0) FROM lote WHERE id_produto=produto_id)
 THEN RAISE EXCEPTION 'Saldo de produto e lotes divergente'; END IF;
 UPDATE lote SET quantidade=quantidade-p_quantidade WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual-p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(data_movimentacao,quantidade,tipo,id_lote,id_usuario,id_setor,valor_unitario_movimentado,chave_operacao)
 VALUES(localtimestamp,p_quantidade,'S',p_lote,p_usuario,p_setor,round(custo,2),p_chave);
END $$;

CREATE VIEW vw_estoque_minimo AS SELECT p.id,p.nome,p.estoque_atual,p.estoque_minimo FROM produto p WHERE estoque_atual<estoque_minimo;
CREATE VIEW vw_saidas AS SELECT * FROM movimentacao WHERE tipo='S';
CREATE VIEW vw_produtos_fornecedores AS SELECT p.id,p.nome,pf.id_fornecedor,pf.preco_unitario_aquisicao FROM produto p JOIN produto_fornecedor pf ON pf.id_produto=p.id;
CREATE VIEW vw_consumo_categoria AS SELECT p.id_categoria,p.id_unidade_medida,sum(m.quantidade) AS quantidade,sum(m.quantidade*m.valor_unitario_movimentado) AS valor FROM movimentacao m JOIN lote l ON l.id=m.id_lote JOIN produto p ON p.id=l.id_produto WHERE m.tipo='S' GROUP BY p.id_categoria,p.id_unidade_medida;
```

</details>

<details>
<summary><strong>Scripts V3 e V4 — auditoria de custo e configurações</strong></summary>

```sql
CREATE TABLE auditoria_custo_inicial(id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,id_lote integer NOT NULL UNIQUE REFERENCES lote(id),id_usuario integer NOT NULL REFERENCES usuario(id),custo numeric(14,6) NOT NULL CHECK(custo>=0),instante timestamptz NOT NULL DEFAULT current_timestamp);
CREATE TRIGGER custo_inicial_imutavel BEFORE UPDATE OR DELETE ON auditoria_custo_inicial FOR EACH ROW EXECUTE FUNCTION proteger_historico();

CREATE TABLE public.preferencia_usuario (
    id_usuario integer PRIMARY KEY REFERENCES public.usuario(id),
    tema varchar(10) NOT NULL DEFAULT 'claro'
        CHECK (tema IN ('claro', 'escuro')),
    densidade varchar(12) NOT NULL DEFAULT 'confortavel'
        CHECK (densidade IN ('confortavel', 'compacta'))
);

CREATE TABLE public.configuracao_sistema (
    id smallint PRIMARY KEY CHECK (id = 1),
    nome_organizacao varchar(80) NOT NULL
        CHECK (length(btrim(nome_organizacao)) BETWEEN 1 AND 80)
);

INSERT INTO public.configuracao_sistema(id, nome_organizacao)
VALUES (1, 'Almoxarifado');

COMMENT ON TABLE public.preferencia_usuario IS 'Preferências visuais por usuário.';
COMMENT ON COLUMN public.preferencia_usuario.id_usuario IS 'PK e FK da conta proprietária das preferências.';
COMMENT ON COLUMN public.preferencia_usuario.tema IS 'Tema visual: claro ou escuro.';
COMMENT ON COLUMN public.preferencia_usuario.densidade IS 'Espaçamento das células das tabelas.';
COMMENT ON TABLE public.configuracao_sistema IS 'Configuração global única da instalação.';
COMMENT ON COLUMN public.configuracao_sistema.id IS 'Chave fixa 1 para impedir múltiplas configurações globais.';
COMMENT ON COLUMN public.configuracao_sistema.nome_organizacao IS 'Nome exibido no cabeçalho das páginas autenticadas.';
```

</details>

#### Constraints

As tabelas usam chaves primárias, chaves estrangeiras, `UNIQUE` (por exemplo `fornecedor.cnpj`, `produto.codigo_barras`, `movimentacao.chave_operacao`, `localizacao` por galpão/corredor/prateleira/posição), `CHECK` (por exemplo `movimentacao.tipo IN ('E','S')`, `lote.custo_medio >= 0`, `itempedido.quantidade_recebida <= quantidade`, `preferencia_usuario.tema IN ('claro','escuro')`) e `NOT NULL`. A lista completa por tabela está no dicionário de dados (seção 7.3).

#### Índices

Além dos índices criados pelas chaves primárias e `UNIQUE`, a migração V5 cria índices para as consultas e relatórios (`idx_movimento_lote_data`, `idx_saida_data`, `idx_saida_setor_data`, `idx_telefone_fornecedor` e `idx_produto_fornecedor_inverso`) e confere a definição dos índices já existentes (`idx_lote_produto`, `idx_itempedido_pedido`, `idx_produto_categoria`).

<details>
<summary><strong>Script V5 — índices</strong></summary>

```sql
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
```

</details>

### 7.5 Views dos relatórios

A migração V6 cria uma view por relatório, já com as junções e nomes descritivos. A conta de consulta `pince_leitor` acessa apenas essas views, sem nenhum privilégio sobre as tabelas.

| View | Relatório | Tabelas unidas |
|---|---|---|
| `vw_relatorio_estoque_minimo` | Estoque abaixo do mínimo | produto, categoria, unidade_medida, localizacao |
| `vw_relatorio_saidas` | Saídas por período | movimentacao, lote, produto, categoria, unidade_medida, setor, usuario |
| `vw_relatorio_produtos_fornecedores` | Produtos e fornecedores | produto, categoria, produto_fornecedor, fornecedor, telefone_fornecedor |
| `vw_relatorio_consumo_categoria` | Consumo por categoria e unidade | agrega `vw_relatorio_saidas` |
| `vw_relatorio_pedidos` | Acompanhamento de compras | pedido, fornecedor, itempedido |

<details>
<summary><strong>Script V6 — views de relatório com junções</strong></summary>

```sql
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
```

</details>

### 7.6 Triggers

Quatro triggers protegem o histórico e registram mudanças de estado, sem repetir a atualização de saldos feita pelas procedures:

| Trigger | Tabela e momento | Função |
|---|---|---|
| `movimento_imutavel` | `movimentacao`, antes de `UPDATE` ou `DELETE` | Impede alterar ou excluir movimentações (`proteger_historico`) |
| `auditoria_imutavel` | `auditoria_pedido`, antes de `UPDATE` ou `DELETE` | Impede alterar ou excluir a auditoria (`proteger_historico`) |
| `custo_inicial_imutavel` | `auditoria_custo_inicial`, antes de `UPDATE` ou `DELETE` | Impede alterar ou excluir a auditoria de custo (`proteger_historico`) |
| `pedido_auditoria` | `pedido`, depois de `INSERT` ou `UPDATE` do status | Exige responsável ativo, valida as transições de estado e grava a auditoria (`auditar_pedido`) |

```sql
CREATE FUNCTION proteger_historico() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN RAISE EXCEPTION 'Historico nao pode ser alterado ou excluido'; END $$;
CREATE TRIGGER movimento_imutavel BEFORE UPDATE OR DELETE ON movimentacao FOR EACH ROW EXECUTE FUNCTION proteger_historico();
CREATE TRIGGER auditoria_imutavel BEFORE UPDATE OR DELETE ON auditoria_pedido FOR EACH ROW EXECUTE FUNCTION proteger_historico();

CREATE FUNCTION auditar_pedido() RETURNS trigger LANGUAGE plpgsql AS $$
DECLARE autor integer;
BEGIN
 IF TG_OP='UPDATE' AND OLD.status=NEW.status THEN RETURN NEW; END IF;
 autor:=nullif(current_setting('pince.usuario_id',true),'')::integer;
 IF autor IS NULL OR NOT EXISTS(SELECT 1 FROM usuario WHERE id=autor AND ativo) THEN
  RAISE EXCEPTION 'Responsavel ativo obrigatorio para alterar pedido';
 END IF;
 IF TG_OP='UPDATE' AND NOT ((OLD.status='ABERTO' AND NEW.status IN ('PENDENTE','CANCELADO'))
  OR (OLD.status='PENDENTE' AND NEW.status IN ('PARCIAL','RECEBIDO','CANCELADO'))
  OR (OLD.status='PARCIAL' AND NEW.status='RECEBIDO')) THEN RAISE EXCEPTION 'Transicao de pedido invalida'; END IF;
 INSERT INTO auditoria_pedido(id_pedido,id_usuario,estado_anterior,estado_novo)
 VALUES(NEW.id,autor,CASE WHEN TG_OP='UPDATE' THEN OLD.status ELSE NULL END,NEW.status);
 RETURN NEW;
END $$;
CREATE TRIGGER pedido_auditoria AFTER INSERT OR UPDATE OF status ON pedido FOR EACH ROW EXECUTE FUNCTION auditar_pedido();
```

### 7.7 Stored procedures

As procedures `registrar_entrada` e `registrar_saida` executam a regra de negócio central do estoque de forma atômica. Ambas: (1) usam a chave da operação (`chave_operacao`) com trava consultiva para tratar reenvios sem duplicar o lançamento; (2) verificam usuário ativo e setor existente; (3) bloqueiam produto e lote (`FOR UPDATE`); (4) conferem a consistência entre o saldo do produto e a soma dos lotes; (5) atualizam o saldo do lote e do produto e inserem a movimentação, tudo na mesma transação. A entrada recalcula o custo médio do lote e, quando vinculada a um pedido, atualiza a quantidade recebida do item. A saída recusa saldo insuficiente, lote vencido e lote sem custo inicial, e usa o custo médio como valor da movimentação.

```sql
CREATE PROCEDURE registrar_saida(p_lote integer,p_usuario integer,p_setor integer,p_quantidade numeric,p_chave uuid)
LANGUAGE plpgsql AS $$
DECLARE produto_id integer; saldo numeric; custo numeric; validade date; anterior movimentacao%ROWTYPE;
BEGIN
 IF p_chave IS NULL OR p_quantidade IS NULL OR p_quantidade<=0 OR p_quantidade<>round(p_quantidade,3) THEN RAISE EXCEPTION 'Quantidade ou chave invalidas'; END IF;
 PERFORM pg_advisory_xact_lock(hashtextextended(p_chave::text,0));
 SELECT * INTO anterior FROM movimentacao WHERE chave_operacao=p_chave;
 IF FOUND THEN
  IF anterior.tipo<>'S' OR anterior.id_lote IS DISTINCT FROM p_lote OR anterior.id_usuario IS DISTINCT FROM p_usuario
   OR anterior.id_setor IS DISTINCT FROM p_setor OR anterior.quantidade IS DISTINCT FROM p_quantidade
  THEN RAISE EXCEPTION 'Chave reutilizada com dados diferentes'; END IF;
  RETURN;
 END IF;
 IF NOT EXISTS(SELECT 1 FROM usuario WHERE id=p_usuario AND ativo) THEN RAISE EXCEPTION 'Usuario inativo'; END IF;
 IF NOT EXISTS(SELECT 1 FROM setor WHERE id=p_setor) THEN RAISE EXCEPTION 'Setor inexistente'; END IF;
 SELECT id_produto INTO produto_id FROM lote WHERE id=p_lote;
 IF produto_id IS NULL THEN RAISE EXCEPTION 'Lote inexistente'; END IF;
 PERFORM 1 FROM produto WHERE id=produto_id FOR UPDATE;
 SELECT quantidade,custo_medio,data_de_vencimento INTO saldo,custo,validade FROM lote WHERE id=p_lote FOR UPDATE;
 IF custo IS NULL THEN RAISE EXCEPTION 'Informe o custo inicial do lote antes de movimentar'; END IF;
 IF saldo<p_quantidade THEN RAISE EXCEPTION 'Saldo insuficiente'; END IF;
 IF validade<current_date THEN RAISE EXCEPTION 'Lote vencido'; END IF;
 IF (SELECT estoque_atual FROM produto WHERE id=produto_id)<>(SELECT coalesce(sum(quantidade),0) FROM lote WHERE id_produto=produto_id)
 THEN RAISE EXCEPTION 'Saldo de produto e lotes divergente'; END IF;
 UPDATE lote SET quantidade=quantidade-p_quantidade WHERE id=p_lote;
 UPDATE produto SET estoque_atual=estoque_atual-p_quantidade WHERE id=produto_id;
 INSERT INTO movimentacao(data_movimentacao,quantidade,tipo,id_lote,id_usuario,id_setor,valor_unitario_movimentado,chave_operacao)
 VALUES(localtimestamp,p_quantidade,'S',p_lote,p_usuario,p_setor,round(custo,2),p_chave);
END $$;
```

O código Java chama as procedures com `CALL registrar_saida(?,?,?,?,?)` e `CALL registrar_entrada(?,?,?,?,?,?,?)`. A procedure `registrar_entrada` completa está no script V2 (seção 7.4).

### 7.8 Política de acesso: usuários, grupos e privilégios

O script [sql/08_acessos.sql](sql/08_acessos.sql) separa o uso operacional da consulta de relatórios, com grupos (papéis sem login) e usuários (papéis com login):

| Papel | Tipo | Privilégios |
|---|---|---|
| `pince_execucao` | Grupo | `SELECT`, `INSERT`, `UPDATE`, `DELETE` nas tabelas de cadastro; apenas `SELECT` e `INSERT` em movimentações e auditorias; `EXECUTE` nas procedures; `SELECT` nas views |
| `pince_relatorios` | Grupo | Somente `SELECT` nas views |
| `pince_app` | Usuário (login) | Membro de `pince_execucao`; usado pela aplicação |
| `pince_leitor` | Usuário (login) | Membro de `pince_relatorios`; consulta de relatórios |

Nenhum papel é superusuário, e os privilégios do grupo `PUBLIC` sobre tabelas, sequências e rotinas do schema são revogados. A conta `pince_app` não cria tabelas nem apaga movimentações; `pince_leitor` não lê a tabela de usuários. As migrações usam uma conexão administrativa distinta da aplicação. Os registros de aplicação do script estão em [docs/banco-de-dados/evidencias-acessos.md](docs/banco-de-dados/evidencias-acessos.md).

<details>
<summary><strong>Script de acessos (sql/08_acessos.sql)</strong></summary>

```sql
-- Execute a primeira criação uma única vez. Use uma transação para não deixar grants pela metade.
BEGIN;
-- Papéis pertencem ao cluster; reutilizar ao provisionar teste ou restauração.
DO $$
DECLARE nome text;
BEGIN
  FOREACH nome IN ARRAY ARRAY['pince_execucao', 'pince_relatorios', 'pince_app', 'pince_leitor'] LOOP
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = nome) THEN
      EXECUTE format('CREATE ROLE %I %s INHERIT NOSUPERUSER NOCREATEDB NOCREATEROLE',
        nome, CASE WHEN nome IN ('pince_app', 'pince_leitor') THEN 'LOGIN' ELSE 'NOLOGIN' END);
    ELSIF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = nome
        AND (rolsuper OR rolcreatedb OR rolcreaterole OR rolreplication OR rolbypassrls
             OR rolcanlogin <> (nome IN ('pince_app', 'pince_leitor')))) THEN
      RAISE EXCEPTION 'Papel % possui privilégios incompatíveis; revisar antes de prosseguir.', nome;
    END IF;
  END LOOP;
END $$;
GRANT pince_execucao TO pince_app;
GRANT pince_relatorios TO pince_leitor;

-- O banco atual é dedicado ao PINCE; o nome pode ser pince, neondb ou postgres (Supabase).
-- No Supabase, os serviços internos (Auth, Storage) conectam na mesma base; por isso
-- o CONNECT de PUBLIC é mantido lá e o isolamento é feito nos objetos do schema public.
DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'supabase_admin') THEN
    EXECUTE format('REVOKE CONNECT, TEMPORARY ON DATABASE %I FROM PUBLIC', current_database());
  END IF;
  EXECUTE format('GRANT CONNECT ON DATABASE %I TO pince_execucao, pince_relatorios', current_database());
END $$;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO pince_execucao, pince_relatorios;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
REVOKE EXECUTE ON ALL ROUTINES IN SCHEMA public FROM PUBLIC;

GRANT SELECT, INSERT, UPDATE, DELETE ON
  public.estado, public.cidade, public.bairro, public.cep,
  public.categoria, public.fornecedor, public.email_fornecedor,
  public.endereco_fornecedor, public.telefone_fornecedor,
  public.localizacao, public.unidade_medida, public.produto,
  public.lote, public.usuario, public.setor, public.pedido,
  public.itempedido, public.produto_fornecedor,
  public.preferencia_usuario
TO pince_execucao;

GRANT SELECT, UPDATE ON public.configuracao_sistema TO pince_execucao;
GRANT SELECT, INSERT ON public.movimentacao, public.auditoria_pedido,
  public.auditoria_custo_inicial TO pince_execucao;
GRANT SELECT ON public.saldo_inicial_migracao TO pince_execucao;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO pince_execucao;

GRANT SELECT ON public.vw_estoque_minimo, public.vw_saidas,
  public.vw_produtos_fornecedores, public.vw_consumo_categoria
TO pince_execucao, pince_relatorios;

-- Views de relatório com junções (V6): o leitor consulta relatórios completos
-- sem nenhum privilégio sobre as tabelas.
GRANT SELECT ON public.vw_relatorio_estoque_minimo, public.vw_relatorio_saidas,
  public.vw_relatorio_produtos_fornecedores, public.vw_relatorio_consumo_categoria,
  public.vw_relatorio_pedidos
TO pince_execucao, pince_relatorios;

GRANT EXECUTE ON PROCEDURE public.registrar_entrada(integer,integer,integer,numeric,numeric,uuid,integer)
TO pince_execucao;
GRANT EXECUTE ON PROCEDURE public.registrar_saida(integer,integer,integer,numeric,uuid)
TO pince_execucao;
GRANT EXECUTE ON FUNCTION public.proteger_historico(), public.auditar_pedido()
TO pince_execucao;

-- Executar como o mesmo proprietário que criará os objetos de futuras migrações.
ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE EXECUTE ON ROUTINES FROM PUBLIC;

-- Supabase: os papéis da API de Dados (anon e authenticated) recebem acesso a todo o
-- schema public por padrão. A aplicação não usa a API; esses acessos são removidos.
DO $$
BEGIN
  IF EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'anon')
     AND EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'authenticated') THEN
    REVOKE ALL ON ALL TABLES IN SCHEMA public FROM anon, authenticated;
    REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM anon, authenticated;
    REVOKE ALL ON ALL ROUTINES IN SCHEMA public FROM anon, authenticated;
    ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM anon, authenticated;
    ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON SEQUENCES FROM anon, authenticated;
    ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON ROUTINES FROM anon, authenticated;
  END IF;
END $$;
COMMIT;
```

</details>

### 7.9 Backup e restauração

A política completa está em [docs/banco-de-dados/backup-restore.md](docs/banco-de-dados/backup-restore.md).

| Item | Configuração |
|---|---|
| Escopo | Schema `public` (tabelas, views, procedures, triggers, índices e histórico do Flyway) |
| Tipo | Backup lógico com `pg_dump --format=custom --no-owner --no-acl` |
| Frequência | Diária às 20h e sempre antes de aplicar nova migração ou carga de dados |
| Destino | Pasta local protegida e ignorada pelo Git, com segunda cópia semanal em armazenamento externo |
| Integridade | `pg_restore --list` após o dump e SHA256 gravado em arquivo separado |
| Retenção | 7 backups diários e 4 semanais |
| RPO / RTO | 24 horas / 1 hora |
| Restauração | Sempre em base nova `pince_restore_*`, sem sobrescrever a base de trabalho; ensaio mensal e após cada migração |

Scripts disponíveis em [scripts/](scripts/):

```bash
# Backup e restauração (macOS/Linux, banco compartilhado)
scripts/backup-supabase.sh
PINCE_RESTORE_DESCARTAR=1 scripts/restaurar-supabase.sh .local-backups/supabase/ARQUIVO.dump

# Agendamento diário (crontab -e)
0 20 * * * cd /caminho/para/pince && scripts/backup-supabase.sh >> .local-backups/supabase/backup.log 2>&1
```

No Windows, `scripts/backup.ps1`, `scripts/restaurar-backup.ps1` e `scripts/agendar-backup.ps1` executam o mesmo fluxo.

## 8 Scripts dos relatórios (SELECTs)

O sistema possui quatro tipos de relatório na interface (estoque mínimo, saídas por período, produtos e fornecedores, consumo por categoria) e um quinto, de pedidos de compra, disponível como view. Todos usam junções e views. O arquivo completo está em [sql/07_relatorios_atuais.sql](sql/07_relatorios_atuais.sql); a descrição dos filtros e das ordenações está em [docs/relatorios/relatorios.md](docs/relatorios/relatorios.md).

| Relatório | Pergunta respondida | Junções |
|---|---|---|
| Estoque mínimo | Quais produtos precisam de reposição? | `vw_estoque_minimo` + produto, categoria, localizacao |
| Saídas por período | Que materiais foram retirados, quando e para qual setor? | `vw_saidas` + lote, produto, categoria, usuario, setor |
| Produtos e fornecedores | Quem fornece cada produto e a que preço? | produto, categoria, `vw_produtos_fornecedores`, fornecedor |
| Consumo por categoria e unidade | Quanto cada categoria consumiu, sem somar unidades incompatíveis? | categoria, produto, unidade_medida, lote, `vw_saidas` |
| Pedidos de compra | Qual o total e o percentual recebido de cada pedido? | `vw_relatorio_pedidos` |

### 8.1 SELECTs executados pela aplicação

```sql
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
```

### 8.2 SELECTs sobre as views de relatório (V6)

Executáveis pela conta `pince_leitor`, que só possui `SELECT` nestas views.

```sql
-- 1. Estoque abaixo do mínimo, do maior déficit para o menor.
SELECT produto, categoria, unidade, localizacao,
       estoque_atual, estoque_minimo, quantidade_faltante
FROM public.vw_relatorio_estoque_minimo
ORDER BY quantidade_faltante DESC, categoria, produto;

-- 2. Saídas de um período (início inclusivo, fim exclusivo) por setor.
SELECT to_char(data_movimentacao, 'DD/MM/YYYY HH24:MI') AS data,
       produto, numero_lote, setor, responsavel, quantidade, valor_total
FROM public.vw_relatorio_saidas
WHERE data_movimentacao >= date_trunc('month', current_date)
  AND data_movimentacao <  date_trunc('month', current_date) + interval '1 month'
ORDER BY data_movimentacao DESC, id_movimentacao DESC;

-- 2b. Total gasto por setor e centro de custo (agregação sobre a view).
SELECT setor, centro_custo, count(*) AS saidas, sum(valor_total) AS valor_total
FROM public.vw_relatorio_saidas
GROUP BY setor, centro_custo
ORDER BY valor_total DESC;

-- 3. Produtos e fornecedores, com o menor preço de cada produto destacado.
SELECT produto, categoria, fornecedor, cnpj, telefones, preco_unitario_aquisicao,
       preco_unitario_aquisicao = min(preco_unitario_aquisicao)
           OVER (PARTITION BY id_produto) AS menor_preco
FROM public.vw_relatorio_produtos_fornecedores
ORDER BY categoria, produto, preco_unitario_aquisicao;

-- 4. Consumo por categoria e unidade (unidades diferentes não são somadas).
SELECT categoria, unidade, produtos_com_saida, movimentos, quantidade, valor_total
FROM public.vw_relatorio_consumo_categoria
ORDER BY valor_total DESC, categoria, unidade;

-- 5. Pedidos de compra em andamento e percentual recebido.
SELECT id_pedido, to_char(data_pedido, 'DD/MM/YYYY') AS data, status, fornecedor,
       itens, quantidade_pedida, quantidade_recebida, valor_total, percentual_recebido
FROM public.vw_relatorio_pedidos
WHERE status IN ('ABERTO', 'PENDENTE', 'PARCIAL')
ORDER BY data_pedido, id_pedido;
```

## 9 Diagramas UML

As fontes editáveis (PlantUML) e as explicações de cada diagrama estão em [docs/diagramas/modelos-software.md](docs/diagramas/modelos-software.md).

### 9.1 Casos de uso

![Diagrama de casos de uso](docs/diagramas/png/casos-de-uso.png)

*Figura 10 — Casos de uso. Operador e gestor herdam os casos comuns de usuário; o administrador reúne as permissões dos dois. Fonte: elaborado pelos autores (2026).*

### 9.2 Diagramas de sequência

![Sequência: registrar saída](docs/diagramas/png/sequencia-registrar-saida.png)

*Figura 11 — Sequência de saída de estoque. O Java valida antes para informar o erro, e a procedure `registrar_saida` revalida sob bloqueio. Fonte: elaborado pelos autores (2026).*

![Sequência: receber pedido](docs/diagramas/png/sequencia-receber-pedido.png)

*Figura 12 — Sequência de recebimento de pedido. Um reenvio com a mesma chave não duplica a entrada nem altera o status. Fonte: elaborado pelos autores (2026).*

![Sequência: relatório](docs/diagramas/png/sequencia-relatorio.png)

*Figura 13 — Sequência de geração de relatório e exportação CSV. Fonte: elaborado pelos autores (2026).*

### 9.3 Diagramas de atividades

![Atividades: registrar movimentação](docs/diagramas/png/atividades-registrar-movimentacao.png)

*Figura 14 — Atividades de registro de movimentação, com raias Operador, Sistema e Banco de dados. Fonte: elaborado pelos autores (2026).*

![Atividades: pedido de compra](docs/diagramas/png/atividades-pedido-compra.png)

*Figura 15 — Atividades do pedido de compra. Fonte: elaborado pelos autores (2026).*

### 9.4 Diagrama de estados

![Estados do pedido de compra](docs/diagramas/png/estados-pedido-compra.png)

*Figura 16 — Estados de `PedidoCompra`: `ABERTO`, `PENDENTE`, `PARCIAL`, `RECEBIDO` e `CANCELADO`. Itens só são editáveis em `ABERTO`; mudanças de estado geram auditoria pelo trigger `pedido_auditoria`. Fonte: elaborado pelos autores (2026).*

### 9.5 Diagrama de classes

![Diagrama de classes](docs/diagramas/png/classes.png)

*Figura 17 — Classes de domínio, serviços e relatórios (recorte). `Relatorio` é abstrata e suas quatro especializações são usadas pelo `RelatorioService` por meio do contrato comum. Fonte: elaborado pelos autores (2026).*

## 10 Resultados e testes

A suíte automatizada (`mvn verify`) possui **53 testes** e foi executada em **02/12/2026** em um PostgreSQL 18.3 temporário, com **53 aprovados, 0 falhas e 0 erros**. Ela cobre regras de domínio, persistência, entradas, saídas e idempotência, recebimentos parciais, concorrência, autenticação, CSRF, permissões por perfil, relatórios, views, procedures e configurações.

| Grupo de testes | Quantidade |
|---|---|
| Fluxos de estoque, compras, relatórios e banco (`FluxosIntegrationTest`) | 18 |
| Autenticação, perfis e configurações (`ConfiguracaoIntegrationTest`) | 18 |
| Regras de domínio (`DominioTest`) | 10 |
| Perfil de demonstração (`DemonstracaoIntegrationTest`) | 4 |
| Perfil de produção (`ProducaoConfigTest`) e inicialização (`PinceApplicationTests`) | 3 |

Os testes verificam cenários definidos; não substituem teste de carga nem homologação de todos os requisitos com o cliente. A [validação](docs/entrega/validacao-final.md) registra o ambiente e os limites, e a [conferência dos requisitos](docs/entrega/conferencia-requisitos.md) relaciona cada exigência do trabalho às evidências.

## 11 Conclusões

O PINCE reúne em uma aplicação o cadastro de materiais, a movimentação de estoque e o acompanhamento de compras. A integração entre Java e PostgreSQL permitiu aplicar regras antes da gravação e preservar a consistência dentro da transação: as procedures atualizam saldos e movimentação de forma atômica, e os triggers impedem a alteração do histórico. A hierarquia de relatórios mostra como consultas diferentes compartilham o mesmo contrato sem misturar suas regras, o que facilita acrescentar novos relatórios.

O trabalho integrou conteúdos das três disciplinas: a modelagem UML orientou a implementação em Java, o modelo relacional normalizado sustenta os relatórios por meio de junções e views, e a separação de privilégios e a política de backup tratam da segurança e da recuperação dos dados. Entre as dificuldades, destacam-se manter o saldo consistente sob acessos simultâneos, evitar lançamentos duplicados e conciliar a evolução do esquema com dados já existentes, o que levou ao uso de migrações versionadas.

Os testes oferecem evidência para os cenários exercitados. Não foram medidos desempenho com grande volume de dados nem os resultados de uso em um almoxarifado real. Como evoluções, ficam a geração automática de pedidos a partir do estoque mínimo, o tratamento de devoluções e transferências entre lotes e a publicação da aplicação em nuvem.

## 12 Como executar

```text
pince/
├── README.md                        # este artigo
├── pom.xml                          # projeto Maven
├── src/main/java/                   # aplicação Java
├── src/main/resources/templates/    # telas (Thymeleaf)
├── src/main/resources/db/migration/ # esquema atual, V1–V6 (Flyway)
├── src/test/                        # testes automatizados
├── sql/                             # consultas, acessos e scripts complementares
├── scripts/                         # backup, restauração e verificações
└── docs/                            # documentação de apoio
```

Use **JDK 21** e PostgreSQL. Crie uma base vazia chamada `pince`, configure a conexão em `application-local.properties` (ignorado pelo Git) ou nas variáveis de ambiente e execute:

```bash
./mvnw spring-boot:run        # Linux/macOS
.\mvnw.cmd spring-boot:run    # Windows
```

A aplicação abre em <http://localhost:8080> com login obrigatório. O primeiro administrador é criado pelas variáveis `PINCE_ADMIN_LOGIN` e `PINCE_ADMIN_SENHA`. Para testar sem banco, execute `./mvnw -Dtest=DominioTest,ProducaoConfigTest test`; a suíte completa exige uma base descartável. O [guia de execução](docs/guias/execucao.md) detalha a conexão local ou ao banco compartilhado no Supabase, a instalação nova e os testes; o [mapa do projeto](docs/guias/estrutura-projeto.md) ajuda a localizar as classes.

## Referências

ANDERSON, David J. **Kanban**: successful evolutionary change for your technology business. Sequim: Blue Hole Press, 2010.

ELMASRI, Ramez; NAVATHE, Shamkant B. **Sistemas de banco de dados**. 7. ed. São Paulo: Pearson, 2018.

FOWLER, Martin. **UML essencial**: um breve guia para a linguagem-padrão de modelagem de objetos. 3. ed. Porto Alegre: Bookman, 2005.

SOMMERVILLE, Ian. **Engenharia de software**. 10. ed. São Paulo: Pearson, 2018.

ALVES, Roberson Junior Fernandes. **bd2-exemplo-hotel**: exemplo de trabalho final de Banco de Dados II (Hotel Paraíso). GitHub, [s. d.]. Disponível em: https://github.com/robersonjfa/bd2-exemplo-hotel. Acesso em: 1 dez. 2026.
