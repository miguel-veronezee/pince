# Diagramas da implementação

Estes modelos representam o Java e as migrações Flyway V1-V3.

## Arquitetura

```mermaid
flowchart LR
    Navegador --> Security[Spring Security]
    Security --> Controllers[Controllers MVC]
    Controllers --> Services[Services transacionais]
    Services --> Acesso[Conta ativa e perfil]
    Services --> Dominio[SaldoEstoque e PedidoCompra]
    Services --> JDBC[JdbcTemplate e repositories]
    JDBC --> Banco[(PostgreSQL)]
    Banco --> Procedures[Procedures e triggers]
    Controllers --> Thymeleaf[Templates Thymeleaf]
    Flyway --> Banco
```

A persistência usa JDBC; não há entidades JPA mapeando as tabelas. Administrador pode executar todas as operações. Operador mantém fornecedores, produtos, vínculos e estoque. Gestor mantém compras e relatórios. Ambos consultam estoque, histórico e alteram a própria senha.

## Sequência de saída

```mermaid
sequenceDiagram
    actor O as Operador ou administrador
    participant C as OperacaoController
    participant S as EstoqueService
    participant A as Acesso
    participant B as PostgreSQL
    O->>C: POST lote, setor, quantidade e UUID
    C->>S: movimentar(S, ...)
    Note over S,B: Transação Spring
    S->>A: exigir OPERADOR
    A-->>S: Usuário ativo autorizado
    S->>S: Validar campos e disponibilidade
    S->>B: CALL registrar_saida
    B->>B: Bloquear UUID e verificar reenvio
    alt Mesmo UUID e mesmos dados
        B-->>S: Movimento existente
    else Nova operação
        B->>B: Bloquear produto e lote
        B->>B: Validar saldo, custo e vencimento
        B->>B: Atualizar saldos e inserir movimento
        B-->>S: Operação registrada
    end
    S->>B: Consultar ID pelo UUID
    Note over S,B: Commit no sucesso; rollback em exceção
    S-->>C: ID da movimentação
    C-->>O: Resultado
```

Saídas usam o custo médio do lote, sem preço digitado. Dados divergentes no reenvio, falta de saldo ou lote vencido interrompem a operação.

## Atividade de movimentação

```mermaid
flowchart TD
    Inicio([Enviar operação]) --> Validar{Perfil e campos válidos?}
    Validar -->|Não| Erro[Informar erro]
    Validar -->|Sim| Chave[Bloquear UUID]
    Chave --> Reenvio{UUID já registrado?}
    Reenvio -->|Sim| Igual{Dados iguais?}
    Igual -->|Sim| Existente[Retornar registro existente]
    Igual -->|Não| Erro
    Reenvio -->|Não| Bloquear[Bloquear produto e lote]
    Bloquear --> Regras{Saldo, custo e validade válidos?}
    Regras -->|Não| Rollback[Rollback e mensagem]
    Regras -->|Sim| Gravar[Gravar movimento e atualizar saldos]
    Gravar --> Commit[Confirmar transação]
```

## Estados de PedidoCompra

```mermaid
stateDiagram-v2
    [*] --> ABERTO: criar com primeiro item
    ABERTO --> PENDENTE: confirmar com itens
    ABERTO --> CANCELADO: cancelar
    PENDENTE --> CANCELADO: cancelar sem recebimento
    PENDENTE --> PARCIAL: receber parte
    PENDENTE --> RECEBIDO: receber tudo
    PARCIAL --> PARCIAL: receber mais uma parte
    PARCIAL --> RECEBIDO: concluir recebimento
    RECEBIDO --> [*]
    CANCELADO --> [*]
```

Itens só são editáveis em ABERTO. Receber grava entrada de estoque, quantidade recebida e status na mesma transação. Mudanças de status geram auditoria; PARCIAL → PARCIAL não gera outra auditoria de status. Pedidos legados são somente consulta. Sem quantidade recebida, atualizarRecebimento mantém PENDENTE.

## Classes existentes

```mermaid
classDiagram
    class SaldoEstoque {
        -BigDecimal quantidade
        +adicionar(BigDecimal) void
        +retirar(BigDecimal) void
        +abaixoDoMinimo(BigDecimal) boolean
    }
    class PedidoCompra {
        -Status status
        -List itens
        +total() BigDecimal
        +confirmar() void
        +cancelar() void
        +atualizarRecebimento() void
    }
    class Item {
        +int produto
        +BigDecimal quantidade
        +BigDecimal preco
        +BigDecimal recebida
        +subtotal() BigDecimal
    }
    PedidoCompra "1" *-- "0..*" Item
    class Relatorio {
        <<abstract>>
        +preparar(FiltroRelatorio) ConsultaRelatorio
    }
    Relatorio <|-- RelatorioEstoqueMinimo
    Relatorio <|-- RelatorioSaidasPeriodo
    Relatorio <|-- RelatorioProdutosFornecedores
    Relatorio <|-- RelatorioConsumoCategoria
    RelatorioService --> Relatorio : prepara
    RelatorioService --> Pagina : gera
    RelatorioService --> ResultadoRelatorio : exporta
```

Item é um record interno. O construtor de PedidoCompra aceita lista vazia, mas confirmar exige itens; CompraService cria o primeiro item junto do pedido. Quantidades e valores são BigDecimal. Consulte as tabelas no [modelo relacional](../banco-de-dados/diagrama.md).

## Sequência de relatório

```mermaid
sequenceDiagram
    actor G as Gestor ou administrador
    participant C as RelatorioController
    participant S as RelatorioService
    participant R as Relatorio selecionado
    participant B as PostgreSQL
    G->>C: Tipo, filtros e página
    C->>C: Construir e validar FiltroRelatorio
    C->>S: gerar(codigo, filtro, pagina)
    S->>S: Verificar perfil e selecionar relatório
    S->>R: preparar(filtro)
    R-->>S: SQL parametrizado
    S->>B: COUNT e SELECT paginado
    Note over S,B: Mesma visão REPEATABLE_READ
    B-->>S: Total e registros
    S-->>C: Pagina
    C-->>G: Tabela e navegação
```

CSV reaplica os filtros e recusa mais de 10.000 linhas. Período e setor aplicam-se a saídas e consumo; produto aplica-se aos quatro relatórios.
