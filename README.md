# PINCE — Plataforma Integrada de Controle de Estoque

**Trabalho Final Integrado — Programação II · Engenharia de Software I · Banco de Dados II**

Ciência da Computação — UNOESC São Miguel do Oeste · 2026

| Integrante | Matrícula |
|---|---|
| André Gabriel Sikorski Boeno | 438957 |
| Ismael Stefanello Signor | 453522 |
| Matheus Guaresi Furlan | 448865 |
| Miguel Veroneze Rodrigues | 446131 |

> Controle de almoxarifado: produtos, lotes, entradas, saídas e compras, com o responsável e o setor registrados em cada movimentação.

Este README reúne o trabalho em seções curtas e numeradas, com exemplos para a apresentação e links para a documentação completa.

---

## 1. Roteiro

| Parte | Seções |
|---|---|
| O problema e o negócio | [3](#3-o-problema-e-o-objetivo) a [7](#7-modelo-de-negócio--limites-do-escopo) |
| Planejamento | [8](#8-planejamento--método-kanban) e [9](#9-planejamento--versionamento-e-tempo-de-desenvolvimento) |
| Requisitos | [10](#10-requisitos-funcionais) e [11](#11-requisitos-não-funcionais) |
| Aplicação em Java | [12](#12-tecnologias) a [18](#18-recursos-adicionais) |
| Telas do sistema | [19](#19-tela--acesso-ao-sistema) a [25](#25-tela--relatórios) |
| Banco de dados | [26](#26-banco-de-dados--modelo-relacional) a [44](#44-backup-e-restauração) |
| Relatórios (SELECTs) | [45](#45-relatórios--visão-geral) a [50](#50-relatório-5--pedidos-de-compra) |
| Modelagem UML | [51](#51-uml--casos-de-uso) a [58](#58-uml--classes) |
| Testes e execução | [59](#59-resultados--testes-automatizados) e [61](#61-como-executar) |

---

## 2. Onde está cada exigência do trabalho

| Disciplina | Exigência | Seção |
|---|---|---|
| Todas | Telas do sistema | [19](#19-tela--acesso-ao-sistema) a [25](#25-tela--relatórios) |
| Todas | Scripts de criação do banco | [32](#32-scripts-de-criação--migrações-flyway) a [35](#35-scripts-de-criação--índices-v5) |
| Todas | Diagrama relacional e dicionário de dados | [26](#26-banco-de-dados--modelo-relacional), [28](#28-dicionário-de-dados--cadastros-de-apoio) a [31](#31-dicionário-de-dados--compras-e-auditoria) |
| Todas | UML (casos de uso, sequência, atividades, estados e classes) | [51](#51-uml--casos-de-uso) a [58](#58-uml--classes) |
| Todas | SELECTs dos relatórios | [45](#45-relatórios--visão-geral) a [50](#50-relatório-5--pedidos-de-compra) |
| Todas | Modelo de negócio | [4](#4-modelo-de-negócio--perfis) a [7](#7-modelo-de-negócio--limites-do-escopo) |
| Programação II | Encapsulamento, herança e polimorfismo | [14](#14-programação-orientada-a-objetos--encapsulamento), [15](#15-programação-orientada-a-objetos--herança-e-polimorfismo) |
| Programação II | JavaDoc e convenções, persistência, recursos adicionais, GitHub | [16](#16-javadoc-e-convenções-java), [17](#17-persistência-e-transações), [18](#18-recursos-adicionais), [9](#9-planejamento--versionamento-e-tempo-de-desenvolvimento) |
| Engenharia de Software I | Metodologia de planejamento e Git | [8](#8-planejamento--método-kanban), [9](#9-planejamento--versionamento-e-tempo-de-desenvolvimento) |
| Banco de Dados II | Normalização | [27](#27-banco-de-dados--normalização) |
| Banco de Dados II | Criação, índices, views e constraints | [32](#32-scripts-de-criação--migrações-flyway) a [37](#37-views--exemplo-relatório-1) |
| Banco de Dados II | Triggers e stored procedures | [38](#38-triggers) a [41](#41-stored-procedures--registrar_saida) |
| Banco de Dados II | Usuários, grupos e privilégios | [42](#42-usuários-grupos-e-privilégios), [43](#43-usuários-grupos-e-privilégios--script) |
| Banco de Dados II | Backup e restauração | [44](#44-backup-e-restauração) |

---

## 3. O problema e o objetivo

**Problema.** Sem um sistema, o saldo registrado diverge do saldo físico, a origem de uma retirada não é rastreável e a reposição só é percebida quando o material acaba.

**Objetivo.** Organizar o fluxo do almoxarifado, do cadastro do produto à compra e à distribuição aos setores, integrando as três disciplinas:

- **Programação II:** orientação a objetos, persistência e documentação de código.
- **Engenharia de Software I:** requisitos, modelagem UML e planejamento.
- **Banco de Dados II:** modelo relacional, SQL avançado, segurança e backup.

O projeto evolui o trabalho de Banco de Dados I.

---

## 4. Modelo de negócio — perfis

O PINCE apoia a identificação de produtos, o conhecimento de saldo e localização, o registro de entradas e saídas para setores e o acompanhamento de compras.

| Perfil | O que faz |
|---|---|
| Administrador | Gerencia usuários, cadastros de apoio e custo inicial; executa também as operações dos demais perfis |
| Operador | Mantém produtos, fornecedores, vínculos e lotes; registra movimentações |
| Gestor | Gerencia pedidos, recebimentos, auditoria de status e relatórios |
| Todos os usuários ativos | Consultam estoque, disponibilidade e histórico; alteram a própria senha |

---

## 5. Modelo de negócio — fluxo operacional

O fluxo come?a no cadastro de produtos, fornecedores e lotes. Uma entrada direta ou o recebimento de uma compra aumenta o saldo. A sa?da registra o consumo de um setor, e os movimentos alimentam o hist?rico e os relat?rios.

---

## 6. Modelo de negócio — regras principais

- Quantidades positivas, com até três casas decimais; valores monetários nunca negativos.
- Saída exige **saldo suficiente, custo conhecido e lote não vencido**.
- Cada operação tem uma **chave UUID**: reenviar os mesmos dados devolve a operação já registrada; dados diferentes são recusados. Isso evita lançamentos duplicados.
- Itens do pedido só mudam em `ABERTO`. `PARCIAL` e `RECEBIDO` decorrem do que foi recebido, e pedido com recebimento não pode ser cancelado.
- **Movimentações e auditorias não podem ser alteradas nem excluídas.**
- O estoque mínimo sinaliza a reposição, mas não cria pedido automaticamente.

---

## 7. Modelo de negócio — limites do escopo

Não há fluxo de venda, faturamento, devolução, transferência entre lotes nem cancelamento do saldo pendente de um pedido parcialmente recebido.

Não há medição documentada de redução de custos ou desperdícios.

---

## 8. Planejamento — método Kanban

Um quadro único para as três disciplinas. Cada cartão registra título, requisito (RF/RNF/RT), responsável, critério de aceite, datas reais, revisor e evidência (commit, arquivo ou teste).

| Coluna | Critério para entrar | Limite |
|---|---|---|
| A fazer | Necessidade descrita e priorizada | Sem limite |
| Pronto | Objetivo, aceite, responsável e dependências definidos | 5 |
| Em andamento | Alguém está trabalhando | 3 na equipe |
| Em revisão | Resultado disponível para outro integrante conferir | 2 |
| Concluído | Aceite verificado, com evidência vinculada | Sem limite |

No limite de uma coluna, a equipe conclui ou revisa antes de iniciar outra atividade. A cada ciclo: demonstração do entregue, dificuldades registradas e uma melhoria escolhida para o ciclo seguinte.

---

## 9. Planejamento — versionamento e tempo de desenvolvimento

Repositório no GitHub: [miguel-veronezee/pince](https://github.com/miguel-veronezee/pince).

| Etapa | Duração | Entregas registradas no histórico Git |
|---|---|---|
| 1 | 2 dias | Organização inicial do projeto e primeiras alterações da aplicação |
| 2 | 3 dias | Login seguro e configurações persistentes; temas, densidade e layout responsivo; relatórios sobre views e índices; separação dos acessos SQL, automação de backup e Docker |
| 3 | 4 dias | Diagramas UML (casos de uso, sequência, atividades, estados, classes); alteração de estrutura e visual; banco compartilhado no Supabase |
| 4 | 2 dias | Modificações no banco, correção de bugs e testes, edição e exclusão de unidades de medida, documentação e JavaDoc |

Ao todo, 11 dias de desenvolvimento.

---

## 10. Requisitos funcionais

| Área | Funcionalidades | Requisitos |
|---|---|---|
| Cadastros | Produtos, categorias, unidades, localizações, fornecedores, contatos, setores, lotes e usuários | RF01–RF10, RF12–RF13 |
| Estoque | Disponibilidade, localização, entrada, saída e histórico por lote | RF11, RF14–RF21, RF29–RF30, RF34–RF35, RF40 |
| Compras | Pedidos, itens, recebimento parcial, transições de estado e auditoria | RF22–RF24, RF38–RF39, RF41 |
| Relatórios | Estoque mínimo, saídas, fornecimento, consumo e exportação CSV | RF25–RF28, RF36–RF37, RF42 |
| Acesso | Login, logout, troca de senha e permissões por perfil | RF31–RF33 |
| Configurações | Preferências de aparência e nome da organização | RF43–RF44 |

A especificação completa (perfil, regras e critério de aceite de cada requisito, regras de negócio e rastreabilidade com os casos de uso) está em [docs/requisitos/requisitos.md](docs/requisitos/requisitos.md).

---

## 11. Requisitos não funcionais

| ID | Requisito |
|---|---|
| RNF04 | Integridade referencial garantida pelo banco |
| RNF07, RNF25 | Consistência por transações; sem gravação parcial, perda de atualização ou saldo negativo em acessos concorrentes |
| RNF12 | Banco na Terceira Forma Normal (3FN) |
| RNF18 | Senhas somente como hash BCrypt (custo 12) |
| RNF19, RNF20 | Operações negadas sem autorização; consultas parametrizadas; credenciais fora do código |
| RNF21 | Auditoria preservada: alteração e exclusão barradas por triggers |
| RNF22 | Recuperação por backup e restauração testada |
| RNF26 | Decimais sem perda de precisão (`BigDecimal` e `NUMERIC`) |

Metas de desempenho (RNF05) dependem de volume e tempo definidos pelo cliente e não foram medidas.

---

## 12. Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 21 | Regras de negócio e aplicação |
| Spring Boot e Spring Security | Inicialização, rotas, transações e controle de acesso |
| Thymeleaf, HTML, CSS e JavaScript | Interface web |
| JDBC e PostgreSQL | Consultas e persistência |
| Flyway | Migrações do banco (V1 a V6) |
| JUnit e MockMvc | Testes de regras, serviços e rotas |
| PlantUML e Mermaid | Diagramas UML e modelo relacional |
| Maven e Docker | Compilação, testes, empacotamento e imagem |

---

## 13. Arquitetura

[Abrir diagrama: Arquitetura em componentes]](docs/diagramas/png/componentes.png)

| Pacote (`br.edu.unoesc.pince`) | Responsabilidade |
|---|---|
| `web` | Controllers, formatação, tratamento de erros e modelo dos templates |
| `cadastro`, `estoque`, `compra`, `consulta`, `relatorio`, `configuracao` | Serviços e repositórios de cada área |
| `dominio` | Regras independentes da interface (`SaldoEstoque`, `PedidoCompra`, `Validacao`) |
| `seguranca` | Autenticação, perfis, Spring Security e provisionamento do administrador |

Persistência com `JdbcTemplate`, sem entidades JPA.

---

## 14. Programação orientada a objetos — encapsulamento

Para demonstrar encapsulamento, acompanhe o que acontece quando uma retirada supera o saldo. O método recusa a operação antes de alterar o atributo privado.



`SaldoEstoque` mantém a quantidade **privada e sem *setter***: o estado só muda por `adicionar` e `retirar`, que validam e preservam o saldo quando falham. `PedidoCompra` controla suas transições (`confirmar`, `cancelar`, `atualizarRecebimento`).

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

---

## 15. Programação orientada a objetos — herança e polimorfismo

A classe abstrata `Relatorio` define `preparar(filtro)`. Quatro especializações montam consultas distintas: `RelatorioEstoqueMinimo`, `RelatorioSaidasPeriodo`, `RelatorioProdutosFornecedores` e `RelatorioConsumoCategoria`. O `RelatorioService` recebe a lista de `Relatorio` e usa **só o contrato comum** para exibir e exportar, sem conhecer cada tipo.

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

Também usados: enumerações com comportamento (`TipoCadastro`, `PedidoCompra.Status`), *records* imutáveis e injeção de dependências.

**Onde o polimorfismo acontece.** O serviço seleciona a implementação pelo código e chama o contrato de `Relatorio`. Cada implementação prepara seu próprio SQL. A paginação e a exportação ficam no serviço.

```mermaid
classDiagram
    class Relatorio {
        <<abstract>>
        +preparar(filtro) ConsultaRelatorio
    }
    Relatorio <|-- RelatorioEstoqueMinimo
    Relatorio <|-- RelatorioSaidasPeriodo
    Relatorio <|-- RelatorioProdutosFornecedores
    Relatorio <|-- RelatorioConsumoCategoria
    RelatorioService ..> Relatorio : usa o contrato
```

```java
var r = encontrar(codigo);
var consulta = r.preparar(filtro);
```

[RelatorioService.java](src/main/java/br/edu/unoesc/pince/relatorio/RelatorioService.java) · [RelatorioEstoqueMinimo.java](src/main/java/br/edu/unoesc/pince/relatorio/RelatorioEstoqueMinimo.java)

---

## 16. JavaDoc e convenções Java

- Classes, construtores e métodos públicos documentados, com `@param`, `@return` e `@throws`.
- Conferência com `javadoc -Xdoclint:all -protected`: nenhum elemento público sem comentário.
- Convenções: pacotes em minúsculas por responsabilidade, classes em `UpperCamelCase`, métodos e atributos em `lowerCamelCase`, constantes em `MAIUSCULAS`.

```bash
./mvnw javadoc:javadoc
# resultado em target/reports/apidocs/index.html
```

O JavaDoc de `PedidoCompra.confirmar()` registra quando a confirmação é recusada. O método só muda o estado depois de verificar se o pedido está aberto e tem itens.

```java
/**
 * Libera um pedido aberto para recebimento.
 *
 * @throws RegraNegocioException se o pedido não estiver aberto ou não tiver itens
 */
public void confirmar() {
  if (status != Status.ABERTO || itens.isEmpty())
    throw new RegraNegocioException("Somente pedido aberto com itens pode ser confirmado.");
  status = Status.PENDENTE;
}
```

[PedidoCompra.java](src/main/java/br/edu/unoesc/pince/dominio/PedidoCompra.java)

---

## 17. Persistência e transações

- PostgreSQL, com a estrutura criada e evoluída pelo **Flyway** (migrações V1 a V6).
- Operações de saldo em **uma transação**: o Java valida e chama `registrar_entrada` ou `registrar_saida`, que revalidam sob bloqueio de linhas.
- Valores com `BigDecimal` em Java e `NUMERIC` no banco.

**Do Java ao PostgreSQL.** Na saída, o serviço chama a procedure com parâmetros JDBC na mesma transação. O responsável vem da sessão autenticada.

```java
jdbc.update("CALL registrar_saida(?,?,?,?,?)", lote, usuario.id(), setor, quantidade, chave);
```

[EstoqueService.java](src/main/java/br/edu/unoesc/pince/estoque/EstoqueService.java) · [Procedure na seção 41](#41-stored-procedures--registrar_saida)

---

## 18. Recursos adicionais

- **Exportação CSV** dos relatórios (UTF-8, até 10.000 linhas, protegida contra fórmulas de planilha).
- **Preferências** por usuário: tema claro/escuro, densidade da tabela e nome da organização.
- **Recebimento parcial** de pedidos, preservando a quantidade pendente.
- **Auditoria** de status dos pedidos e do custo inicial dos lotes.
- **Idempotência** das movimentações por chave de operação.
- Perfil de **demonstração** e imagem **Docker**.

---

## 19. Tela — acesso ao sistema

[Ver captura: Acesso ao sistema](docs/sistema/imagens/login.png)

Tela única de login; as permissões dependem da conta.

---

## 20. Tela — página inicial

[Ver captura: Página inicial](docs/sistema/imagens/inicio.png)

Busca de produtos por nome ou código de barras e atalhos.

---

## 21. Tela — cadastro de produtos

[Ver captura: Cadastro de produtos](docs/sistema/imagens/produtos.png)

---

## 22. Tela — entrada e saída de materiais

![Entrada e saída de materiais](docs/sistema/imagens/estoque.png)

A saída usa o custo médio do lote; saldo e validade são revalidados antes de gravar.

---

## 23. Tela — histórico de movimentações

![Histórico de movimentações](docs/sistema/imagens/historico.png)

Filtros e paginação.

---

## 24. Tela — pedidos de compra

[Ver captura: Pedidos de compra](docs/sistema/imagens/pedidos.png)

Itens, confirmação, recebimento e auditoria de status.

---

## 25. Tela — relatórios

![Relatórios](docs/sistema/imagens/relatorios.png)

Filtros, paginação e exportação CSV.

*Capturas feitas com dados fictícios em base isolada.*

---

## 26. Banco de dados — modelo relacional

24 tabelas. A descrição de cada coluna está no dicionário de dados, nas próximas seções.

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

---

## 27. Banco de dados — normalização

- **1FN:** um valor por coluna. Telefones, e-mails e endereços do fornecedor ficam em tabelas próprias.
- **2FN:** em `produto_fornecedor`, o preço de aquisição depende de produto **e** fornecedor.
- **3FN:** produto referencia categoria, unidade e localização; endereço referencia CEP, bairro, cidade e estado. Alterar um nome exige atualizar um único registro.
- **Redundâncias deliberadas:** `produto.estoque_atual`, `lote.quantidade`, `lote.custo_medio` e `itempedido.quantidade_recebida` são atualizados pelas procedures, na mesma transação da movimentação, que também conferem a consistência entre o saldo do produto e a soma dos lotes.
- `saldo_inicial_migracao` é uma fotografia do saldo anterior à migração e não representa o saldo atual.

---

## 28. Dicionário de dados — cadastros de apoio

Legenda: `?` aceita NULL · **PK** chave primária · **FK→** chave estrangeira · **UQ** único.

| Tabela | Finalidade | Colunas |
|---|---|---|
| `categoria` | Categorias de produtos | `id` int **PK** · `nome` varchar(60) **UQ** · `descricao` varchar(255)? |
| `unidade_medida` | Unidades de medida (sigla e nome) | `id` int **PK** · `sigla` varchar(10) **UQ** · `nome` varchar(50) |
| `localizacao` | Posição física: galpão, corredor, prateleira | `id` int **PK** · `galpao` varchar(50) · `corredor` varchar(30) · `prateleira` varchar(30) · `posicao` varchar(30) |
| `setor` | Setores de destino das saídas | `id` int **PK** · `nome` varchar(100) **UQ** · `centro_custo` varchar(10) **UQ** |
| `usuario` | Contas de acesso, perfil e situação | `id` int **PK** · `nome` varchar(60) · `senha` varchar(255) · `login` varchar(60) **UQ** · `ativo` boolean · `nivel_acesso` varchar(20) |
| `preferencia_usuario` | Tema e densidade escolhidos por usuário | `id_usuario` int **PK** **FK→**usuario · `tema` varchar(10) · `densidade` varchar(12) |
| `configuracao_sistema` | Nome da organização (linha única) | `id` smallint **PK** · `nome_organizacao` varchar(80) |

---

## 29. Dicionário de dados — fornecedores e endereços

| Tabela | Finalidade | Colunas |
|---|---|---|
| `fornecedor` | Fornecedores (CNPJ único) | `id` int **PK** · `cnpj` varchar(14) **UQ** · `nome` varchar(100) · `descricao` varchar(500) |
| `telefone_fornecedor` | Telefones do fornecedor | `id` int **PK** · `tipo` varchar(20) · `numero` varchar(20) · `id_fornecedor` int **FK→**fornecedor |
| `email_fornecedor` | E-mails do fornecedor | `id_fornecedor` int **FK→**fornecedor · `id` int **PK** · `email` varchar(100) |
| `endereco_fornecedor` | Endereços do fornecedor | `id` int **PK** · `numero` varchar(20)? · `complemento` varchar(50)? · `codigo_cep` char(8) **FK→**cep · `id_fornecedor` int **FK→**fornecedor |
| `estado` | Estados | `id` int **PK** · `nome` varchar(50) · `sigla` char(2) **UQ** |
| `cidade` | Cidades de um estado | `id` int **PK** · `nome` varchar(100) · `id_estado` int **FK→**estado |
| `bairro` | Bairros de uma cidade | `id` int **PK** · `nome` varchar(100) · `id_cidade` int **FK→**cidade |
| `cep` | CEPs de um bairro | `codigo_cep` char(8) **PK** · `logradouro` varchar(120) · `id_bairro` int **FK→**bairro |

---

## 30. Dicionário de dados — produtos e estoque

| Tabela | Finalidade | Colunas |
|---|---|---|
| `produto` | Produtos, saldo atual e estoque mínimo | `id` int **PK** · `nome` varchar(100) · `descricao` varchar(255) · `codigo_barras` varchar(50) **UQ** · `estoque_atual` numeric(14,3) · `estoque_minimo` numeric(14,3) · `id_categoria` int **FK→**categoria · `id_unidade_medida` int **FK→**unidade_medida · `id_localizacao` int **FK→**localizacao |
| `produto_fornecedor` | Vínculo N:N produto e fornecedor, com preço | `id_produto` int **PK** **FK→**produto · `id_fornecedor` int **PK** **FK→**fornecedor · `preco_unitario_aquisicao` numeric(10,2) · `codigo_referencia_fornecedor` varchar(50) |
| `lote` | Lotes: validade, saldo e custo médio | `id` int **PK** · `numero_lote` varchar(50) · `data_de_vencimento` date? · `quantidade` numeric(14,3) · `data_fabricacao` date? · `id_localizacao` int **FK→**localizacao · `id_produto` int **FK→**produto · `custo_medio` numeric(14,6)? |
| `movimentacao` | Entradas e saídas (histórico imutável) | `id` int **PK** · `data_movimentacao` timestamp · `quantidade` numeric(14,3) · `tipo` char(1) · `id_lote` int **FK→**lote · `id_usuario` int **FK→**usuario · `id_setor` int **FK→**setor · `valor_unitario_movimentado` numeric(10,2) · `chave_operacao` uuid? **UQ** · `id_item_pedido` int? **FK→**itempedido |

---

## 31. Dicionário de dados — compras e auditoria

| Tabela | Finalidade | Colunas |
|---|---|---|
| `pedido` | Pedidos de compra e seu estado | `id` int **PK** · `data_pedido` timestamp · `status` varchar(20) · `id_fornecedor` int **FK→**fornecedor · `legado` boolean |
| `itempedido` | Itens do pedido e quantidade recebida | `id` int **PK** · `quantidade` numeric(14,3) · `preco_unitario` numeric(10,2) · `id_pedido` int **FK→**pedido · `id_produto` int **FK→**produto · `quantidade_recebida` numeric(14,3) |
| `auditoria_pedido` | Histórico imutável das mudanças de estado | `id` bigint **PK** · `id_pedido` int **FK→**pedido · `id_usuario` int **FK→**usuario · `instante` timestamptz · `estado_anterior` varchar(20)? · `estado_novo` varchar(20) |
| `auditoria_custo_inicial` | Custo inicial definido por lote (imutável) | `id` bigint **PK** · `id_lote` int **FK→**lote **UQ** · `id_usuario` int **FK→**usuario · `custo` numeric(14,6) · `instante` timestamptz |
| `saldo_inicial_migracao` | Fotografia do saldo anterior à migração | `id_lote` int **PK** · `quantidade` numeric(14,3)? · `custo_medio` numeric(14,6)? · `instante` timestamptz? |

[Dicionário de dados completo](docs/banco-de-dados/dicionario-atual.md).

---

## 32. Scripts de criação — migrações Flyway

| O professor pede | Onde demonstrar |
|---|---|
| Modelo lógico normalizado e dicionário | Seções 26–31. Explique por que contatos ficam separados e por que o preço depende do par produto–fornecedor. |
| Criação de tabelas, constraints, índices e views | Seções 32–37. Mostre a V1, um índice parcial da V5 e uma view da V6. |
| Relatórios com junções e views | Seções 45–50. Escolha Saídas por período e acompanhe as junções do lote ao produto e ao setor. |
| Dois ou mais triggers e duas procedures | Seções 38–41. Mostre os triggers de proteção e auditoria e explique entrada e saída. |
| Usuários, grupos e privilégios | Seções 42–43. Compare o grupo da aplicação com o grupo de leitura de relatórios. |
| Backup e restauração | Seção 44. Mostre a conferência do dump e a evidência da restauração em base separada. |

Em instalação nova, basta uma base vazia: o Flyway aplica as migrações ao iniciar a aplicação.

| Script | Conteúdo |
|---|---|
| `sql/01_create_database.sql` | Criação do banco |
| `V1__estrutura_base.sql` | Tabelas, chaves, constraints e comentários |
| `V2__operacoes_estoque_e_auditoria.sql` | Tipos, procedures, triggers, auditoria e views de apoio |
| `V3__auditoria_custo_inicial.sql` | Proteção do histórico de custo inicial |
| `V4__configuracoes.sql` | Preferências por usuário e configuração da organização |
| `V5__indices_consultas.sql` | Índices para as consultas |
| `V6__views_relatorios.sql` | Cinco views de relatório com junções |
| `sql/08_acessos.sql` | Usuários, grupos e privilégios |

```sql
-- Cria uma base acadêmica nova; recusa se já existir, sem apagar dados.
CREATE DATABASE pince;
```

[Migrações Flyway](src/main/resources/db/migration/) · [Scripts SQL](sql/).

---

## 33. Scripts de criação — tabelas (V1)

Trecho de `produto` e `movimentacao`. A migração V2 passa as quantidades para `numeric(14,3)` e acrescenta `custo_medio`, `chave_operacao` e `id_item_pedido`.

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

---

## 34. Scripts de criação — constraints

PK, FK, `UNIQUE` (`fornecedor.cnpj`, `produto.codigo_barras`, `movimentacao.chave_operacao`), `CHECK` e `NOT NULL`.

```sql
ALTER TABLE cidade ADD CONSTRAINT cidade_fkey_estado FOREIGN KEY (id_estado) REFERENCES estado (id);
ALTER TABLE bairro ADD CONSTRAINT bairro_fkey_cidade FOREIGN KEY (id_cidade) REFERENCES cidade (id);
ALTER TABLE cep ADD CONSTRAINT cep_fkey_bairro FOREIGN KEY (id_bairro) REFERENCES bairro (id);
-- ...
ALTER TABLE produto ADD CONSTRAINT produto_saldos_check CHECK (estoque_atual >= 0 AND estoque_minimo >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_quantidade_check CHECK (quantidade >= 0);
ALTER TABLE lote ADD CONSTRAINT lote_datas_check CHECK (data_de_vencimento >= data_fabricacao);
ALTER TABLE movimentacao ADD CONSTRAINT movimentacao_quantidade_check CHECK (quantidade > 0);
ALTER TABLE pedido ADD CONSTRAINT pedido_status_check CHECK (status IN ('ABERTO', 'PENDENTE', 'PARCIAL', 'RECEBIDO', 'CANCELADO'));
ALTER TABLE usuario ADD CONSTRAINT usuario_login_check CHECK (login = lower(btrim(login)) AND length(login) > 0);
```

---

## 35. Scripts de criação — índices (V5)

```sql
CREATE INDEX idx_movimento_lote_data ON public.movimentacao(id_lote, data_movimentacao);
CREATE INDEX idx_saida_data ON public.movimentacao(data_movimentacao, id) WHERE tipo = 'S';
CREATE INDEX idx_saida_setor_data ON public.movimentacao(id_setor, data_movimentacao) WHERE tipo = 'S';
CREATE INDEX idx_telefone_fornecedor ON public.telefone_fornecedor(id_fornecedor);
CREATE INDEX idx_produto_fornecedor_inverso ON public.produto_fornecedor(id_fornecedor, id_produto);
```

Além dos índices de chaves e `UNIQUE`, a V5 confere `idx_lote_produto`, `idx_itempedido_pedido` e `idx_produto_categoria`, e interrompe a migração se a definição divergir.

---

## 36. Views dos relatórios

A migração V6 cria uma view por relatório, já com junções e nomes descritivos. A conta `pince_leitor` acessa só estas views, sem privilégio sobre as tabelas.

| View | Relatório | Tabelas unidas |
|---|---|---|
| `vw_relatorio_estoque_minimo` | Estoque abaixo do mínimo | produto, categoria, unidade_medida, localizacao |
| `vw_relatorio_saidas` | Saídas por período | movimentacao, lote, produto, categoria, unidade_medida, setor, usuario |
| `vw_relatorio_produtos_fornecedores` | Produtos e fornecedores | produto, categoria, produto_fornecedor, fornecedor, telefone_fornecedor |
| `vw_relatorio_consumo_categoria` | Consumo por categoria e unidade | agrega `vw_relatorio_saidas` |
| `vw_relatorio_pedidos` | Acompanhamento de compras | pedido, fornecedor, itempedido |

Mais quatro views de apoio da V2 (`vw_estoque_minimo`, `vw_saidas`, `vw_produtos_fornecedores`, `vw_consumo_categoria`) alimentam a aplicação.

---

## 37. Views — exemplo (relatório 1)

```sql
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
```

---

## 38. Triggers

Quatro triggers protegem o histórico e auditam estados, sem repetir a atualização de saldos feita pelas procedures.

| Trigger | Tabela e momento | Função |
|---|---|---|
| `movimento_imutavel` | `movimentacao`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir movimentações |
| `auditoria_imutavel` | `auditoria_pedido`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir a auditoria |
| `custo_inicial_imutavel` | `auditoria_custo_inicial`, antes de `UPDATE`/`DELETE` | Impede alterar ou excluir a auditoria de custo |
| `pedido_auditoria` | `pedido`, depois de `INSERT` ou `UPDATE` do status | Exige responsável ativo, valida a transição e grava a auditoria |

---

## 39. Triggers — código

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

---

## 40. Stored procedures

`registrar_entrada` e `registrar_saida` executam a regra central do estoque de forma atômica. Ambas:

1. tratam reenvios pela `chave_operacao` (trava consultiva), sem duplicar o lançamento;
2. verificam usuário ativo e setor existente;
3. bloqueiam produto e lote (`FOR UPDATE`);
4. conferem o saldo do produto contra a soma dos lotes;
5. atualizam lote e produto e inserem a movimentação, **na mesma transação**.

A entrada recalcula o custo médio e atualiza o item do pedido. A saída recusa saldo insuficiente, lote vencido e lote sem custo inicial. O Java as chama com `CALL registrar_saida(?,?,?,?,?)` e `CALL registrar_entrada(?,?,?,?,?,?,?)`.

---

## 41. Stored procedures — registrar_saida

Use a saída para mostrar a persistência transacional. A procedure atualiza os saldos e registra o movimento na mesma transação. O trigger atua sobre tentativas posteriores de alterar ou excluir o histórico.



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

---

## 42. Usuários, grupos e privilégios

| Papel | Tipo | Privilégios |
|---|---|---|
| `pince_execucao` | Grupo | `SELECT/INSERT/UPDATE/DELETE` nos cadastros; só `SELECT` e `INSERT` em movimentações e auditorias; `EXECUTE` nas procedures; `SELECT` nas views |
| `pince_relatorios` | Grupo | Somente `SELECT` nas views |
| `pince_app` | Usuário | Membro de `pince_execucao`; usado pela aplicação |
| `pince_leitor` | Usuário | Membro de `pince_relatorios`; consulta de relatórios |

Nenhum papel é superusuário e o grupo `PUBLIC` perde os privilégios do schema. `pince_app` não cria tabelas nem apaga movimentações; `pince_leitor` não lê a tabela de usuários. As migrações usam uma conexão administrativa separada da aplicação.

---

## 43. Usuários, grupos e privilégios — script

```sql
GRANT pince_execucao TO pince_app;
GRANT pince_relatorios TO pince_leitor;

REVOKE CREATE ON SCHEMA public FROM PUBLIC;
GRANT USAGE ON SCHEMA public TO pince_execucao, pince_relatorios;
REVOKE ALL ON ALL TABLES IN SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM PUBLIC;
REVOKE EXECUTE ON ALL ROUTINES IN SCHEMA public FROM PUBLIC;

-- ...
GRANT SELECT, UPDATE ON public.configuracao_sistema TO pince_execucao;
GRANT SELECT, INSERT ON public.movimentacao, public.auditoria_pedido,
  public.auditoria_custo_inicial TO pince_execucao;
GRANT SELECT ON public.saldo_inicial_migracao TO pince_execucao;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO pince_execucao;

GRANT SELECT ON public.vw_estoque_minimo, public.vw_saidas,
  public.vw_produtos_fornecedores, public.vw_consumo_categoria
TO pince_execucao, pince_relatorios;
```

[Script completo de acessos](sql/08_acessos.sql).

---

## 44. Backup e restauração

| Item | Configuração |
|---|---|
| Escopo | Schema `public` (tabelas, views, procedures, triggers, índices e histórico do Flyway) |
| Tipo | Backup lógico com `pg_dump --format=custom --no-owner --no-acl` |
| Frequência | Diária às 20h e antes de cada migração ou carga de dados |
| Destino | Pasta local protegida (ignorada pelo Git) e segunda cópia semanal externa |
| Integridade | `pg_restore --list` após o dump e SHA256 em arquivo separado |
| Retenção | 7 diários e 4 semanais |
| RPO / RTO | 24 horas / 1 hora |
| Restauração | Sempre em base nova `pince_restore_*`; ensaio mensal e após cada migração |

```bash
# Backup e restauração (macOS/Linux, banco compartilhado)
scripts/backup-supabase.sh
PINCE_RESTORE_DESCARTAR=1 scripts/restaurar-supabase.sh .local-backups/supabase/ARQUIVO.dump

# Agendamento diário (crontab -e)
0 20 * * * cd /caminho/para/pince && scripts/backup-supabase.sh >> .local-backups/supabase/backup.log 2>&1
```

No Windows: `scripts/backup.ps1`, `scripts/restaurar-backup.ps1` e `scripts/agendar-backup.ps1`.

**Demonstração integrada.** Registre uma saída de um lote válido e compare o saldo antes e depois. Mostre na seção 41 onde a procedure atualiza produto e lote e grava a movimentação. Na seção 39, aponte o trigger que protege o histórico. Na seção 47, mostre como o SELECT recupera o produto, o setor e o responsável. Feche explicando quais views o leitor pode consultar e por que a restauração é ensaiada em outra base.

[Evidências de privilégios](docs/banco-de-dados/evidencias-acessos.md) · [Ensaio de restauração](docs/banco-de-dados/backup-restore.md)

---

## 45. Relatórios — visão geral

Quatro relatórios na interface e um quinto como view, todos com junções e views.

| Relatório | Pergunta respondida |
|---|---|
| 1. Estoque mínimo | Quais produtos precisam de reposição? |
| 2. Saídas por período | Que materiais saíram, quando e para qual setor? |
| 3. Produtos e fornecedores | Quem fornece cada produto e a que preço? |
| 4. Consumo por categoria | Quanto cada categoria consumiu, sem somar unidades incompatíveis? |
| 5. Pedidos de compra | Qual o total e o percentual recebido de cada pedido? |

A seção 47 mostra o SELECT de saídas por período. Os demais SELECTs e as consultas sobre as views da V6 estão no [script de relatórios](sql/07_relatorios_atuais.sql).

---

## 46. Relatório 1 — estoque abaixo do mínimo

Sobre a view V6:

[Consulta completa](sql/07_relatorios_atuais.sql)

---

## 47. Relatório 2 — saídas por período

```sql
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
```

Sobre a view V6, por período e por setor:

```sql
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
```

---

## 48. Relatório 3 — produtos e fornecedores

Sobre a view V6, destacando o menor preço de cada produto:

[Consulta completa](sql/07_relatorios_atuais.sql)

---

## 49. Relatório 4 — consumo por categoria e unidade

Sobre a view V6:

[Consulta completa](sql/07_relatorios_atuais.sql)

---

## 50. Relatório 5 — pedidos de compra

[Consulta completa](sql/07_relatorios_atuais.sql)

---

## 51. UML — casos de uso

![Diagrama de casos de uso](docs/diagramas/png/casos-de-uso.png)

Operador e gestor herdam os casos comuns de usuário; o administrador reúne as permissões dos dois.

---

## 52. UML — sequência: registrar saída

![Sequência: registrar saída](docs/diagramas/png/sequencia-registrar-saida.png)

O Java valida antes para informar o erro; a procedure `registrar_saida` revalida sob bloqueio.

---

## 53. UML — sequência: receber pedido

[Abrir diagrama: Sequência: receber pedido]](docs/diagramas/png/sequencia-receber-pedido.png)

Um reenvio com a mesma chave não duplica a entrada nem altera o status.

---

## 54. UML — sequência: relatório e CSV

[Abrir diagrama: Sequência: relatório]](docs/diagramas/png/sequencia-relatorio.png)

---

## 55. UML — atividades: registrar movimentação

[Abrir diagrama: Atividades: registrar movimentação]](docs/diagramas/png/atividades-registrar-movimentacao.png)

Raias: Operador, Sistema e Banco de dados.

---

## 56. UML — atividades: pedido de compra

[Abrir diagrama: Atividades: pedido de compra]](docs/diagramas/png/atividades-pedido-compra.png)

---

## 57. UML — estados do pedido de compra

[Abrir diagrama: Estados do pedido de compra]](docs/diagramas/png/estados-pedido-compra.png)

`ABERTO`, `PENDENTE`, `PARCIAL`, `RECEBIDO` e `CANCELADO`. Itens só são editáveis em `ABERTO`; cada mudança de estado é auditada pelo trigger `pedido_auditoria`.

---

## 58. UML — classes

[Abrir diagrama: Diagrama de classes]](docs/diagramas/png/classes.png)

Recorte das classes de domínio, serviços e relatórios. `Relatorio` é abstrata e suas quatro especializações são usadas pelo `RelatorioService` pelo contrato comum.

---

## 59. Resultados — testes automatizados

**53 testes, 53 aprovados, 0 falhas e 0 erros** (`mvn verify`, em PostgreSQL 18.3 temporário).

| Grupo | Testes |
|---|---|
| Fluxos de estoque, compras, relatórios e banco | 18 |
| Autenticação, perfis e configurações | 18 |
| Regras de domínio | 10 |
| Perfil de demonstração | 4 |
| Perfil de produção e inicialização | 3 |

Cobrem estoque, idempotência, recebimento parcial, concorrência, autenticação, CSRF, permissões por perfil, relatórios, views, procedures e configurações. Verificam cenários definidos; não substituem teste de carga nem homologação com o cliente.

---

## 61. Como executar

1. JDK 21 e PostgreSQL; base vazia chamada `pince`.
2. Conexão em `application-local.properties` (ignorado pelo Git) ou variáveis de ambiente.
3. Primeiro administrador pelas variáveis `PINCE_ADMIN_LOGIN` e `PINCE_ADMIN_SENHA`.

```bash
./mvnw spring-boot:run        # Linux/macOS
.\mvnw.cmd spring-boot:run    # Windows
```

A aplicação abre em <http://localhost:8080> com login obrigatório.

Testes sem banco: `./mvnw -Dtest=DominioTest,ProducaoConfigTest test`. A suíte completa exige uma base descartável. Mais detalhes em [docs/guias/execucao.md](docs/guias/execucao.md).

---

## 62. Referências

ANDERSON, David J. **Kanban**: successful evolutionary change for your technology business. Sequim: Blue Hole Press, 2010.

ELMASRI, Ramez; NAVATHE, Shamkant B. **Sistemas de banco de dados**. 7. ed. São Paulo: Pearson, 2018.

FOWLER, Martin. **UML essencial**: um breve guia para a linguagem-padrão de modelagem de objetos. 3. ed. Porto Alegre: Bookman, 2005.

SOMMERVILLE, Ian. **Engenharia de software**. 10. ed. São Paulo: Pearson, 2018.

ALVES, Roberson Junior Fernandes. **bd2-exemplo-hotel**: exemplo de trabalho final de Banco de Dados II (Hotel Paraíso). GitHub, [s. d.]. Disponível em: https://github.com/robersonjfa/bd2-exemplo-hotel. Acesso em: 1 dez. 2026.
