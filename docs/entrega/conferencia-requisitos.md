# Conferência dos requisitos da entrega

Reavaliação em **02/12/2026**, a partir do commit `6875b18` e das alterações locais desta revisão (JavaDoc, README e correção de um teste). Referências: enunciado fornecido pela equipe e [repositório de exemplo do professor](https://github.com/robersonjfa/bd2-exemplo-hotel).

**O projeto tem implementação funcional e todos os artefatos técnicos pedidos, agora reunidos no README.** As pendências concentram-se em evidências do planejamento (quadro Kanban com cartões reais), operação recorrente dos backups, formato acadêmico (modelo UNOESC) e atividades individuais.

Nesta avaliação, **atendido** significa que há evidência verificável para o item; **parcial** indica algo implementado ou documentado que ainda precisa de complemento; **externo** depende da equipe, do docente ou de material não disponível. A matriz não atribui notas.

## Artigo e documentação

| Exigência | Situação | Evidência ou complemento necessário |
|---|---|---|
| Modelo UNOESC e orientações ABNT | Parcial | README organizado conforme o exemplo indicado, com resumo, desenvolvimento, resultados e conclusões. O exemplo não substitui a conferência do modelo de artigo da trilha e das referências bibliográficas da equipe. |
| Atividades desenvolvidas | Parcial | README, seção 3: metodologia, linha do tempo e atividades por integrante, extraídas do histórico Git. A contribuição de um integrante não aparece nos commits e deve ser descrita por ele. |
| Telas do sistema | Atendido | README, seção 6: sete capturas reais; [catálogo completo](../sistema/telas.md). |
| Scripts de criação | Atendido | README, seção 7.4: criação do banco, tabelas principais e scripts V1–V6 embutidos; arquivos em [sql/](../../sql/) e [migrações](../../src/main/resources/db/migration/). |
| Modelo relacional | Atendido | README, seções 7.1 e 7.2: diagrama ER, relações e justificativa de normalização; [versão com atributos](../banco-de-dados/diagrama.md). |
| Diagramas UML | Atendido | README, seção 9: os cinco tipos exigidos, com imagens; [fontes PlantUML](../diagramas/modelos-software.md). |
| SELECTs dos relatórios | Atendido | README, seção 8: SELECTs com junções e sobre as views; [SQL atual](../../sql/07_relatorios_atuais.sql). |
| Dicionário de dados | Atendido | README, seção 7.3: 24 tabelas e as views; [versão com índices](../banco-de-dados/dicionario-atual.md). |
| Modelo de negócio | Atendido | README, seção 2: perfis, fluxo, regras e limites. |
| Conclusões | Atendido | README, seção 11, com resultados, dificuldades e limites observados. |
| Entrega no README em Markdown | Atendido | O README é o artigo e contém todos os tópicos, em títulos numerados, tabelas, figuras legendadas e blocos de código. A conformidade com o modelo UNOESC e a ABNT permanece no primeiro item. |

## Programação II

| Item | Peso | Situação | Evidência ou complemento necessário |
|---|---|---|---|
| 1. Implementação | 1,0 | Atendido | Cadastros, estoque, compras e relatórios; 53 testes aprovados em 02/12/2026. Isso não substitui a homologação de cada requisito com a equipe. |
| 2. Encapsulamento, herança e polimorfismo | 1,0 | Atendido | SaldoEstoque e PedidoCompra preservam estado privado; quatro classes estendem Relatorio e são utilizadas pelo contrato comum em RelatorioService. |
| 3. JavaDoc | 1,0 | Atendido | Todos os arquivos Java têm comentários em classes, construtores e métodos públicos. O gerador com `-Xdoclint:all` (API pública e protegida) não aponta mais elementos sem comentário; restam avisos de estilo, como construtores padrão implícitos e comentários só com `@return`. |
| 4. Legibilidade e convenções Java | 1,0 | Atendido | Pacotes por responsabilidade, nomes de classes/métodos coerentes e formatação consistente. Há imports curinga e SQL nos serviços como oportunidades de manutenção. |
| 5. Persistência | 1,0 | Atendido | PostgreSQL, JDBC, Flyway e transações. Fluxos de gravação e leitura exercitados em base temporária. |
| 6. Funcionalidades adicionais | 1,0 | Atendido | CSV, preferências, recebimento parcial e idempotência. A aceitação acadêmica do recurso adicional cabe ao docente. |
| 7. GitHub | 1,0 | Atendido | Histórico Git e remoto miguel-veronezee/pince conferidos; a base da revisão está em main. As alterações desta reavaliação ainda precisam ser publicadas. |
| 8. Apresentação oral | 1,0 | Externo | Cada integrante deve demonstrar e explicar sua contribuição. |
| 9. Autoavaliação | 1,0 | Externo | Preenchimento individual conforme orientação docente. |
| 10. Avaliação dos colegas | 1,0 | Externo | Depende das avaliações reais da equipe. |

## Engenharia de Software I

| Item | Peso | Situação | Evidência ou complemento necessário |
|---|---|---|---|
| 1. Casos de uso | 1,0 | Atendido | Atores e funcionalidades no [diagrama](../diagramas/casos-de-uso.svg), relacionados aos requisitos. |
| 2. Sequência | 1,0 | Atendido | Saída de estoque, recebimento de pedido e relatório. |
| 3. Atividades | 1,0 | Atendido | Movimentação e compra, com responsabilidades e fluxo transacional sequencial. |
| 4. Estados | 1,0 | Atendido | ABERTO, PENDENTE, PARCIAL, RECEBIDO e CANCELADO, coerentes com PedidoCompra. |
| 5. Classes | 1,0 | Atendido | Recorte das classes reais de domínio, serviços e relatórios; não pretende listar toda a aplicação. |
| 6. Metodologia de planejamento | 1,5 | Parcial | [Política Kanban](../planejamento/planejamento-kanban.md) disponível. Não há histórico de cartões, responsáveis, datas e revisões que comprove seu uso durante o projeto. |
| 7. Git e GitHub | 1,0 | Atendido | Mesmo histórico e remoto indicados em Programação II. |
| 8. Apresentação oral | 1,0 | Externo | Atividade individual a realizar e avaliar. |

Os pesos fornecidos para ESI somam **8,5**. A matriz preserva o enunciado, sem acrescentar pontos ou critérios.

## Banco de Dados II

| Item | Peso | Situação | Evidência ou complemento necessário |
|---|---|---|---|
| 1. Modelo lógico e normalização | 1,0 | Atendido | Modelo e dicionário atuais; dependências descritas, com redundâncias de saldo explicitadas e mantidas transacionalmente. |
| 2. SQL de relatórios, junções e views | 1,0 | Atendido | Quatro consultas de relatório na aplicação, cinco views completas em V6 e quatro views de apoio em V2. |
| 3. Criação, índices, views e constraints | 1,0 | Atendido | Migrações V1–V6 reproduzidas em PostgreSQL vazio, com PK, FK, UNIQUE, CHECK e NOT NULL. |
| 4. Usuários, grupos e privilégios | 1,0 | Atendido | [Script de acessos](../../sql/08_acessos.sql) aplicado na base temporária; 53 testes com pince_app e consultas de privilégios confirmadas. [Registros anteriores](../banco-de-dados/evidencias-acessos.md) documentam aplicação no banco compartilhado. |
| 5. Dois ou mais triggers | 1,0 | Atendido | Quatro: movimento_imutavel, auditoria_imutavel, pedido_auditoria e custo_inicial_imutavel. |
| 6. Duas stored procedures | 1,0 | Atendido | registrar_entrada e registrar_saida, chamadas pelo Java para regras de estoque. |
| 7. Política e configuração de backup/restore | 1,0 | Parcial | Política, scripts e registros de restauração existem. Faltam comprovação do agendamento para o banco compartilhado, primeira cópia externa e responsáveis identificados. |
| 8. README | 1,0 | Atendido | Organização revista segundo a referência indicada, com banco, relatórios, UML, código, execução e conclusões. |
| 9. Apresentação oral | 1,5 | Externo | Explicação individual do modelo, consultas, regras e recuperação. |

Os pesos fornecidos para BDII somam **9,5**. Eventuais critérios adicionais devem ser confirmados com o docente.

## O que falta para concluir a entrega

1. Registrar o planejamento realmente utilizado: quadro (por exemplo, GitHub Projects), cartões com responsáveis, datas, decisões e evidências, e colocar o link no README (seção 3.1). Não reconstruir retrospectivamente um processo fictício.
2. Comprovar a rotina de backup do ambiente compartilhado e a segunda cópia externa, identificando responsável e substituto.
3. Conferir o artigo com o modelo UNOESC da trilha e incluir as referências efetivamente utilizadas.
4. Completar a seção 3.3 do README com a contribuição do integrante que ainda não aparece no histórico Git.
5. Publicar as alterações revisadas no GitHub e preparar apresentação, autoavaliação e avaliação dos colegas.

Publicar a aplicação em nuvem e medir desempenho são evoluções úteis, mas não foram incluídas como exigências adicionais ao enunciado. As limitações de desempenho seguem registradas nos requisitos de qualidade do próprio projeto.

## Alcance da revisão

Foram lidos os contratos centrais Java, configurações, testes, scripts SQL, modelos e documentos. Em 02/12/2026 a suíte executou em uma instância temporária local, após a correção de um teste desatualizado em relação ao formato brasileiro dos relatórios (ver [validação](validacao-final.md)); a revisão não repetiu os ensaios operacionais no Supabase nem validou as contas da equipe. Os registros anteriores de backup e privilégios foram preservados como registros históricos, sem apresentá-los como verificações novas. Consulte [validação](validacao-final.md).
