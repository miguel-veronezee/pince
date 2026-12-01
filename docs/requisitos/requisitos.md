# Requisitos do PINCE

Catálogo consolidado do README original, preservando os identificadores. Os critérios de aceite estão ao final desta página. Consulte também os [diagramas atuais](../diagramas/modelos-software.md).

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
| RF37 | Permitir exportar relatórios em CSV, respeitando filtros e permissões (recurso adicional implementado). |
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
| RNF18 | Armazenar somente hashes de senhas com salt individual e função própria para senhas; nunca registrar senhas em texto simples. A implementação usa BCrypt com custo 12. |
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

## Critérios de aceite dos recursos integrados

| ID | Aceite inicial | Caso de uso | Prioridade |
|---|---|---|---|
| RF31 | Conta ativa e credencial correta permitem acesso; credencial inválida ou conta inativa não permitem; sair invalida a sessão | UC01, UC13 | Alta |
| RF32 | Senha atual correta permite trocar a própria senha; após a troca somente a nova autentica | UC14 | Média |
| RF33 | Administrador altera perfil e desativa conta; conta desativada não opera e seu histórico permanece | UC05 | Alta |
| RF34 | Recusar quantidade zero/negativa, valor negativo e retirada maior que saldo disponível | UC08, UC09 | Alta |
| RF35 | Entrada soma e saída subtrai uma vez nos saldos de produto e lote; falha não deixa registro parcial | UC08, UC09 | Alta |
| RF36 | Filtros limitam resultados; intervalo inválido pede correção; resultado vazio é informado | UC11, UC12 | Média |
| RF37 | CSV contém dados autorizados e filtrados do relatório, com cabeçalho e valores legíveis | UC15 | Média |
| RF38 | Mudança de status gera registro com autor, instante e antes/depois; gestor consulta o histórico | UC10, UC16 | Média |
| RF39 | Transição incompatível com o ciclo de vida validado é recusada sem mudar o pedido | UC10 | Média |

RF37 foi implementado como recurso adicional para Programação II; sua aceitação acadêmica cabe ao docente. RF38 foi implementado com auditoria em V2. Os campos obrigatórios de movimentação seguem o banco: lote, usuário, setor, quantidade, tipo, valor e data/hora. Entradas exigem setor; saídas usam o custo médio do lote; lotes legados sem custo precisam de definição auditada pelo administrador.

## Evidências esperadas de qualidade

| ID | Evidência esperada |
|---|---|
| RNF18 | Base e registros da aplicação não contêm senha em texto simples; função específica para senhas, salt e parâmetros documentados; biblioteca Java verifica o hash. |
| RNF19 | Tentativa direta de operar sem permissão, após logout ou desativação é recusada. |
| RNF20 | Revisão confirma consultas parametrizadas e credenciais externas; entradas não são concatenadas em SQL. |
| RNF21 | Histórico crítico preserva autor e instante; perfil comum não edita nem exclui auditoria. |
| RNF22 | Restaurar backup em base separada, conferir registros e relacionamentos e registrar duração; acordar metas de recuperação. |
| RNF23 | Revisão identifica interface, negócio e persistência separados, sem impor framework. |
| RNF24 | Outro integrante configura e executa pelo README, escolhendo corretamente criação ou migração. |
| RNF25 | Retiradas concorrentes e falha intermediária preservam saldo e histórico consistentes. |
| RNF26 | Cálculos decimais mantêm o resultado esperado com BigDecimal em Java e NUMERIC em PostgreSQL. |

RNF anteriores que descrevem comportamentos funcionais, como RNF01, RNF03 e RNF11, permanecem por rastreabilidade, refinados em RF31, RF18 e RF36. Não são entregas duplicadas.

RNF05 precisa de meta de resposta e volume de dados acordados. A política de RNF22 está descrita em [backup e restauração](../banco-de-dados/backup-restore.md); sua execução recorrente precisa de evidência. A implementação utiliza Spring Boot, Thymeleaf e BCrypt com custo 12.

## Requisitos técnicos e de entrega

Estes itens atendem às disciplinas, mas não são ações de usuário nem, necessariamente, atributos de qualidade do produto.

| ID | Exigência | Evidência / ligação com produto |
|---|---|---|
| RT01 | Java com persistência PostgreSQL | Fluxos persistem e podem ser consultados após reiniciar |
| RT02 | Encapsulamento, herança e polimorfismo | Domínio encapsulado e subclasses de Relatorio usadas por tipo comum; UC11 |
| RT03 | JavaDoc e convenções Java | Contratos e regras documentados; classes, métodos e atributos com nomes coerentes |
| RT04 | Cinco tipos de modelos UML | Casos de uso, sequência, atividades, estados e classes coerentes com RF e implementação |
| RT05 | Planejamento ágil aplicado | Quadro real, planejamento de ciclos, revisão e retrospectiva com decisões registradas |
| RT06 | Git e GitHub | Commits, cartões e revisões vinculados às entregas das três disciplinas |
| RT07 | Modelo lógico e normalização | Dicionário corresponde ao SQL; dependências e saldos armazenados justificados |
| RT08 | Relatórios com junções e views | Evolução das quatro consultas existentes; RF25-RF28 |
| RT09 | Scripts, índices e constraints | Criação/atualização reproduzíveis, verificadas com dados válidos e inválidos |
| RT10 | Usuários, grupos e privilégios SQL | Acesso permitido/negado demonstrado; papéis SQL distintos de perfis da aplicação |
| RT11 | Pelo menos dois triggers | Proteger o histórico de movimentos e auditar o status de pedidos; RF34/RF38 |
| RT12 | Duas stored procedures de negócio | Entrada e saída atômicas, chamadas por Java; RF35 |
| RT13 | Política e configuração de backup/restore | Procedimento e restauração testada; RNF22 |
| RT14 | README organizado | Preparação, execução, scripts, modelos, limitações e participantes |
| RT15 | Apresentação individual nas três disciplinas | Explicação das contribuições e da integração |
| RT16 | Autoavaliação e avaliação dos colegas | Registros individuais para Programação II |

Recurso adicional de Programação II: RF37. Triggers e procedures devem ter responsabilidades diferentes: procedures atualizam saldos; triggers validam/auditam, sem repetir a atualização.
