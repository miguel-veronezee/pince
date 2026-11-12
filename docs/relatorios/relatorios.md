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
