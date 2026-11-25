# Relatórios da aplicação

Disponíveis para gestor e administrador, com páginas de 20 registros e exportação CSV de até 10.000 linhas.

| Relatório | Conteúdo e filtros | Ordenação |
|---|---|---|
| Estoque abaixo do mínimo | Nome, categoria, localização padrão, saldo e mínimo; filtro de produto | Categoria, nome e ID |
| Saídas por período | Produto, categoria, responsável, quantidade, data, setor e valor total; filtros de período, produto e setor | Data e ID decrescentes |
| Produtos e fornecedores | Nome, categoria, fornecedor, telefones e preço; filtro de produto | Categoria, nome e IDs |
| Consumo por categoria e unidade | Produtos distintos, movimentos, quantidade e valor total; filtros de período, produto e setor | Valor decrescente, categoria e unidade |

Sem período, saídas e consumo consideram todo o histórico. A data final inclui todo o dia. Categorias com unidades distintas não têm suas quantidades somadas numa única linha. Produtos sem vínculo de fornecimento não aparecem no catálogo de fornecedores.

O CSV respeita os filtros e permissões da consulta, usa UTF-8 com BOM, separador ponto e vírgula e aspas escapadas. Valores que poderiam ser interpretados como fórmulas são neutralizados. Restrinja os filtros se o limite de exportação for excedido.

As consultas de sql/05_consultas.sql são exemplos acadêmicos anteriores e podem usar mês corrente como período fixo.

## Views e índices (etapa 5)

As consultas atuais estão em `sql/07_relatorios_atuais.sql`. Estoque mínimo usa
`vw_estoque_minimo`; fornecimento usa `vw_produtos_fornecedores`; saídas e consumo
usam `vw_saidas`. O consumo aplica os filtros antes da agregação, mantendo categoria
e unidade separadas. A view agregada `vw_consumo_categoria` não contém todos os
campos necessários aos filtros de período, produto e setor.

A migração V5 adiciona índices por lote/data, saídas por data e setor/data,
telefone/fornecedor e fornecedor/produto. Para lote/produto, item/pedido e
produto/categoria, confere a definição dos índices legados antes de reutilizá-los;
se ausentes, cria-os. Uma definição divergente interrompe a migração.
Não foram removidos índices antigos nem demonstrado ganho de desempenho com carga representativa.
