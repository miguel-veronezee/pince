# Validação das etapas 4 e 5

Data: 25/11/2026. Ambiente: Java 21, PostgreSQL 18.3, execução local.

## Entrega

- Etapas 1–3 preservadas, sem redefinir senhas ou contas da base principal.
- Etapa 4: CSS, login, atributos de tema/densidade em todas as páginas e contêineres de rolagem das tabelas. Mantidos início e cabeçalho já editados. A página de erro usa aparência padrão quando o tratamento da exceção não fornece preferências.
- Etapa 5: quatro relatórios consultam views; SELECTs em `sql/07_relatorios_atuais.sql`; V5 aplicada pelo Flyway em teste e na base principal.
- Oito índices previstos confirmados. Três já existiam: lote/produto, item/pedido e produto/categoria. A migração verifica sua definição antes de reutilizá-los. Os outros cinco foram criados.

## Evidências

- `./mvnw.cmd package`: 42 testes, zero falhas, zero erros, zero ignorados. O empacotamento encontrou o JAR bloqueado pela instância antiga; após encerrá-la, `./mvnw.cmd package -DskipTests` concluiu com BUILD SUCCESS, sem alteração de código entre as execuções.
- Logs locais: `output/etapas45-validacao-final.log` e `output/etapas45-package.log`.
- Testes de escrita exclusivamente em `pince_validacao_20261102`.
- Regressão compara linhas e CSVs com as consultas anteriores para os quatro relatórios, incluindo produto, setor, período vazio e dia inclusivo. Saída de 3 unidades a R$ 2,50 mantém consumo de R$ 7,50.
- Testes de configuração verificam atributos HTML de tema/densidade e nome da organização no cabeçalho, além das permissões já existentes.
- Script SQL consolidado executado sem erro na base de teste; saída em `output/etapa5-selects.log`.
- Backup anterior à V5: `.local-backups/pince_pre_v5_20261125_192110.dump`, formato custom, 107633 bytes, catálogo conferido com pg_restore --list. Não foi realizada restauração nesta etapa.
- Navegador: login em 1280×720 e 390×844; foco por Tab na senha com contorno visível e campo CSRF presente.
- Na instância isolada da base de teste, salvar escuro/compacta persistiu após navegar por início, consultas, estoque, cadastros, movimentações, pedidos e relatórios. Todas responderam HTTP 200, com largura total de 390px sem transbordamento; células compactas com padding vertical de 7px.
- Capturas locais em `output/playwright/etapa4-*.png`; login e início escuro também inspecionados visualmente.
- Aplicação principal reiniciada em http://localhost:8080, com login obrigatório. Histórico Flyway V1–V5 com sucesso.

## Limites

Não foi medida melhoria de desempenho com volume representativo. Não houve auditoria completa de acessibilidade ou teste de zoom a 200%. Etapas 6 em diante permanecem fora desta entrega; não houve commit ou push.
