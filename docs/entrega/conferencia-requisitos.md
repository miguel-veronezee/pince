# Conferência dos requisitos da entrega

Revisão em **12/11/2026**, com base na orientação fornecida pelo usuário, nos arquivos locais e nos resultados de testes já gerados. Esta conferência não atribui notas nem substitui a avaliação docente.

**Conclusão: a entrega ainda não atende integralmente ao enunciado.** Há implementação funcional e modelos, mas faltam evidências e requisitos de documentação, operação do banco e processo.

Legenda: **atendido** = evidência local identificada; **parcial** = existe parte da entrega; **pendente** = evidência exigida não localizada; **externo** = depende de avaliação, material ou atividade fora dos arquivos inspecionados. “Atendido” não garante nota integral.

## Artigo e documentação

| Exigência | Situação | Evidência e providência |
|---|---|---|
| Modelo de artigo UNOESC e padrões ABNT | Externo | O modelo da trilha não foi fornecido. A organização em Markdown não comprova conformidade com o modelo, citações, referências e demais orientações. |
| Descrever as atividades desenvolvidas | Parcial | O README apresenta implementação e resultados; falta relacionar atividades reais da equipe, autores, períodos e metodologia aplicada. |
| Telas do sistema | Parcial | Há templates e [catálogo de telas](../sistema/telas.md), mas não foram localizadas capturas do sistema executando. |
| Scripts de criação da base | Atendido | [Scripts acadêmicos](../../sql/) e [migrações da aplicação](../../src/main/resources/db/migration/), com finalidades distintas documentadas. |
| Diagrama relacional | Atendido | [Modelo atual](../banco-de-dados/diagrama.md), incluindo recebimentos e auditoria. |
| Diagramas UML | Parcial | Cinco tipos representados; atividades estão em fluxograma Mermaid, exigindo revisão da notação UML antes da entrega. Ver itens de Engenharia. |
| SELECTs dos relatórios | Parcial | [Exemplos SQL](../../sql/05_consultas.sql) e consultas parametrizadas nas classes Java existem, mas não coincidem integralmente. Falta consolidar scripts atuais e o uso das views. |
| Dicionário de dados | Parcial | [PDF histórico](../historico/banco-de-dados/data_dicionary_pince.pdf) e comentários SQL existem. Falta um dicionário atual completo de V1-V3, com tipos, nulabilidade, chaves, restrições e descrição das colunas. |
| Modelo de negócio | Atendido | [Descrição consolidada](../projeto/modelo-negocio.md), elaborada a partir da implementação. |
| Conclusões | Atendido | [Conclusões e limites](../projeto/conclusoes.md), sem alegações de ganhos medidos não demonstrados. |
| Entrega no README com Markdown | Parcial | README reorganizado com seções e links; capturas, dicionário atualizado, referências acadêmicas e modelo UNOESC continuam pendentes. |

## Programação II

| Item / peso | Situação | Evidência e pendência |
|---|---|---|
| 1. Implementação: 1,0 | Parcial | Cadastros, estoque, compras e relatórios existem. A suíte anterior registra 25 testes sem falhas; falta homologação integral frente aos requisitos. |
| 2. Encapsulamento, herança e polimorfismo: 1,0 | Atendido | SaldoEstoque e PedidoCompra encapsulam estado; Relatorio é abstrata, quatro classes a estendem e RelatorioService as utiliza pelo contrato comum. |
| 3. JavaDoc: 1,0 | Parcial | Existem comentários JavaDoc em algumas classes; a maioria dos métodos públicos de serviços e controllers não documenta parâmetros, retorno, exceções ou contratos. Falta geração e revisão do JavaDoc. |
| 4. Legibilidade e convenções Java: 1,0 | Parcial | Pacotes e nomes são organizados, mas vários serviços/controllers comprimem múltiplas instruções e métodos na mesma linha, com imports curinga. É necessária formatação consistente. |
| 5. Persistência: 1,0 | Atendido | PostgreSQL, JdbcTemplate, transações e Flyway; testes de integração cobrem gravações e leituras. |
| 6. Recursos adicionais: 1,0 | Atendido | Exportação CSV, idempotência por UUID, recebimento parcial e auditoria implementados. A aceitação do recurso como adicional cabe ao docente. |
| 7. Versionamento GitHub: 1,0 | Parcial | Remoto configurado para ssismael/pince. A branch local main não possui commits; os arquivos estão preparados ou modificados localmente. Publicação e histórico remoto não foram verificados. |
| 8. Apresentação oral individual: 1,0 | Externo | Depende de apresentação de cada integrante. |
| 9. Autoavaliação: 1,0 | Externo | Não há evidência preenchida; depende de cada integrante e do formulário docente. |
| 10. Avaliação dos colegas: 1,0 | Externo | Não há evidência preenchida; depende das avaliações reais. |

## Engenharia de Software I

| Item / peso | Situação | Evidência e pendência |
|---|---|---|
| 1. Casos de uso: 1,0 | Atendido | [Fonte PlantUML](../diagramas/casos-de-uso.puml), visualização SVG e requisitos. Conferir cobertura final dos RF com a equipe. |
| 2. Sequência: 1,0 | Atendido | Sequências de saída e relatório nos [modelos atuais](../diagramas/implementacao.md). |
| 3. Atividades: 1,0 | Parcial | Existe fluxo da movimentação, mas em notação de fluxograma; falta diagrama de atividades UML revisado, com nós e responsabilidades apropriados. |
| 4. Estados: 1,0 | Atendido | Ciclo de PedidoCompra com estados e transições implementadas. |
| 5. Classes: 1,0 | Atendido | Classes reais de domínio e hierarquia de relatórios; modelo é um recorte, não todas as classes da aplicação. |
| 6. Metodologia de planejamento: 1,5 | Parcial | [Plano Kanban](../planejamento/planejamento-kanban.md) existe, mas declara ser proposta. Faltam cartões reais, responsáveis, datas, revisões e retrospectivas. |
| 7. Git e GitHub: 1,0 | Parcial | Mesma pendência de histórico e publicação descrita em Programação II. |
| 8. Apresentação individual: 1,0 | Externo | Depende de realização e avaliação docente. |

Os pesos de Engenharia fornecidos somam **8,5**. Confirmar se há critério complementar no enunciado completo; não redistribuir os pesos por conta própria.

## Banco de Dados II

| Item / peso | Situação | Evidência e pendência |
|---|---|---|
| 1. Modelo relacional e normalização: 1,0 | Atendido | Modelo e explicação de dependências; saldos e custos armazenados são redundâncias deliberadas, mantidas transacionalmente. |
| 2. Relatórios com junções e views: 1,0 | Parcial | Os quatro relatórios usam JOINs. V2 cria quatro views, mas as classes Relatorio* consultam diretamente tabelas; a mera existência das views não comprova seu uso nos relatórios. |
| 3. Scripts, índices, views e constraints: 1,0 | Parcial | V1-V3 têm estrutura, constraints e views. Índices acadêmicos estão em sql/03_indexes.sql; a migração V2 cria um índice explícito de auditoria, além dos índices implícitos de PK/UNIQUE. Falta revisar a cobertura dos índices na base efetivamente usada pela aplicação. |
| 4. Usuários, grupos e privilégios: 1,0 | Pendente | Não foram encontrados CREATE ROLE/USER ou GRANT/REVOKE nos scripts. Perfis da aplicação não substituem papéis e concessões SQL. A conexão padrão usa postgres. |
| 5. Dois ou mais triggers: 1,0 | Atendido | V2: movimento_imutavel, auditoria_imutavel e pedido_auditoria. V3: custo_inicial_imutavel. Total: quatro definições de trigger. |
| 6. Duas stored procedures: 1,0 | Atendido | registrar_entrada e registrar_saida em V2, chamadas pelo Java. |
| 7. Política e configuração de backup/restore: 1,0 | Pendente | Não foram localizados scripts operacionais, frequência, retenção, destino, responsáveis e evidência de restauração validada. Orientação genérica de fazer backup não atende ao item. |
| 8. README: 1,0 | Parcial | Estrutura de entrega organizada; conclusão depende dos artefatos ainda ausentes e do modelo da instituição. |
| 9. Apresentação individual: 1,5 | Externo | Depende da apresentação. |

Os pesos de Banco de Dados fornecidos somam **9,5**. Confirmar eventual item complementar com o docente.

## Prioridades para concluir

1. Obter o modelo UNOESC e conferir o enunciado completo, referências e pesos.
2. Implementar e demonstrar papéis/privilégios SQL e backup/restauração em base separada.
3. Integrar as views aos relatórios, consolidar os SELECTs atuais e revisar índices via migração nova.
4. Completar JavaDoc e formatar o código sem alterar o comportamento.
5. Atualizar o dicionário, produzir capturas reais das telas e revisar a notação de atividades UML.
6. Registrar o processo realmente executado, consolidar commits e verificar a publicação no GitHub.
7. Preparar apresentação e avaliações individuais com contribuições reais.

## Limites desta conferência

A reorganização desta etapa alterou somente documentação. Foram consultados resultados existentes de 25 testes aprovados, sem nova execução. Não houve publicação no GitHub, mudança de privilégios no banco, backup ou restauração. O modelo UNOESC não estava disponível; não se declara conformidade ABNT.
