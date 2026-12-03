# Validação do projeto

## Revisão de 02/12/2026

Base: commit 6875b18 e alterações locais (JavaDoc, README e um teste). Ambiente: Windows, Java 21.0.10, Maven 3.9.16 e PostgreSQL 18.3 temporário em 127.0.0.1:55440, com a base pince_validacao_20261102 criada vazia. Os testes foram apontados para essa instância por variáveis de ambiente; o banco compartilhado da equipe não foi acessado.

| Verificação | Resultado |
|---|---|
| Suíte completa, mvn verify | 53 testes: 52 aprovados e 1 erro com a base preparada; 53 aprovados após a correção do teste |
| Teste corrigido | `FluxosIntegrationTest.viewsPreservamTotaisEFiltrosDeSaidaEConsumo` |
| JavaDoc | `javadoc -Xdoclint:all -protected` sem avisos de comentário ausente; restam avisos de estilo (construtores padrão implícitos e comentários só com `@return`) |
| Empacotamento | Não verificado: o JAR em target/ estava aberto por instâncias da aplicação em execução, e o `repackage` não conseguiu renomeá-lo |

O erro do teste decorria do commit 43bcd54 (01/12/2026), que passou a formatar os números dos relatórios no padrão brasileiro (`7,50`) na tela e no CSV. O teste ainda tentava ler o valor brasileiro diretamente como decimal e comparava as linhas do relatório com valores no formato do banco (`7.50`). A correção foi apenas no teste: ele converte o formato brasileiro e aplica a mesma formatação às linhas esperadas. O comportamento da aplicação não foi alterado. Uma execução anterior, feita antes de a base de teste existir na instância temporária, falhou em massa (41 erros); foi erro de preparação do ambiente, não do código.

## Revisão de 01/12/2026

Base: commit 40e6ee8 e alterações locais de documentação. Ambiente: Windows, Java 21.0.10, Maven 3.9.16 e PostgreSQL 18.3 temporário em 127.0.0.1:55439. A base de testes foi pince_validacao_20261102; o ambiente compartilhado da equipe não recebeu gravações desta revisão.

| Verificação | Resultado |
|---|---|
| Domínio e configuração de produção | 12 testes aprovados, sem banco |
| Suíte completa, mvn verify | 53 testes, zero falhas, zero erros, zero ignorados |
| Reexecução com runtime pince_app e Flyway postgres | Os mesmos 53 testes aprovados após aplicar sql/08_acessos.sql |
| Migrações V1–V6 em base vazia | Aplicadas durante a inicialização dos testes |
| Empacotamento | JAR gerado em target/pince-0.0.1-SNAPSHOT.jar |
| JavaDoc | HTML gerado; permanecem avisos de comentários ausentes |
| Objetos SQL no catálogo | 9 views, 4 triggers e 2 procedures |
| SELECTs de sql/07_relatorios_atuais.sql | Executados sem erro na base de documentação com dados fictícios |
| Links locais e diff | Verificador de documentação e git diff --check sem erros |

Os 12 testes iniciais fazem parte dos 53; não são somados como uma suíte adicional. A primeira execução completa utilizou o proprietário da instância descartável. Depois de aplicar os grants, a suíte foi repetida com pince_app e Flyway conectado como postgres. Consultas de privilégios confirmaram que pince_app não cria tabelas nem apaga movimentações; pince_leitor não lê usuario e pode consultar a view de pedidos. Essas verificações são locais, não uma nova conferência do Supabase.

Na segunda execução, os testes passaram, mas o empacotamento encontrou o JAR aberto pela instância usada nas capturas. Após encerrar essa instância, `mvn -B -DskipTests package` concluiu com sucesso. As edições posteriores nos arquivos Java foram de comentários e formatação, sem alteração de comportamento.

A suíte cobre autenticação, CSRF, perfis, alteração de senha, cadastros, regras de estoque, idempotência, concorrência, pedidos, recebimento parcial, consultas, CSV e preferências. Os testes verificam cenários definidos, sem substituir homologação de todos os RF, teste de carga ou avaliação completa de acessibilidade.

Logs locais, ignorados pelo Git: output/reavaliacao-testes.log, output/reavaliacao-integracao.log, output/reavaliacao-runtime-restrito.log, output/reavaliacao-grants.log, output/reavaliacao-selects.log, output/reavaliacao-package.log e output/reavaliacao-javadoc.log. Os relatórios por classe ficam em target/surefire-reports/.

## Telas

Sete capturas reais foram produzidas com Playwright na instalação temporária pince_documentacao, perfil seguro e dados fictícios. Login, início, produtos, movimentação, histórico, pedidos e relatórios foram inspecionados visualmente. As imagens estão no [catálogo de telas](../sistema/telas.md). Elas documentam a interface; não são prova de execução de todos os fluxos de escrita.

## Evidências anteriores preservadas

Os documentos antigos de etapas foram consolidados nesta página. Os resultados abaixo são registros de revisões anteriores, não novas execuções no ambiente da equipe.

| Data | Registro |
|---|---|
| 25/11/2026 | 44 testes com runtime pince_app e Flyway proprietário; imagem Docker validada com cópia restaurada, três perfis, CSV e persistência após reinício. |
| 25/11/2026 | Conferência visual em 1280×720 e 390×844, aplicação de tema/densidade e filtros dos quatro relatórios. |
| 30/11/2026 | 52 testes; organização de Java/HTML e revisão das fontes UML, incluindo ordem das gravações de estoque e estados do pedido. |
| 01/12/2026, antes desta revisão | Registro de 53 testes em base descartável do Supabase e ensaio de restauração; detalhes nas páginas de banco. |

As evidências de [privilégios](../banco-de-dados/evidencias-acessos.md) e [backup/restore](../banco-de-dados/backup-restore.md) foram mantidas porque documentam operações específicas que não são substituídas por testes Java.

## Limites e pendências

Não houve nova auditoria de segurança, teste de carga, implantação pública ou alteração de contas reais. A revisão de comentários Java preservou o comportamento das operações. JavaDoc completo, planejamento efetivamente aplicado e formato acadêmico ainda precisam de complemento. Consulte a [matriz de requisitos](conferencia-requisitos.md) para todos os critérios.
