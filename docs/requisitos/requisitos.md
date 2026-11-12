# Requisitos do PINCE

Catálogo consolidado do README original, preservando os identificadores. Consulte os [critérios de aceite](requisitos-integrados.md) e os [diagramas atuais](../diagramas/modelos-software.md).

## Requisitos Funcionais

| ID | Descrição |
|----|-----------|
| RF01 | O sistema deve permitir cadastrar, alterar, consultar e excluir categorias de produtos |
| RF02 | O sistema deve permitir cadastrar e consultar unidades de medida |
| RF03 | O sistema deve permitir cadastrar e consultar localizações físicas do almoxarifado |
| RF04 | O sistema deve permitir cadastrar, alterar, consultar e excluir fornecedores |
| RF05 | O sistema deve permitir cadastrar múltiplos telefones e e-mails para fornecedores |
| RF06 | O sistema deve permitir cadastrar endereços de fornecedores |
| RF07 | O sistema deve permitir cadastrar, alterar, consultar e excluir produtos |
| RF08 | O sistema deve permitir associar produtos a fornecedores |
| RF09 | O sistema deve permitir cadastrar, alterar e consultar usuários |
| RF10 | O sistema deve permitir cadastrar e consultar setores |
| RF11 | O sistema deve controlar a quantidade atual em estoque |
| RF12 | O sistema deve permitir definir estoque mínimo para produtos |
| RF13 | O sistema deve gerenciar lotes de produtos |
| RF14 | O sistema deve permitir consultar a disponibilidade de produtos |
| RF15 | O sistema deve permitir consultar a localização física dos produtos |
| RF16 | O sistema deve registrar entradas de materiais |
| RF17 | O sistema deve registrar saídas de materiais |
| RF18 | O sistema deve identificar o usuário responsável pela movimentação |
| RF19 | O sistema deve registrar o setor de destino dos materiais |
| RF20 | O sistema deve registrar os valores das movimentações |
| RF21 | O sistema deve manter histórico completo das movimentações |
| RF22 | O sistema deve gerenciar pedidos de compra |
| RF23 | O sistema deve controlar o status dos pedidos |
| RF24 | O sistema deve gerenciar itens dos pedidos |
| RF25 | O sistema deve emitir relatório de estoque abaixo do mínimo |
| RF26 | O sistema deve emitir relatório de saídas por período |
| RF27 | O sistema deve emitir relatório de produtos e fornecedores |
| RF28 | O sistema deve emitir relatório de consumo por categoria |
| RF29 | O sistema deve permitir consultar o histórico de lotes |
| RF30 | O sistema deve permitir consultar produtos sem estoque |
| RF31 | Permitir autenticar por login único e senha, e encerrar a sessão. |
| RF32 | Permitir ao usuário autenticado alterar a própria senha mediante confirmação da senha atual. |
| RF33 | Permitir ao administrador ativar e desativar usuários e atribuir perfis, preservando o histórico. |
| RF34 | Validar movimentações e recusar quantidades não positivas, valores negativos e saídas sem saldo suficiente. |
| RF35 | Atualizar os saldos de produto e lote ao registrar uma movimentação, sem duplicar o lançamento. |
| RF36 | Permitir filtrar relatórios e histórico por período e campos aplicáveis, como produto, setor e tipo de movimento. |
| RF37 | Permitir exportar relatórios em CSV, respeitando filtros e permissões (recurso adicional proposto). |
| RF38 | Registrar e permitir consultar alterações de status de pedidos, com responsável, data/hora, estado anterior e novo estado. |
| RF39 | Validar as transições de status do pedido e informar quando uma alteração não for permitida. |

## Requisitos Não Funcionais

| ID | Descrição |
|----|-----------|
| RNF01 | O sistema deve exigir autenticação por usuário e senha |
| RNF02 | O sistema deve possuir níveis de acesso distintos |
| RNF03 | O sistema deve registrar o responsável por cada movimentação |
| RNF04 | O banco de dados deve garantir integridade referencial |
| RNF05 | Consultas e relatórios devem responder em tempo adequado |
| RNF06 | O sistema deve suportar acesso simultâneo de múltiplos usuários |
| RNF07 | O sistema deve garantir consistência por meio de transações |
| RNF08 | O sistema deve impedir movimentações para produtos inexistentes |
| RNF09 | O sistema deve impedir lotes associados a produtos inexistentes |
| RNF10 | O sistema deve exibir mensagens claras de erro e confirmação |
| RNF11 | O sistema deve permitir ordenação e filtragem em relatórios |
| RNF12 | O banco de dados deve seguir a Terceira Forma Normal (3FN) |
| RNF13 | O sistema deve utilizar nomenclatura padronizada |
| RNF14 | O sistema deve permitir expansão futura |
| RNF15 | O sistema deve registrar data e hora das movimentações |
| RNF16 | O sistema deve permitir rastreamento da origem e destino dos materiais |
| RNF17 | O sistema deve permitir rastreamento de fornecedores e lotes |
| RNF18 | Armazenar somente hashes de senhas com salt individual e função própria para senhas; nunca registrar senhas em texto simples. A escolha e os parâmetros serão documentados na implementação Java. |
| RNF19 | Impedir operações sem autorização e acesso por usuário inativo, inclusive fora do fluxo normal da interface. |
| RNF20 | Utilizar consultas parametrizadas na integração Java/PostgreSQL e manter credenciais fora do código versionado. |
| RNF21 | Manter rastreabilidade de operações críticas e restringir alteração e exclusão dos registros de auditoria. |
| RNF22 | Permitir recuperação por backup e restauração testada; frequência, retenção e metas de recuperação devem ser acordadas antes da entrega. |
| RNF23 | Separar interface, regras de negócio e persistência para facilitar manutenção. |
| RNF24 | Disponibilizar instruções reproduzíveis de configuração, criação e atualização da base e execução da aplicação Java. |
| RNF25 | Garantir que falhas e operações concorrentes não causem gravações parciais, perda de atualização ou saldo negativo. |
| RNF26 | Representar valores monetários sem perda de precisão decimal na aplicação e na persistência. |

---

## Situação da implementação

Autenticação, perfis, cadastros, estoque, recebimentos parciais, auditoria e CSV estão implementados. A exportação permite até 10.000 registros filtrados. Quantidades usam três casas decimais; preços, duas; custo médio, seis. Backup/restauração, metas de desempenho e homologação ainda exigem evidências operacionais próprias.
