# Modelos de software (UML)

Diagramas UML do PINCE em linguagem fácil de ler: todos os passos, participantes e fluxos do sistema, descritos em português claro no lugar de SQL e assinaturas de métodos. Entre parênteses aparece o nome real da classe. Cada um tem a fonte editável (`.puml`), a imagem `.svg` e um PNG em alta resolução em [png/](png/).

A relação entre os modelos e as regras reais está em [diagramas da implementação](implementacao.md). Não há uma segunda pasta de versões técnicas.

| Tipo UML (ES I) | Fontes e imagens |
|---|---|
| Casos de uso | [Fonte](casos-de-uso.puml), [SVG](casos-de-uso.svg) |
| Sequência | [Saída](sequencia-registrar-saida.puml), [Recebimento](sequencia-receber-pedido.puml), [Relatório](sequencia-relatorio.puml) |
| Atividades | [Movimentação](atividades-registrar-movimentacao.puml), [Compra](atividades-pedido-compra.puml) |
| Estados | [Pedido](estados-pedido-compra.puml) |
| Classes | [Fonte](classes.puml), [SVG](classes.svg) |
| Arquitetura | [Fonte](componentes.puml), [SVG](componentes.svg) |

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

Com PlantUML e Graphviz instalados, em `docs/diagramas`:

```
plantuml -tsvg *.puml
plantuml -DPLANTUML_LIMIT_SIZE=20000 -tpng -o png *.puml
```

`_estilo.iuml` define cores, fundo branco e resolução (dpi 220).
