# Requisitos do PINCE

Especificação dos requisitos funcionais, não funcionais, regras de negócio e requisitos técnicos do sistema, com o perfil responsável, o critério de aceite e a ligação com casos de uso, telas e banco. Os identificadores (RF, RNF, RT) são usados no README, nos diagramas e nos testes.

## 1. Visão geral

**Finalidade.** Controlar os materiais de um almoxarifado: cadastrar produtos, fornecedores e lotes, registrar entradas e saídas para setores, acompanhar compras e emitir relatórios de reposição e consumo, mantendo o histórico rastreável.

**Escopo.** Cadastros de apoio e principais, controle de estoque por lote, pedidos de compra com recebimento parcial, consultas, relatórios com exportação CSV, controle de acesso por perfil, auditoria e persistência em PostgreSQL.

**Fora do escopo.** Venda e faturamento, devolução, transferência entre lotes, cancelamento do saldo pendente de um pedido parcialmente recebido, geração automática de pedidos pelo estoque mínimo, integração com sistemas externos e publicação em nuvem.

### 1.1 Perfis de usuário

| Perfil | Descrição |
|---|---|
| Administrador | Mantém usuários, cadastros de apoio, custo inicial de lotes e dados da organização. Possui também as permissões do operador e do gestor. |
| Operador | Mantém produtos, fornecedores, contatos, endereços, vínculos e lotes; registra entradas e saídas. |
| Gestor | Gerencia pedidos de compra, recebimentos e a auditoria de pedidos; emite relatórios. |
| Usuário autenticado | Qualquer perfil ativo: consulta estoque, disponibilidade e histórico, altera a própria senha, define preferências e encerra a sessão. |

### 1.2 Matriz de permissões

| Funcionalidade | Administrador | Operador | Gestor |
|---|:---:|:---:|:---:|
| Login, logout, senha própria, preferências, consultas, disponibilidade e histórico | sim | sim | sim |
| Cadastros de apoio: categorias, unidades, localizações, setores, estados, cidades, bairros e CEPs | sim | não | não |
| Cadastros principais: produtos, fornecedores, telefones, e-mails, endereços e lotes | sim | sim | não |
| Vínculos produto × fornecedor | sim | sim | não |
| Entradas e saídas de estoque | sim | sim | não |
| Custo inicial de lotes legados | sim | não | não |
| Pedidos de compra, recebimento e auditoria de pedidos | sim | não | sim |
| Relatórios e exportação CSV | sim | não | sim |
| Usuários e dados da organização | sim | não | não |

A regra é aplicada nos serviços Java (`Acesso.exigir`), não apenas na interface: o administrador passa em qualquer verificação, e os demais perfis só nas operações listadas.

### 1.3 Convenções

- **Prioridade:** Alta (essencial para o fluxo de estoque ou para a segurança), Média (necessária ao uso completo) ou Baixa (apoio).
- **UC:** caso de uso do [diagrama](../diagramas/casos-de-uso.svg). **Rota:** tela ou endpoint, descritos no [catálogo de telas](../sistema/telas.md).
- Quantidades têm até 3 casas decimais; preços, 2; custo médio, 6. Todas as telas exigem autenticação, exceto o login.

## 2. Requisitos funcionais

### 2.1 Cadastros de apoio

Administrador. Rota: `/cadastros/{tipo}`. Categorias e unidades permitem cadastrar, alterar, consultar e excluir; localizações, setores, estados, cidades, bairros e CEPs permitem cadastrar e consultar, sem alteração nem exclusão, para preservar as referências do histórico. A exclusão é recusada quando o registro está em uso.

| ID | Requisito | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|
| RF01 | Gerenciar categorias de produtos | Nome obrigatório e único. Categoria com produtos não pode ser excluída. | UC02 | Alta |
| RF02 | Gerenciar unidades de medida | Sigla única e nome obrigatórios. Unidade usada por produtos não pode ser excluída. | UC02 | Alta |
| RF03 | Cadastrar e consultar localizações físicas | Galpão, corredor, prateleira e posição; a combinação dos quatro campos é única. Não há alteração nem exclusão. | UC02 | Alta |
| RF10 | Cadastrar e consultar setores | Nome e centro de custo únicos. Não há alteração nem exclusão, pois os setores constam das movimentações. | UC02 | Alta |

### 2.2 Fornecedores e produtos

Operador (e administrador), exceto onde indicado. Rotas: `/cadastros/{tipo}` e `/vinculos`.

| ID | Requisito | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|
| RF04 | Gerenciar fornecedores | CNPJ (14 dígitos, sem pontuação), nome e descrição obrigatórios; CNPJ único. A exclusão é recusada enquanto houver contatos, endereços, vínculos ou pedidos. | UC04 | Alta |
| RF05 | Cadastrar múltiplos telefones e e-mails por fornecedor | Cada contato pertence a um fornecedor; não há limite de contatos. | UC04 | Média |
| RF06 | Cadastrar endereços de fornecedores | O endereço referencia um CEP, que referencia bairro, cidade e estado. Estados, cidades, bairros e CEPs são cadastrados pelo administrador. | UC04, UC02 | Média |
| RF07 | Gerenciar produtos | Nome, descrição, código de barras (único), categoria, unidade, localização padrão e estoque mínimo obrigatórios. A exclusão é recusada enquanto houver lotes, pedidos ou vínculos. | UC03 | Alta |
| RF08 | Associar produtos a fornecedores | Informa preço de aquisição (não negativo) e referência. Repetir o par produto × fornecedor atualiza o vínculo. Só produtos vinculados podem entrar em pedido do fornecedor. | UC03 | Alta |
| RF12 | Definir estoque mínimo | Valor não negativo no cadastro do produto; base do relatório de estoque abaixo do mínimo. | UC03 | Alta |
| RF13 | Cadastrar, alterar e consultar lotes | Número do lote, datas de fabricação e vencimento (vencimento não anterior à fabricação), produto e localização do lote. Não há exclusão, pois o lote consta das movimentações. | UC07 | Alta |

### 2.3 Usuários e acesso

| ID | Requisito | Perfil | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|---|
| RF09 | Cadastrar, alterar e consultar usuários | Administrador | Login único, em minúsculas e sem espaços nas extremidades; perfil ADMINISTRADOR, OPERADOR ou GESTOR. A listagem nunca exibe o hash da senha. Rota `/usuarios`. | UC05 | Alta |
| RF31 | Autenticar por login e senha e encerrar a sessão | Todos | Conta ativa com credencial correta acessa; credencial inválida ou conta inativa é recusada; sair invalida a sessão. Rotas `/login` e `POST /logout`. | UC01, UC13 | Alta |
| RF32 | Alterar a própria senha | Autenticado | Exige a senha atual; nova senha com 10 a 72 bytes (UTF-8) e confirmação igual. Após a troca só a nova senha autentica. Rota `/senha`. | UC14 | Média |
| RF33 | Ativar, desativar e atribuir perfis | Administrador | Conta desativada não opera, mas seu histórico permanece. Rota `/usuarios`. | UC05 | Alta |

### 2.4 Estoque e movimentações

| ID | Requisito | Perfil | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|---|
| RF11 | Controlar a quantidade atual em estoque | Sistema | O saldo do produto é igual à soma dos saldos dos lotes e só muda pelas procedures de entrada e saída. | UC08, UC09 | Alta |
| RF14 | Consultar a disponibilidade de produtos | Autenticado | Busca por nome ou código de barras, com o saldo atual. Rota `/disponibilidade`. | UC06 | Alta |
| RF15 | Consultar a localização física | Autenticado | A disponibilidade exibe galpão, corredor, prateleira e posição; cada lote tem sua própria localização. | UC06 | Média |
| RF16 | Registrar entradas | Operador | Quantidade positiva (até 3 casas), valor unitário não negativo, lote e setor existentes. Recalcula o custo médio do lote. Rota `/estoque`. | UC08 | Alta |
| RF17 | Registrar saídas | Operador | Exige saldo suficiente, lote não vencido e custo conhecido. O valor da saída é o custo médio do lote. | UC09 | Alta |
| RF18 | Identificar o responsável pela movimentação | Sistema | O usuário autenticado é gravado automaticamente; contas inativas não movimentam. | UC08, UC09 | Alta |
| RF19 | Registrar o setor de destino | Operador | O setor é obrigatório e deve existir. | UC08, UC09 | Alta |
| RF20 | Registrar os valores das movimentações | Sistema | Valor unitário movimentado em `NUMERIC`; valor total = quantidade × valor unitário, exibido nos relatórios. | UC08, UC09 | Alta |
| RF21 | Manter o histórico completo das movimentações | Sistema | Movimentações não podem ser alteradas nem excluídas (trigger). Cada registro traz lote, produto, setor, responsável, quantidade, valor e data/hora. | UC12 | Alta |
| RF29 | Consultar o histórico de lotes | Autenticado | Histórico filtrável por lote, produto, setor, tipo (entrada ou saída) e período. Rota `/historico`. | UC12 | Média |
| RF30 | Consultar produtos sem estoque | Autenticado | Filtro "sem estoque" na disponibilidade lista os produtos com saldo zero. | UC06 | Média |
| RF34 | Validar movimentações | Sistema | Recusa quantidade zero ou negativa, valor negativo e saída maior que o saldo. A mensagem informa o motivo. | UC08, UC09 | Alta |
| RF35 | Atualizar saldos sem duplicar o lançamento | Sistema | Entrada soma e saída subtrai uma única vez nos saldos de produto e lote. Reenvio com a mesma chave de operação e os mesmos dados devolve a operação já gravada; dados diferentes são recusados. Falha não deixa registro parcial. | UC08, UC09 | Alta |
| RF40 | Definir o custo inicial de lote legado | Administrador | Informado uma única vez para lotes sem custo; fica registrado em auditoria imutável. Rota `/custos-iniciais`. | UC17 | Média |

### 2.5 Compras

Gestor (e administrador). Rota: `/pedidos`.

| ID | Requisito | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|
| RF22 | Gerenciar pedidos de compra | O pedido é criado com fornecedor e um primeiro item. Pedidos anteriores à migração são somente consulta. | UC10 | Alta |
| RF23 | Controlar o status dos pedidos | Estados ABERTO, PENDENTE, PARCIAL, RECEBIDO e CANCELADO. Confirmar leva a PENDENTE; PARCIAL e RECEBIDO decorrem das quantidades recebidas; pedido com recebimento não pode ser cancelado. | UC10, UC19 | Alta |
| RF24 | Gerenciar itens dos pedidos | Itens só podem ser incluídos, alterados ou removidos em pedido ABERTO; o produto deve estar vinculado ao fornecedor e o pedido mantém ao menos um item. | UC10 | Alta |
| RF38 | Registrar e consultar as mudanças de status | Cada mudança grava responsável, data/hora, estado anterior e novo estado, em tabela imutável. | UC16 | Média |
| RF39 | Validar as transições de status | Somente ABERTO→PENDENTE/CANCELADO, PENDENTE→PARCIAL/RECEBIDO/CANCELADO e PARCIAL→RECEBIDO. Transição inválida é recusada sem alterar o pedido. | UC10 | Média |
| RF41 | Receber itens do pedido, parcial ou totalmente | Informa item, lote do mesmo produto, setor e quantidade não superior ao saldo pendente. Registra a entrada e atualiza o estado do pedido na mesma transação; o reenvio não duplica a entrada. | UC19 | Alta |

### 2.6 Relatórios e consultas

Relatórios: gestor e administrador, páginas de 20 linhas. Rota: `/relatorios`.

| ID | Requisito | Conteúdo, filtros e ordenação | UC | Prior. |
|---|---|---|---|---|
| RF25 | Relatório de estoque abaixo do mínimo | Produto, categoria, localização, saldo e mínimo; filtro de produto; ordem por categoria, nome e ID. | UC11 | Alta |
| RF26 | Relatório de saídas por período | Produto, categoria, responsável, quantidade, data, setor e valor total; filtros de período, produto e setor; ordem por data decrescente. | UC11 | Alta |
| RF27 | Relatório de produtos e fornecedores | Produto, categoria, fornecedor, telefones e preço de aquisição; filtro de produto; ordem por categoria e nome. | UC11 | Média |
| RF28 | Relatório de consumo por categoria | Produtos distintos, movimentos, quantidade e valor total por categoria e unidade, sem somar unidades diferentes; filtros de período, produto e setor; ordem por valor decrescente. | UC11 | Média |
| RF36 | Filtrar relatórios e histórico | Filtros por período e campos aplicáveis; data final inclui o dia inteiro; intervalo invertido pede correção; resultado vazio é informado. | UC11, UC12 | Média |
| RF37 | Exportar relatórios em CSV (recurso adicional) | Respeita filtros e permissões; UTF-8 com BOM, separador `;`, até 10.000 linhas, com neutralização de fórmulas de planilha. Rota `/relatorios/csv`. | UC15 | Média |
| RF42 | Consultar produtos, fornecedores e categorias | Busca por nome, código de barras ou CNPJ, com paginação. Rota `/consultas`. | UC06 | Média |

### 2.7 Configurações

| ID | Requisito | Perfil | Regras e critério de aceite | UC | Prior. |
|---|---|---|---|---|---|
| RF43 | Definir preferências de aparência | Autenticado | Tema claro ou escuro e densidade confortável ou compacta, gravados por usuário. Rota `/configuracoes`. | UC18 | Baixa |
| RF44 | Definir o nome da organização | Administrador | Texto de 1 a 80 caracteres exibido nas páginas autenticadas. | UC20 | Baixa |

## 3. Regras de negócio

| ID | Regra | Onde é garantida |
|---|---|---|
| RN01 | Quantidades movimentadas são positivas, com até três casas decimais; valores monetários não são negativos. | Java e `CHECK` no banco |
| RN02 | A saída exige saldo suficiente, custo conhecido e lote não vencido, e usa o custo médio do lote como valor. | Procedure `registrar_saida` |
| RN03 | Cada operação tem uma chave UUID: dados iguais retornam a operação já registrada; dados diferentes são recusados. | Procedures e `UNIQUE (chave_operacao)` |
| RN04 | O saldo do produto deve igualar a soma dos lotes; a divergência interrompe a operação. | Procedures |
| RN05 | Movimentações e auditorias não podem ser alteradas nem excluídas. | Triggers de imutabilidade |
| RN06 | Itens de pedido só mudam em ABERTO; PARCIAL e RECEBIDO decorrem do recebido; pedido com recebimento não é cancelado. | `PedidoCompra` e trigger `pedido_auditoria` |
| RN07 | Mudança de estado do pedido exige responsável ativo e gera auditoria. | Trigger `pedido_auditoria` |
| RN08 | O estoque mínimo sinaliza reposição, mas não cria pedido automaticamente. | Relatório 1 |
| RN09 | A localização do produto é a referência padrão; cada lote tem a sua. | Modelo de dados |
| RN10 | O custo médio do lote é recalculado a cada entrada. | Procedure `registrar_entrada` |

## 4. Requisitos não funcionais

### 4.1 Segurança

| ID | Requisito | Como é atendido e verificado |
|---|---|---|
| RNF01 | Exigir autenticação por usuário e senha | Spring Security; toda rota exceto `/login` exige sessão. Testes de autenticação. |
| RNF02 | Possuir níveis de acesso distintos | Perfis ADMINISTRADOR, OPERADOR e GESTOR (seção 1.2). Testes por perfil. |
| RNF18 | Armazenar somente hash de senha, com salt individual | BCrypt com custo 12; nenhuma senha em texto simples. Política de 10 a 72 bytes. |
| RNF19 | Impedir operações sem autorização e acesso por usuário inativo, inclusive fora da interface | Verificação nos serviços a cada operação; conta inativa recusada; proteção CSRF. Testes de acesso direto. |
| RNF20 | Usar consultas parametrizadas e manter credenciais fora do código | `JdbcTemplate` com parâmetros; credenciais em arquivo local ignorado pelo Git ou variáveis de ambiente. |
| RNF21 | Manter rastreabilidade das operações críticas e proteger a auditoria | Triggers impedem alterar ou excluir movimentações e auditorias; a conta da aplicação não tem esse privilégio. |

### 4.2 Integridade, consistência e desempenho

| ID | Requisito | Como é atendido e verificado |
|---|---|---|
| RNF04 | Garantir integridade referencial | Chaves estrangeiras, `UNIQUE`, `CHECK` e `NOT NULL` nas 24 tabelas. |
| RNF07 | Garantir consistência por transações | Procedures e serviços transacionais; falha desfaz toda a operação. |
| RNF08 | Impedir movimentações para produtos inexistentes | O lote referencia o produto; a procedure rejeita lote inexistente. |
| RNF09 | Impedir lotes de produtos inexistentes | Chave estrangeira `lote.id_produto`. |
| RNF12 | Manter o banco na Terceira Forma Normal | Modelo normalizado; redundâncias de saldo justificadas e mantidas pelas procedures. |
| RNF25 | Evitar gravação parcial, perda de atualização e saldo negativo em concorrência | Bloqueio de linhas (`FOR UPDATE`), trava consultiva e `CHECK (quantidade >= 0)`. Testes de concorrência. |
| RNF26 | Representar valores sem perda de precisão | `BigDecimal` em Java e `NUMERIC` no PostgreSQL. |
| RNF05 | Consultas e relatórios em tempo adequado | Índices e views criados na migração V5 e V6. A meta de resposta e o volume dependem do cliente e **não foram medidos**. |
| RNF06 | Suportar acesso simultâneo | Controle transacional e idempotência; testado com operações concorrentes, sem teste de carga. |

### 4.3 Usabilidade e manutenção

| ID | Requisito | Como é atendido e verificado |
|---|---|---|
| RNF10 | Exibir mensagens claras de erro e confirmação | Tratamento central de erros com a causa da recusa. |
| RNF11 | Permitir ordenação e filtragem em relatórios | Filtros e ordenação definidos nos RF25 a RF28 e RF36. |
| RNF13 | Usar nomenclatura padronizada | Convenções Java e nomes de domínio em português. |
| RNF14 | Permitir expansão futura | Migrações versionadas (Flyway) e relatórios por herança (`Relatorio`). |
| RNF15 | Registrar data e hora das movimentações | `data_movimentacao` obrigatória. |
| RNF16 | Rastrear origem e destino dos materiais | Cada movimentação liga lote, setor, usuário e, no recebimento, o item do pedido. |
| RNF17 | Rastrear fornecedores e lotes | Vínculo produto × fornecedor, pedidos e lotes por produto. |
| RNF23 | Separar interface, regras de negócio e persistência | Pacotes `web`, serviços/domínio e repositórios (README, arquitetura). |
| RNF24 | Disponibilizar instruções reproduzíveis | README e [guia de execução](../guias/execucao.md). |

### 4.4 Operação e recuperação

| ID | Requisito | Como é atendido e verificado |
|---|---|---|
| RNF22 | Permitir recuperação por backup e restauração testada | Backup lógico diário com `pg_dump`, retenção de 7 diários e 4 semanais, RPO de 24 h e RTO de 1 h; restauração sempre em base nova. Política em [backup e restauração](../banco-de-dados/backup-restore.md). O agendamento no ambiente compartilhado e a segunda cópia externa ainda precisam de comprovação. |

## 5. Interfaces e restrições

- **Interface:** aplicação web em português, responsiva, com tema claro e escuro e listas paginadas.
- **Banco:** PostgreSQL; o esquema é criado e evoluído pelo Flyway (V1 a V6).
- **Plataforma:** Java 21, Spring Boot, Thymeleaf; execução local em `127.0.0.1:8080` por padrão.
- **Exportação:** CSV; não há integração com outros sistemas.

## 6. Requisitos técnicos e de entrega

Atendem às disciplinas e não são ações do usuário nem, necessariamente, atributos de qualidade do produto.

| ID | Exigência | Evidência |
|---|---|---|
| RT01 | Java com persistência PostgreSQL | Fluxos persistem e podem ser consultados após reiniciar |
| RT02 | Encapsulamento, herança e polimorfismo | `SaldoEstoque` e `PedidoCompra` encapsulados; quatro subclasses de `Relatorio` usadas pelo tipo comum |
| RT03 | JavaDoc e convenções Java | Classes e métodos públicos documentados |
| RT04 | Cinco tipos de modelos UML | Casos de uso, sequência, atividades, estados e classes em [diagramas](../diagramas/modelos-software.md) |
| RT05 | Planejamento ágil aplicado | Quadro real, ciclos, revisão e retrospectiva; ver [Kanban](../planejamento/planejamento-kanban.md) |
| RT06 | Git e GitHub | Commits e revisões vinculados às entregas das três disciplinas |
| RT07 | Modelo lógico e normalização | Dicionário corresponde ao SQL; dependências e saldos armazenados justificados |
| RT08 | Relatórios com junções e views | Evolução das quatro consultas; RF25 a RF28 |
| RT09 | Scripts, índices e constraints | Criação reproduzível a partir de base vazia |
| RT10 | Usuários, grupos e privilégios SQL | Papéis `pince_execucao` e `pince_relatorios` (grupos) e usuários `pince_app` e `pince_leitor` |
| RT11 | Pelo menos dois triggers | Quatro: `movimento_imutavel`, `auditoria_imutavel`, `custo_inicial_imutavel` e `pedido_auditoria` |
| RT12 | Duas stored procedures de negócio | `registrar_entrada` e `registrar_saida`, chamadas pelo Java |
| RT13 | Política e configuração de backup e restauração | Procedimento e scripts documentados |
| RT14 | README organizado | Preparação, execução, scripts, modelos, limitações e participantes |
| RT15 | Apresentação individual nas três disciplinas | Explicação das contribuições e da integração |
| RT16 | Autoavaliação e avaliação dos colegas | Registros individuais para Programação II |

Triggers e procedures têm responsabilidades diferentes: as procedures atualizam saldos; os triggers validam e auditam, sem repetir a atualização.

## 7. Rastreabilidade

| Caso de uso | Requisitos | Perfil |
|---|---|---|
| UC01 Fazer login | RF31 | Todos |
| UC02 Cadastros de apoio | RF01, RF02, RF03, RF06, RF10 | Administrador |
| UC03 Produtos e vínculos | RF07, RF08, RF12 | Operador |
| UC04 Fornecedores | RF04, RF05, RF06 | Operador |
| UC05 Gerenciar usuários | RF09, RF33 | Administrador |
| UC06 Consultar estoque | RF14, RF15, RF30, RF42 | Todos |
| UC07 Gerenciar lotes | RF13 | Operador |
| UC08 Registrar entrada | RF11, RF16, RF18 a RF20, RF34, RF35 | Operador |
| UC09 Registrar saída | RF11, RF17 a RF20, RF34, RF35 | Operador |
| UC10 Gerenciar pedidos | RF22 a RF24, RF39 | Gestor |
| UC11 Consultar relatórios | RF25 a RF28, RF36 | Gestor |
| UC12 Consultar histórico | RF21, RF29, RF36 | Todos |
| UC13 Sair do sistema | RF31 | Todos |
| UC14 Alterar senha | RF32 | Todos |
| UC15 Exportar relatório | RF37 | Gestor |
| UC16 Auditoria de pedidos | RF38 | Gestor |
| UC17 Custo inicial do lote | RF40 | Administrador |
| UC18 Preferências pessoais | RF43 | Todos |
| UC19 Receber pedido | RF23, RF41 | Gestor |
| UC20 Dados da organização | RF44 | Administrador |

## 8. Situação e limites

Os requisitos funcionais RF01 a RF44 estão implementados e são exercitados pela suíte automatizada (53 testes). O resultado e os limites dessa verificação estão em [validação](../entrega/validacao-final.md) e na [conferência dos requisitos](../entrega/conferencia-requisitos.md).

Pendem de evidência: metas de desempenho (RNF05), execução recorrente do backup e segunda cópia externa (RNF22), e o registro real do planejamento (RT05). RF37 foi implementado como recurso adicional de Programação II; sua aceitação acadêmica cabe ao docente.
