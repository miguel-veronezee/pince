# Modelos de software (UML)

Diagramas UML do PINCE em linguagem fácil de ler: todos os passos, participantes e fluxos do sistema, descritos em português claro no lugar de SQL e assinaturas de métodos. Entre parênteses aparece o nome real da classe. Cada um tem a fonte editável (`.puml`), a imagem `.svg` e um PNG em alta resolução em [png/](png/).

As versões técnicas, com SQL, parâmetros e nomes de procedures, estão em [detalhados/](detalhados/) e explicadas em [diagramas da implementação](implementacao.md).

| Tipo UML (ES I) | Diagrama | Versão técnica |
|---|---|---|
| 1. Casos de uso | [casos-de-uso.svg](casos-de-uso.svg) | [detalhados/casos-de-uso.svg](detalhados/casos-de-uso.svg) |
| 2. Sequência | [Registrar saída](sequencia-registrar-saida.svg), [Receber pedido](sequencia-receber-pedido.svg), [Relatório](sequencia-relatorio.svg) | `detalhados/sequencia-*.svg` |
| 3. Atividades | [Movimentação de estoque](atividades-registrar-movimentacao.svg), [Pedido de compra](atividades-pedido-compra.svg) | `detalhados/atividades-*.svg` |
| 4. Estados | [Pedido de compra](estados-pedido-compra.svg) | [detalhados/estados-pedido-compra.svg](detalhados/estados-pedido-compra.svg) |
| 5. Classes | [classes.svg](classes.svg) | [detalhados/classes.svg](detalhados/classes.svg) |
| Complementar | [Arquitetura](componentes.svg) | [detalhados/componentes.svg](detalhados/componentes.svg) |

## 1. Casos de uso

![Casos de uso](casos-de-uso.svg)

Operador e Gestor herdam os casos de Usuário; Administrador herda os de Operador e Gestor. "Exportar relatório" estende "Consultar relatórios"; "Receber pedido" estende "Gerenciar pedidos" e inclui "Registrar entrada".

## 2. Sequência

![Registrar saída](sequencia-registrar-saida.svg)

![Receber pedido](sequencia-receber-pedido.svg)

![Consultar relatório](sequencia-relatorio.svg)

## 3. Atividades

![Movimentação de estoque](atividades-registrar-movimentacao.svg)

![Pedido de compra](atividades-pedido-compra.svg)

## 4. Estados

![Estados do pedido de compra](estados-pedido-compra.svg)

## 5. Classes

![Classes](classes.svg)

`PedidoCompra` e `SaldoEstoque` encapsulam as regras (atributos privados, alterados só por métodos). `Relatorio` é abstrata e suas quatro subclasses mostram herança e polimorfismo.

## Arquitetura

![Arquitetura](componentes.svg)

## Como regenerar

Com PlantUML e Graphviz instalados, em `docs/diagramas` (e o mesmo dentro de `detalhados`):

```
plantuml -tsvg *.puml
plantuml -DPLANTUML_LIMIT_SIZE=20000 -tpng -o png *.puml
```

`_estilo.iuml` define cores, fundo branco e resolução (dpi 220).
