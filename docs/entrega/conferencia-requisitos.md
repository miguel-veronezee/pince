# Conferência dos requisitos da entrega

Revisão inicial em **12/11/2026**, atualizada nesta revisão em **30/11/2026**. Evidências atuais: [validação final](validacao-final.md). Esta conferência não atribui notas nem substitui a avaliação docente.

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
| Diagramas UML | Atendido | Cinco tipos em PlantUML conferidos com o código; SVG e PNG regenerados. Ver [revisão de estrutura e segurança](revisao-estrutura-seguranca.md). |
| SELECTs dos relatórios | Atendido | [Consultas atuais](../../sql/07_relatorios_atuais.sql), views e equivalência de filtros/CSVs verificadas. |
| Dicionário de dados | Atendido | [Dicionário V1–V5](../banco-de-dados/dicionario-atual.md) com tipos, nulabilidade, padrões, chaves, restrições, índices e descrições; PDF histórico preservado. |
| Modelo de negócio | Atendido | [Descrição consolidada](../projeto/modelo-negocio.md), elaborada a partir da implementação. |
| Conclusões | Atendido | [Conclusões e limites](../projeto/conclusoes.md), sem alegações de ganhos medidos não demonstrados. |
| Entrega no README com Markdown | Parcial | README reorganizado com seções e links; capturas, referências acadêmicas e modelo UNOESC continuam pendentes. |

## Programação II

| Item / peso | Situação | Evidência e pendência |
|---|---|---|
| 1. Implementação: 1,0 | Parcial | Cadastros, estoque, compras e relatórios existem. A suíte atual registra 52 testes sem falhas; falta homologação integral frente aos requisitos. |
| 2. Encapsulamento, herança e polimorfismo: 1,0 | Atendido | SaldoEstoque e PedidoCompra encapsulam estado; Relatorio é abstrata, quatro classes a estendem e RelatorioService as utiliza pelo contrato comum. |
| 3. JavaDoc: 1,0 | Parcial | Existem comentários JavaDoc em algumas classes; a maioria dos métodos públicos de serviços e controllers não documenta parâmetros, retorno, exceções ou contratos. Falta geração e revisão do JavaDoc. |
| 4. Legibilidade e convenções Java: 1,0 | Atendido | Java formatado; consultas no pacote consulta, controllers em web e HTML agrupados por funcionalidade. Convenções em .editorconfig; imports curinga preexistentes permanecem. |
| 5. Persistência: 1,0 | Atendido | PostgreSQL, JdbcTemplate, transações e Flyway; testes de integração cobrem gravações e leituras. |
| 6. Recursos adicionais: 1,0 | Atendido | Exportação CSV, idempotência por UUID, recebimento parcial e auditoria implementados. A aceitação do recurso como adicional cabe ao docente. |
| 7. Versionamento GitHub: 1,0 | Parcial | Remoto atual miguel-veronezee/pince; branch melhoria/etapas-4-a-10 com mudanças revisadas. O histórico não substitui evidência de participação dos integrantes. |
| 8. Apresentação oral individual: 1,0 | Externo | Depende de apresentação de cada integrante. |
| 9. Autoavaliação: 1,0 | Externo | Não há evidência preenchida; depende de cada integrante e do formulário docente. |
| 10. Avaliação dos colegas: 1,0 | Externo | Não há evidência preenchida; depende das avaliações reais. |

## Engenharia de Software I

| Item / peso | Situação | Evidência e pendência |
|---|---|---|
| 1. Casos de uso: 1,0 | Atendido | [Fonte PlantUML](../diagramas/casos-de-uso.puml), visualização SVG e requisitos. Conferir cobertura final dos RF com a equipe. |
| 2. Sequência: 1,0 | Atendido | Sequências de saída e relatório nos [modelos atuais](../diagramas/implementacao.md). |
| 3. Atividades: 1,0 | Atendido | Fontes PlantUML de movimentação e compra com raias; fluxo sequencial corrigido conforme as procedures. |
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
| 2. Relatórios com junções e views: 1,0 | Atendido | Quatro relatórios Java com views e JOINs (equivalência testada) e cinco views de relatório com junções em V6, consultáveis pelo leitor. |
| 3. Scripts, índices, views e constraints: 1,0 | Atendido | V1–V6 aplicadas no Supabase, índices legados conferidos e cinco novos índices aplicados; sem alegação de ganho de desempenho não medido. |
| 4. Usuários, grupos e privilégios: 1,0 | Atendido | [Evidências de acessos](../banco-de-dados/evidencias-acessos.md): grupos e usuários aplicados no Supabase em 01/12/2026, runtime `pince_app` em uso, Flyway com conta proprietária, `anon`/`authenticated` sem acesso. |
| 5. Dois ou mais triggers: 1,0 | Atendido | V2: movimento_imutavel, auditoria_imutavel e pedido_auditoria. V3: custo_inicial_imutavel. Total: quatro definições de trigger. |
| 6. Duas stored procedures: 1,0 | Atendido | registrar_entrada e registrar_saida em V2, chamadas pelo Java. |
| 7. Política e configuração de backup/restore: 1,0 | Atendido | [Política, scripts e ensaio no Supabase](../banco-de-dados/backup-restore.md) em 01/12/2026: backup do schema public com SHA256 e restauração isolada com contagens idênticas. Falta registrar a primeira segunda cópia externa e ativar o agendamento na máquina do responsável. |
| 8. README: 1,0 | Atendido | README com mapa dos critérios de Banco de Dados II (seção 2.7), migrações V1–V6 e guia do Supabase. Formatação UNOESC depende do modelo da instituição. |
| 9. Apresentação individual: 1,5 | Externo | Depende da apresentação. |

Os pesos de Banco de Dados fornecidos somam **9,5**. Confirmar eventual item complementar com o docente.

## Prioridades para concluir

1. Obter o modelo UNOESC e conferir o enunciado completo, referências e pesos.
2. Definir segunda cópia externa dos backups e responsável substituto.
3. Conectar a hospedagem e validar a URL HTTPS quando o deploy for retomado.
4. Completar JavaDoc dos contratos públicos; a formatação foi aplicada nesta revisão.
5. Produzir capturas reais das telas; dicionário atualizado e atividades UML revisadas.
6. Registrar o processo realmente executado, consolidar commits e verificar a publicação no GitHub.
7. Preparar apresentação e avaliações individuais com contribuições reais.

## Limites desta conferência

A revisão inicial de 12/11 foi documental. Em 25/11 foram implementadas e validadas as etapas descritas na validação final. O modelo UNOESC segue indisponível; não se declara conformidade ABNT.
