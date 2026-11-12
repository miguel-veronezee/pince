> Planejamento preservado da origem. Para execução atual, use [o guia da aplicação](../guias/execucao.md); para comportamento implementado, [os diagramas](../diagramas/modelos-software.md). O Maven fica na raiz, sem pasta programacao/.

# PINCE: mapa de planejamento e processo ágil

Este plano organiza as três disciplinas em um único fluxo de trabalho. Complementa os [requisitos](../requisitos/engenharia-software.md) e os [modelos](../diagramas/modelos-software.md). É uma proposta de uso; não constitui evidência de que a equipe já executou o processo.

## Ponto de partida e combinação de práticas

Modelo, tabelas, índices, exemplos e consultas já existem. Serão revisados e complementados, sem reiniciar a modelagem. O DDL revisado e a migração cobrem ajustes de credenciais e integridade; não encerram BD II.

Combinar **Kanban** para visualizar e limitar trabalho, **práticas de Scrum** para planejar ciclos, demonstrar resultados e fazer retrospectivas, e **práticas de XP** para revisão em dupla de mudanças críticas, integração frequente e testes de regras. É um processo adaptado, não adoção integral de Scrum ou XP.

- Ciclo sugerido: uma semana ou dois encontros, ajustável ao calendário ainda não informado.
- No planejamento, escolher objetivo demonstrável e poucos cartões prontos; estimar P/M/G e dividir os grandes.
- Durante o ciclo, manter fluxo Kanban e tratar bloqueios. Mudança urgente exige renegociar o objetivo.
- No encerramento, demonstrar a entrega e comparar com o aceite; na retrospectiva, escolher uma melhoria para o próximo ciclo.
- Trabalhar em dupla nas primeiras procedures e migrações; revisar e integrar alterações pequenas, verificando regras afetadas.
- Alternar quem facilita encontros e reúne dúvidas para o professor; decisões de prioridade pertencem à equipe.

## Mapa de entregas

```mermaid
flowchart TD
    A[Base existente: modelo, tabelas, índices e consultas] --> B[Entrega 1: requisitos e ajustes pontuais]
    B --> C[Entrega 2: acesso, consulta e saída em Java]
    C --> D[Entrega 3: entrada e pedidos]
    C --> E[Entrega 4: relatórios, views e exportação]
    D --> F[Entrega 5: consolidação e demonstração]
    E --> F
    B --> G[Privilégios, auditoria e recuperação ao longo dos ciclos]
    G --> F
    H[Kanban, Git, revisão, JavaDoc e modelos em cada entrega] -.-> C
    H -.-> D
    H -.-> E
    F --> I[Apresentação individual e avaliações]
```

| Entrega | Evidência para apresentar | Referências |
|---|---|---|
| 1: Preparação atual | Catálogo ampliado, casos de uso, mapa ágil e scripts revisados | RT04, RT05, RT07, RT09 |
| 2: Primeiro fluxo | Retirar 3 de 10, obter 7; recusar retirada de 8; persistir histórico | UC01, UC05, UC06, UC09; RF31, RF33-RF35 |
| 3: Operações | Entrada consistente e pedidos com transições/auditoria | UC08, UC10, UC16; RT11-RT12 |
| 4: Informação | Quatro relatórios com views, polimorfismo e CSV | UC11, UC15; RT02, RT08; RF37 |
| 5: Consolidação | Permissões, restore em base separada, README e modelos sincronizados | RT10, RT13-RT16 |

Cada entrega pode ocupar mais de um ciclo. A numeração indica ordem de referência, não datas. Permissões e backup são preparados desde o início; a última entrega reúne evidências.

## 1. Política do quadro

| Coluna | Condição para estar na coluna | Limite inicial |
|---|---|---|
| Backlog | Ideia ou necessidade registrada, ainda sem compromisso de execução | Sem limite; ordenar por prioridade |
| Pronto para iniciar | Objetivo, aceite, dependências e tamanho compreendidos | Até 5 cartões |
| Em andamento | Responsável trabalhando ativamente | Até 3 cartões na equipe; preferencialmente 1 por pessoa |
| Em revisão | Artefato pronto para conferência por outra pessoa | Até 2 cartões |
| Concluído | Aceite verificado e evidência vinculada | Sem limite |

Os limites são um ponto de partida ajustável. Ao atingir o limite, ajudar a concluir ou revisar antes de iniciar mais trabalho. Um bloqueio deve ser marcado no próprio cartão, com motivo e próximo passo; continua contando no limite da coluna. Não criar uma coluna de bloqueados para esconder trabalho em andamento.

O quadro pode ser reproduzido em GitHub Projects ou ferramenta acordada pela equipe. Não foram criados projetos, issues ou PRs remotos nesta etapa.

## 2. Rotina de trabalho

- No início de cada encontro, revisar em poucos minutos o que pode ser concluído, o que está bloqueado e quem precisa de ajuda.
- Uma vez por semana, ou a cada encontro se a frequência for menor, ordenar o backlog e preparar os próximos cartões.
- Ao terminar um cartão, outra pessoa confere os critérios e as evidências antes de movê-lo para concluído.
- Ao fechar uma entrega, demonstrar o resultado e discutir o que ajustar no processo.

Kanban mantém fluxo contínuo; os ciclos de planejamento e revisão são práticas complementares inspiradas em Scrum. As etapas abaixo organizam dependências e demonstrações, sem impor datas ainda desconhecidas. Os responsáveis serão escolhidos pela equipe. A autoria dos cinco integrantes consta no README, mas não se presume uma divisão de funções permanente.

## 3. Etapas propostas

| Etapa | Resultado verificável | Dependências principais |
|---|---|---|
| A: Alinhar e modelar | Escopo inicial validado, atores, regras e modelos revisados | Confirmar orientações docentes e prazo |
| B: Construir o primeiro fluxo | Cadastro/consulta e movimentação persistida em Java, com regra de saldo validada | Decisões de acesso, saldo e persistência |
| C: Ampliar o software | Compras, relatórios, views, POO e recurso adicional validado | Fluxo básico estável e modelo revisado |
| D: Consolidar e apresentar | Testes de integração, permissões, auditoria, restore, documentação e demonstração | Entregas anteriores verificadas |

Segurança de acesso, JavaDoc, Git e revisão acompanham o desenvolvimento; a etapa D consolida suas evidências.

## 4. Backlog inicial

Esta é uma proposta para transferência ao quadro real. K01-K04 e K15 já possuem material preparado, ainda dependente da revisão da equipe; não são declarados concluídos. A ordem é sugerida; cartões grandes devem ser divididos antes de entrar em andamento. “Alta” indica dependência ou necessidade para o fluxo básico, não prazo fixo.

| ID | Entrega / prioridade | Critério inicial de aceite | Dependências |
|---|---|---|---|
| K01 | Validar escopo e decisões / Alta | Equipe registra prazo, ferramentas, primeira entrega e respostas às decisões que bloqueiam seu início |: |
| K02 | Revisar casos de uso / Alta | RF01-RF39 e RNF01-RNF26 mapeados, atores acordados e fluxo UC09 revisado | K01 |
| K03 | Revisar modelos UML / Alta | Cinco tipos exigidos representados, coerentes e legíveis em formato aceito | K02 |
| K04 | Revisar modelo e integridade / Alta | Decisões sobre saldos, itens de pedido, credenciais e recebimentos registradas; DDL e migração conferidos em base descartável | K01 |
| K05 | Preparar aplicação Java e persistência / Alta | Aplicação executa e consulta uma base de desenvolvimento; instruções reproduzíveis | K01, K04 |
| K06 | Implementar acesso e cadastros essenciais / Alta | Usuário autorizado mantém dados necessários ao fluxo; operação não permitida é recusada | K05 |
| K07 | Implementar entrada e saída / Alta | Duas procedures entregues; cenários normal, saldo insuficiente, concorrência e rollback verificados | K04, K06 |
| K08 | Implementar pedidos / Média | Pedido com itens persiste e transições acordadas são respeitadas | K03, K04, K06 |
| K09 | Implementar relatórios e views / Média | Quatro relatórios conferidos com dados conhecidos, usando junções e views; período respeitado | K05, K07 |
| K10 | Demonstrar POO e revisar JavaDoc / Alta | Encapsulamento, herança e polimorfismo identificáveis no código; contratos públicos documentados | K05, K09 |
| K11 | Implementar dois triggers / Média | Cada gatilho demonstra sua regra/auditoria, sem duplicar a atualização dos saldos | K04, K07, K08 |
| K12 | Configurar privilégios de banco / Alta | Scripts criam papéis e concessões; acesso permitido e negado demonstrados | K04, K05 |
| K13 | Configurar backup e restore / Média | Backup restaurado em base separada, com consulta de conferência; política documentada | K07, K09, K11 |
| K14 | Implementar recurso adicional / Média | Recurso aprovado pelo grupo/docente demonstrado; candidato: exportação CSV | K01, K09 |
| K15 | Consolidar documentação e roteiro / Média | README reproduz execução; diagramas refletem sistema; cada critério possui evidência | K03 e entregas implementadas |
| K16 | Ensaiar e preparar avaliações / Média | Cada integrante explica sua contribuição e o fluxo integrado; autoavaliações e avaliação dos colegas preparadas conforme orientação | K15 |

K10 é uma conferência final dos conceitos; encapsulamento e documentação devem começar em K05. K12 deve estar concluído antes de disponibilizar a aplicação para uso compartilhado. K11 contém duas entregas que podem virar cartões separados. Revisar a ordem caso uma regra exija trigger antes do primeiro fluxo.

## 5. Modelo de cartão

```text
ID e título:
Objetivo / valor para o usuário:
Requisito ou critério da disciplina:
Escopo e limites:
Critérios de aceite:
Dependências:
Responsável:
Revisor:
Estado:
Bloqueio e próximo passo, se houver:
Data de início / conclusão:
Evidências: documento, commit, PR, teste ou demonstração
```

Exemplo para refinar K07:

> **Registrar saída com saldo consistente.** Como operador, quero registrar a retirada de um lote para manter o saldo e o histórico atualizados. Referências: UC09, RF11, RF17-RF21 e RNF06-RNF07. Com saldo 10, retirar 3 resulta em 7 e um movimento; retirar mais que o saldo não muda os dados; uma falha intermediária não deixa gravação parcial. Duas retiradas concorrentes não podem produzir saldo negativo. Dependências: política de saldo, autenticação, cadastros e contrato da procedure. Responsável e revisor: a definir.

## 6. Definições de pronto

**Pronto para iniciar:** cartão compreendido, com aceite observável; dependências resolvidas; dúvidas relevantes respondidas; tamanho compatível com uma entrega revisável.

**Concluído para documentação:** conteúdo revisado por outra pessoa, referências coerentes, diagramas renderizados quando aplicável e arquivo versionado.

**Concluído para implementação:** comportamento demonstrado, persistência e cenários de falha relevantes verificados, código legível e documentado, modelos atualizados quando necessário e alteração revisada e integrada no Git. Marcar um cartão concluído exige evidência; quantidade de commits não comprova qualidade.

## 7. Git e GitHub

1. Registrar o trabalho em uma issue ou cartão, relacionando UC, RF e critério da disciplina.
2. Criar uma branch curta e descritiva, por exemplo `docs/casos-de-uso` ou `feat/registrar-saida`.
3. Fazer commits pequenos com mensagens que indiquem a mudança, por exemplo `docs: detalha fluxo de saída de materiais`.
4. Abrir pull request com objetivo, comportamento entregue e evidências de validação.
5. Solicitar revisão de outro integrante e integrar após resolver os comentários.
6. Vincular o PR ao cartão e concluir somente após verificar o aceite.

O fluxo é uma convenção proposta para a equipe, não uma configuração já aplicada ao GitHub. Não versionar senhas reais, credenciais de conexão ou backups com dados pessoais. Scripts devem permitir configuração local documentada. Alterações futuras de banco devem ter histórico claro e instruções de execução, evitando perder dados de desenvolvimento inadvertidamente.

## 8. Evidências do processo ágil

Guardar o histórico real dos cartões e, em cada entrega, uma captura do quadro com data. Registrar bloqueios relevantes e decisões de replanejamento. Acompanhar quantidade de cartões concluídos por encontro/semana e tempo entre início e conclusão. Usar essas informações para ajustar limites e tamanho das tarefas, sem comparar produtividade individual por contagem de cartões.

Uma tabela de exemplo ou um quadro vazio não demonstra utilização da metodologia. A evidência acadêmica deve mostrar como o quadro orientou as atividades e as mudanças durante o projeto.

## 9. Apresentação e avaliação individual

Roteiro adaptável ao tempo disponibilizado:

1. Explicar o problema do almoxarifado e o recorte implementado.
2. Mostrar um caso de uso e sua ligação com sequência, atividades, estados e classes.
3. Demonstrar o fluxo Java com persistência, incluindo uma operação recusada.
4. Mostrar encapsulamento, herança, polimorfismo e JavaDoc no código correspondente.
5. Apresentar consultas/views, procedures, triggers, privilégios e evidência de restore.
6. Mostrar evolução do quadro, histórico Git e revisão de uma entrega.
7. Explicar limitações conhecidas e próximas melhorias.

Cada integrante deve conseguir explicar sua contribuição e como ela se conecta às demais disciplinas. Manter uma breve anotação por entrega: atividade realizada, evidência, aprendizado, dificuldade e colaboração recebida/prestada. Isso apoia apresentação, autoavaliação e avaliação dos colegas sem inventar participação ou resultados.


## 10. Registro por ciclo

| Ciclo / período | Objetivo | Cartões | Demonstração e resultado | Melhoria da retrospectiva |
|---|---|---|---|---|
| A definir | Revisar requisitos e fechar regras que bloqueiam UC09 | Selecionar entre K01-K04 | Preencher após revisão real | Escolher melhoria e responsável |

Ligar cartões a requisitos e commits. A demonstração deve usar dados coerentes; não presumir que a massa antiga já tenha saldos reconciliados. Datas dependem de prazo e disponibilidade, ainda não informados.
