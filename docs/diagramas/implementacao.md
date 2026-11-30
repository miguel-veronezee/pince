# Diagramas da implementação

Versão detalhada, com nomes reais de classes, métodos e procedures. As versões simplificadas, para apresentação, estão em [modelos de software](modelos-software.md).

Estes modelos representam o código Java e as migrações Flyway V1–V5. As fontes estão em PlantUML (`.puml`) nesta pasta; o índice fica em [modelos de software](modelos-software.md).

## Arquitetura

![Arquitetura](detalhados/componentes.svg)

A persistência usa JDBC; não há entidades JPA mapeando as tabelas. Administrador pode executar todas as operações. Operador mantém fornecedores, produtos, vínculos e estoque. Gestor mantém compras e relatórios. Todos consultam estoque e histórico, alteram a própria senha e as preferências pessoais.

## Casos de uso

![Casos de uso](detalhados/casos-de-uso.svg)

Visão agrupada por perfil: [casos-de-uso-perfis.svg](casos-de-uso-perfis.svg).

## Sequência de saída (UC09)

![Sequência de saída](detalhados/sequencia-registrar-saida.svg)

Saídas usam o custo médio do lote, sem preço digitado. Dados divergentes no reenvio, falta de saldo, lote sem custo inicial ou lote vencido interrompem a operação. O Java valida antes para informar o erro; a procedure `registrar_saida` revalida sob bloqueio.

## Sequência de recebimento de pedido (UC19)

![Sequência de recebimento](detalhados/sequencia-receber-pedido.svg)

A ordem de bloqueios (chave da operação, pedido, item, produto e lote) é a mesma da procedure. Um reenvio com a mesma chave não duplica a entrada nem altera o status.

## Sequência de relatório (UC11 e UC15)

![Sequência de relatório](detalhados/sequencia-relatorio.svg)

CSV reaplica os filtros e recusa mais de 10.000 linhas. Período e setor aplicam-se a saídas e consumo; produto aplica-se aos quatro relatórios.

## Atividades: registrar movimentação (UC08/UC09)

![Atividades de movimentação](detalhados/atividades-registrar-movimentacao.svg)

Diagrama de atividades UML com raias Operador, Sistema (Java) e Banco de dados. As três gravações finais ocorrem em paralelo lógico dentro da mesma transação (fork/join): saldo do lote, estoque do produto e movimentação.

## Atividades: pedido de compra (UC10/UC19)

![Atividades de pedido de compra](detalhados/atividades-pedido-compra.svg)

## Estados de PedidoCompra

![Estados de PedidoCompra](detalhados/estados-pedido-compra.svg)

Itens só são editáveis em ABERTO. Receber grava entrada de estoque, quantidade recebida e status na mesma transação. Mudanças de status geram auditoria pelo trigger `pedido_auditoria`; PARCIAL → PARCIAL não gera outra auditoria de status. Pedidos legados são somente consulta. Sem quantidade recebida, `atualizarRecebimento` mantém PENDENTE.

## Classes

![Classes](detalhados/classes.svg)

`Item` e `Status` são tipos internos de `PedidoCompra`; `ConsultaRelatorio` é interno de `Relatorio`; `UsuarioAtual` é interno de `Acesso`. O construtor de PedidoCompra aceita lista vazia, mas confirmar exige itens; CompraService cria o primeiro item junto do pedido. Quantidades e valores são BigDecimal. `Relatorio` é abstrata e as quatro especializações são usadas por `RelatorioService` pelo contrato comum `preparar(filtro)` (herança e polimorfismo). O modelo é um recorte: controllers aparecem só com suas dependências. Consulte as tabelas no [modelo relacional](../banco-de-dados/diagrama.md).
