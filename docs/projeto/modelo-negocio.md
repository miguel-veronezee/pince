# Modelo de negócio

O PINCE apoia o controle de materiais de um almoxarifado: identificar produtos, conhecer saldo e localização, registrar entradas e saídas para setores e acompanhar compras. Os relatórios ajudam a identificar necessidade de reposição e consumo. Não há mensuração documentada de redução de custos ou desperdícios.

## Participantes

| Perfil | Responsabilidades implementadas |
|---|---|
| Administrador | Gerenciar usuários, cadastros de apoio e custo inicial; executar também as operações dos demais perfis |
| Operador | Manter produtos, fornecedores, contatos, endereços, vínculos e lotes; registrar movimentações |
| Gestor | Gerenciar pedidos, recebimentos, auditoria de status e relatórios |
| Todos os usuários ativos | Consultar estoque, disponibilidade e histórico; alterar a própria senha e encerrar a sessão |

## Fluxo operacional

1. Cadastrar dados de apoio, produtos, fornecedores, vínculos de fornecimento e lotes.
2. Registrar entrada direta ou criar um pedido ABERTO com pelo menos um item vinculado ao fornecedor.
3. Confirmar o pedido para PENDENTE e receber seus itens, parcialmente ou integralmente.
4. Atualizar saldos de produto e lote na mesma transação da movimentação.
5. Registrar saída para um setor, identificando o usuário responsável e utilizando o custo médio do lote.
6. Consultar histórico e relatórios de estoque mínimo, saídas, fornecimento e consumo.

## Regras principais

- Quantidades movimentadas devem ser positivas, com até três casas decimais. Valores monetários informados não podem ser negativos.
- Saídas exigem saldo suficiente, custo conhecido e lote não vencido.
- Uma chave UUID identifica a operação: reenvio com dados iguais retorna a operação já registrada; dados diferentes são recusados.
- Pedidos só permitem edição de itens em ABERTO. PARCIAL e RECEBIDO decorrem das quantidades recebidas; pedido com recebimento não pode ser cancelado.
- Movimentações e auditorias não permitem edição ou exclusão pelos fluxos previstos. Pedidos legados permanecem para consulta até reconciliação.
- Saldo mínimo sinaliza reposição; não cria automaticamente pedido de compra.
- A localização do produto é a referência padrão; cada lote possui sua própria localização física.

## Limites do escopo

Não há fluxo documentado de venda, faturamento, devolução, transferência entre lotes ou cancelamento de saldo de pedido parcialmente recebido. Os scripts de privilégios SQL e de backup estão implementados. A [conferência de entrega](../entrega/conferencia-requisitos.md) distingue a implementação das evidências operacionais ainda necessárias.
