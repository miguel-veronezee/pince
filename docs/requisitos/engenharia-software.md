> Planejamento preservado da origem. Para execução atual, use [o guia da aplicação](../guias/execucao.md); para comportamento implementado, [os diagramas](../diagramas/modelos-software.md). O Maven fica na raiz, sem pasta programacao/.

# PINCE: proposta inicial de desenvolvimento integrado

**Versão:** 0.2: proposta para discussão da equipe.  
**Disciplinas:** Engenharia de Software I, Programação II e Banco de Dados II.

Este documento inicia a evolução do projeto de banco de dados para um software de controle de almoxarifado. Reaproveita os requisitos do [README](../../README.md), o [modelo relacional](../banco-de-dados/diagrama.md), os [relatórios](../relatorios/relatorios.md) e os scripts existentes. Os ajustes pontuais estão em [evolução do banco](../banco-de-dados/evolucao-banco.md). Não define antecipadamente telas, frameworks ou estrutura Java. Consulte os [requisitos complementares](requisitos-integrados.md).

Materiais complementares: [modelos iniciais](../diagramas/modelos-software.md) e [planejamento Kanban](../planejamento/planejamento-kanban.md).

## 1. Visão e limites iniciais

O PINCE deverá permitir que uma equipe mantenha cadastros, consulte materiais disponíveis, registre entradas e saídas, acompanhe compras e consulte relatórios. O resultado esperado é conhecer o saldo, a localização e o histórico dos materiais, com identificação do responsável pelas operações.

A primeira entrega funcional proposta é um fluxo completo: usuário autorizado consulta um produto, registra uma movimentação e confere o saldo e o histórico persistidos. Cadastros necessários fazem parte dessa entrega. Compras e relatórios mais amplos podem ser desenvolvidos em seguida.

Integrações externas, emissão fiscal, aplicativo móvel e aprovação de compras em múltiplas etapas ficam fora do recorte inicial. A inclusão futura depende de prioridade e prazo. Não se propõe remover os requisitos já existentes.

Java é uma exigência identificada em Programação II. PostgreSQL é a base já adotada. Interface, bibliotecas, versão do Java e forma de acesso aos dados permanecem a definir pela equipe e pelas orientações docentes.

## 2. Análise da base existente

| Evidência | Consequência para o desenvolvimento |
|---|---|
| README apresenta RF01-RF39 e RNF01-RNF26 | Manter os identificadores para relacionar requisitos, diagramas, tarefas e validações. |
| Tabelas contemplam cadastros, lotes, movimentações, pedidos e itens | Há uma base de domínio aproveitável; um banco criado ainda não representa um software implementado. |
| Há chaves estrangeiras, índices e quatro consultas de relatórios | São insumos para BD II; nos scripts examinados não há views, triggers, procedures nem políticas de acesso e backup. |
| Produto e lote armazenam quantidades; movimentação registra entradas e saídas | Definir quem atualiza os saldos e garantir uma única atualização por operação. Os scripts atuais não automatizam essa sincronização. |
| Dados de exemplo têm saldo de 50 para o mouse e movimentos de entrada de 50 e saída de 5 | A massa não demonstra reconciliação de saldos. Não usá-la como prova de consistência sem definir saldo inicial e histórico esperado. |
| Status de pedido possuem CHECK no DDL revisado | Nomes são restritos; transições ainda precisam de implementação. |
| Pedido não possui ligação direta com lote ou movimentação | Não prometer cálculo automático do recebimento parcial antes de definir a rastreabilidade necessária. |
| `itempedido` possui chave primária própria `id` | Regra de repetição de produto no pedido continua flexível. |
| `usuario.senha` passou a VARCHAR(255), com login único e conta inicialmente inativa | Implementar hash e autenticação em Java; exemplos não têm credencial utilizável, e contas antigas precisam de redefinição. |
| `movimentacao.id_setor` é obrigatório tanto para entrada como para saída | Definir o significado de setor na entrada; não assumir campo opcional. |
| Relatório de saídas usa mês atual; RF26 prevê período | Parametrizar o período na futura aplicação/consulta. Exemplos de junho de 2026 podem não aparecer em outro mês. |
| Consulta por categoria conta produtos que tiveram saída | Validar se “total de itens cadastrados” significa todos os produtos da categoria ou apenas os movimentados. |

Esta é uma análise documental do README, modelo em Markdown e scripts SQL; os scripts revisados foram testados em PostgreSQL 18 temporário, sem acessar a base de trabalho. Os arquivos VPP/PDF não foram validados visualmente. A normalização declarada no projeto deverá ser revisada para BD II, incluindo dependências funcionais e os saldos armazenados. Não se presume que todas as exigências estejam atendidas.

## 3. Atores propostos

| Ator | Responsabilidade inicial |
|---|---|
| Operador de almoxarifado | Manter cadastros operacionais, consultar estoque e registrar movimentações. |
| Gestor | Acompanhar compras, estoque, histórico e relatórios. |
| Administrador | Gerenciar usuários, permissões e cadastros de apoio. |

São papéis de interação, sujeitos à validação. Uma pessoa pode acumular papéis; isso não exige herança entre classes de usuários. Fornecedor e setor são entidades do negócio, não atores do software enquanto não houver acesso direto previsto para eles.

## 4. Casos de uso e rastreabilidade

“Manter” reúne as operações já permitidas pelos respectivos RF; não autoriza exclusão indiscriminada de dados históricos.

| Caso de uso | Ator inicial | Requisitos de origem |
|---|---|---|
| UC01: Autenticar usuário | Todos | RF31, RNF01-RNF02, RNF18-RNF19 |
| UC02: Manter cadastros de apoio | Administrador | RF01-RF03, RF10 |
| UC03: Manter produtos e vínculos de fornecimento | Operador | RF07-RF08, RF12 |
| UC04: Manter fornecedores e contatos | Operador | RF04-RF06 |
| UC05: Gerenciar usuários | Administrador | RF09, RF33, RNF02 |
| UC06: Consultar estoque e localização | Todos | RF11, RF14-RF15, RF30 |
| UC07: Gerenciar lotes | Operador | RF13 |
| UC08: Registrar entrada | Operador | RF11, RF16, RF18, RF20-RF21, RF34-RF35 |
| UC09: Registrar saída | Operador | RF11, RF17-RF21, RF34-RF35 |
| UC10: Gerenciar pedidos de compra | Gestor | RF22-RF24, RF38-RF39 |
| UC11: Consultar relatórios | Gestor | RF25-RF28, RF36 |
| UC12: Consultar histórico de movimentações e lotes | Todos | RF21, RF29, RF36 |
| UC13: Encerrar sessão | Todos | RF31 |
| UC14: Alterar própria senha | Todos | RF32 |
| UC15: Exportar relatório | Gestor | RF37 |
| UC16: Consultar auditoria de pedidos | Gestor | RF38 |

Todos os perfis podem consultar estoque e histórico operacional; as demais permissões seguem os papéis acima. Revisar essa proposta antes de implementar autorização. UC15 estende UC11 quando o gestor solicita exportar um resultado disponível. UC16 consulta auditoria de pedidos; UC12 consulta movimentações e lotes.

### UC09: Registrar saída (primeiro caso detalhado)

**Objetivo:** registrar a retirada de material e manter saldo e histórico coerentes.  
**Precondições:** usuário autenticado e autorizado; produto, lote e setor cadastrados.  
**Gatilho:** operador informa a retirada de um material.

1. Operador seleciona produto e lote.
2. Sistema apresenta disponibilidade.
3. Operador informa quantidade, setor de destino e valor unitário conforme a regra a validar.
4. Sistema valida campos, vínculos, permissão e saldo disponível.
5. Operador confirma os dados.
6. Sistema revalida o saldo dentro da transação, registra a saída e atualiza os saldos de forma indivisível.
7. Sistema apresenta a confirmação e o saldo resultante.

**Alternativas:** dados inválidos ou saldo insuficiente geram mensagem e permitem correção; cancelamento antes da gravação não altera dados; falha na persistência desfaz toda a operação. Em acesso simultâneo, a validação deve impedir que duas retiradas consumam o mesmo saldo.

**Pós-condição de sucesso:** movimento associado a lote, responsável e setor, com quantidade, valor e data/hora; saldos coerentes. **Em falha:** nenhum registro parcial.

**Aceite inicial:** com saldo 10 e retirada 3, o saldo passa a 7 e há um movimento de saída; com saldo 2 e retirada 3, nenhum saldo nem movimento muda. O teste deverá considerar produto e lote separadamente.

### UC08: Registrar entrada (resumo)

Operador autorizado seleciona um lote existente ou cadastra um lote válido, informa quantidade e valor, confirma e recebe o resultado. Sistema registra a entrada e atualiza saldos na mesma transação. Quantidade não positiva e falha de persistência impedem a conclusão. Um lote novo não pode receber saldo inicial e a mesma entrada em duplicidade. O papel do setor na entrada está pendente.

### UC10: Gerenciar pedido de compra (resumo)

Gestor seleciona fornecedor, informa itens, quantidades e preços e salva o pedido. Sistema valida os vínculos e registra pedido e itens de forma consistente. Gestor consulta e solicita mudanças de status permitidas. Pedido vazio ou quantidade inválida é rejeitado no fluxo proposto. Marcar um pedido recebido não deve alterar o estoque automaticamente sem uma regra explícita de integração com UC08.

### UC11: Consultar relatórios (resumo)

Gestor escolhe relatório e filtros, e o sistema apresenta resultados ordenados. Filtros inválidos solicitam correção; ausência de dados produz resultado vazio informado claramente. Validar cada relatório com uma massa conhecida, incluindo produtos sem fornecedor e categorias sem saídas quando aplicável ao filtro.

Os demais casos serão detalhados quando estiverem próximos de desenvolvimento. Os modelos em documento separado são propostas iniciais, não uma especificação encerrada.

## 5. Regras e qualidade a validar

| ID | Proposta | Evidência de aceite |
|---|---|---|
| RN01 | Quantidade movimentada positiva; saída não gera saldo negativo | Rejeitar zero, negativo e retirada acima do disponível. |
| RN02 | Movimento e atualização de saldos constituem uma operação atômica | Falha intermediária não deixa atualização parcial. |
| RN03 | Registrar responsável, data/hora, lote, setor e valor do movimento | Consultar a operação e identificar esses dados. |
| RN04 | Preservar referências e histórico ao excluir cadastros | Exclusão de registro referenciado é recusada com mensagem clara; alternativa de inativação fica para avaliação. |
| RN05 | Alterar status de pedido apenas por transição permitida | Recusar uma transição não prevista no modelo validado. |
| RN06 | Aplicar permissões por operação | Usuário sem permissão não realiza a operação mesmo sem utilizar a tela prevista. |

RN01-RN06 refinam os requisitos existentes como propostas; não afirmam que o banco já as implementa. O valor das saídas (última compra, valor do lote ou outro critério), uso de quantidades fracionadas e tratamento de vencimento dependem de decisão da equipe.

RNF05 (“tempo adequado”) precisa de volume de dados e tempo-alvo acordados antes do aceite. RNF06-RNF07 precisam de cenário concorrente e teste de falha. RNF10 deve ser verificado com mensagens de validação compreensíveis. RNF12 exige revisão do modelo e RNF14 deve orientar separação de responsabilidades, sem exigir uma arquitetura complexa.

## 6. Integração das três disciplinas

| Disciplina / critério | Entrega prevista | Situação inicial |
|---|---|---|
| ES I: casos de uso | Atores, mapa UC/RF e fluxos | Propostos nesta documentação |
| ES I: sequência, atividades, estados e classes | Modelos vinculados aos casos de uso | Rascunhos no documento de modelos |
| ES I: metodologia | Quadro, limites, revisões e histórico de cartões | Política proposta; uso real ainda precisa começar |
| ES I e demais: Git/GitHub | Commits, issues, revisões e entregas rastreáveis | Há histórico Git local; novos cartões/PRs não foram publicados |
| Programação II: implementação e persistência | Fluxos Java funcionando com PostgreSQL | A desenvolver |
| Programação II: encapsulamento, herança e polimorfismo | Classes de domínio e especializações de relatórios | Proposta no modelo de classes |
| Programação II: JavaDoc e convenções | Documentar contratos públicos e regras; nomes Java consistentes | A aplicar ao código |
| Programação II: recurso adicional | Candidato: exportar relatório em CSV | Validar se atende ao critério de acréscimo; registrado como RF37 proposto, sujeito à validação acadêmica |
| Programação II: autoavaliação e avaliação dos colegas | Registro individual de contribuições, dificuldades e colaboração | Preparar ao longo das entregas |
| BD II: modelo lógico e normalização | Modelo revisado, justificativas e dicionário consistentes | Base existente a revisar |
| BD II: relatórios com junções e views | Evoluir os quatro relatórios existentes para consultas apoiadas em views | JOINs existentes; views a desenvolver |
| BD II: scripts, índices e constraints | Scripts reproduzíveis e restrições revisadas | Base existente; complementação pendente |
| BD II: usuários, grupos e privilégios | Papéis de banco e concessões mínimas por necessidade | A desenvolver; distintos dos perfis da aplicação |
| BD II: pelo menos dois triggers | Propostas: validar invariantes do movimento e auditar alterações de status de pedido | Validar desenho e necessidade de persistência da auditoria |
| BD II: duas procedures | Propostas: registrar entrada e registrar saída com atualização de saldos | A desenvolver após decidir responsabilidade transacional |
| BD II: backup e restore | Política, rotina e evidência de restauração em base separada | A desenvolver |
| BD II: README | Atualizar orientações de execução e mapa de entregas | README complementado; revisar após implementar Java |
| Três disciplinas: apresentação oral individual | Demonstração integrada e explicação individual das contribuições | Roteiro proposto no planejamento |

**Responsabilidade pelos saldos:** proposta a validar: procedures executam a operação de movimentação; triggers validam/auditam e não repetem incrementos ou decrementos. Java chama a operação e trata o resultado. A equipe deve escolher uma única responsabilidade pela atualização, evitando gravar a mesma alteração em Java, procedure e trigger.

**POO:** atributos privados e métodos que preservem regras demonstram encapsulamento. Uma classe abstrata `Relatorio` com especializações `RelatorioEstoqueMinimo` e `RelatorioSaidasPeriodo` permite demonstrar herança e execução polimórfica de `gerar(filtro)`. O formato comum do resultado deve ser definido na implementação. Essa proposta não exige tabelas para as classes de relatório.

## 7. Decisões pendentes e controle de mudanças

| Decisão | Momento necessário |
|---|---|
| Prazo, formato UML exigido e ferramenta aceita pelo professor | Antes de preparar a entrega formal dos modelos |
| Interface, versão Java e bibliotecas permitidas | Antes do primeiro fluxo implementado |
| Matriz de permissões e provisionamento de login (campo único já definido) | Antes da autenticação |
| Significado de quantidade do lote e origem do saldo inicial | Antes da implementação de movimentações |
| Setor em entradas, preços em saídas, validade e quantidades fracionadas | Antes do aceite das movimentações |
| Recebimentos parciais e ligação pedido-entrada | Antes de automatizar recebimentos |
| Política de auditoria, backup e metas de recuperação | Antes da entrega de BD II |
| Funcionalidade adicional aceita para Programação II | Antes de priorizar a extensão |

Mudanças deverão ser registradas em cartão com motivo, requisitos afetados, impacto nos modelos, código e banco e novo critério de aceite. Manter os IDs existentes; registrar substituições quando necessárias. Detalhar primeiro o que será desenvolvido em seguida, preservando espaço para decisões futuras.
