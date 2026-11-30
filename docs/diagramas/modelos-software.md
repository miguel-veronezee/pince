# Modelos de software (UML)

Diagramas UML do PINCE gerados a partir do código Java e das migrações Flyway V1–V5. Cada diagrama tem a fonte editável em PlantUML (`.puml`), a imagem vetorial (`.svg`) e uma versão PNG em [png/](png/) para Word ou slides. Como regenerar: veja [o final desta página](#como-regenerar).

| Tipo UML (ES I) | Diagrama | Fonte |
|---|---|---|
| 1. Casos de uso | [casos-de-uso.svg](casos-de-uso.svg) e visão por perfil [casos-de-uso-perfis.svg](casos-de-uso-perfis.svg) | [casos-de-uso.puml](casos-de-uso.puml) |
| 2. Sequência | [Registrar saída](sequencia-registrar-saida.svg), [Receber pedido](sequencia-receber-pedido.svg), [Relatórios](sequencia-relatorio.svg) | `sequencia-*.puml` |
| 3. Atividades | [Registrar movimentação](atividades-registrar-movimentacao.svg), [Pedido de compra](atividades-pedido-compra.svg) | `atividades-*.puml` |
| 4. Estados | [PedidoCompra](estados-pedido-compra.svg) | [estados-pedido-compra.puml](estados-pedido-compra.puml) |
| 5. Classes | [Domínio, relatórios e serviços](classes.svg) | [classes.puml](classes.puml) |
| Complementar | [Arquitetura (componentes)](componentes.svg) | [componentes.puml](componentes.puml) |

Explicações de cada modelo: [diagramas da implementação](implementacao.md). Modelo relacional: [banco de dados](../banco-de-dados/diagrama.md).

## 1. Casos de uso

![Casos de uso](casos-de-uso.svg)

Administrador herda as operações de Operador e Gestor, além de gerenciar contas, cadastros de apoio, custo inicial e organização. Operador e Gestor não herdam permissões entre si. Todos herdam Usuário. Autenticação é precondição dos casos protegidos. UC15 Exportar estende UC11 quando o gestor solicita o CSV; UC19 Receber pedido estende UC10 e inclui UC08 Registrar entrada.

UC18 (preferências pessoais), UC19 (receber pedido) e UC20 (configurar organização) foram acrescentados porque já estão implementados (`ConfiguracaoController`, `CompraController.receber`) e não constavam do diagrama anterior.

## 2. Sequência

![Sequência: registrar saída](sequencia-registrar-saida.svg)

![Sequência: receber pedido](sequencia-receber-pedido.svg)

![Sequência: relatórios](sequencia-relatorio.svg)

## 3. Atividades

Diagramas de atividades UML com partições (raias) por responsável, nós de decisão/junção, fork/join e nós finais.

![Atividades: registrar movimentação](atividades-registrar-movimentacao.svg)

![Atividades: pedido de compra](atividades-pedido-compra.svg)

## 4. Estados

![Estados de PedidoCompra](estados-pedido-compra.svg)

## 5. Classes

![Classes](classes.svg)

## Complementar: arquitetura

![Componentes](componentes.svg)

## Como regenerar

Com PlantUML e Graphviz instalados, na pasta `docs/diagramas`:

```
plantuml -tsvg *.puml
plantuml -DPLANTUML_LIMIT_SIZE=20000 -tpng -o png *.puml
node gerar-casos-de-uso.cjs
```

`_estilo.iuml` guarda as cores comuns, o fundo branco e a resolução (dpi 220) e é incluído por todos os diagramas. Também é possível colar o conteúdo de um `.puml` em https://www.plantuml.com/plantuml (substituindo a linha `!include _estilo.iuml` pelo conteúdo do arquivo).
