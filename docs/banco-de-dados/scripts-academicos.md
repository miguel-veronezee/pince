# Scripts acadêmicos

Importados de E:\pince\pince\sql. Representam o esquema anterior às evoluções Java.

Essa descrição aplica-se aos scripts 01 a 05. O novo [06_dados_demonstracao.sql](../../sql/06_dados_demonstracao.sql) é uma carga opcional para o esquema atual V1 a V3. Consulte [dados e validações](dados-demonstracao.md).

Em uma base acadêmica separada, execute 01, 02, 03, opcionalmente 04 e depois 05 com `psql -v ON_ERROR_STOP=1`. O script 01 cria pince e recusa a operação se já existir; não apaga dados. Use outra instância ou ajuste o nome para não misturar com a aplicação.

Para executar o sistema, use as [migrações Flyway](../../src/main/resources/db/migration) e o [guia de execução](../guias/execucao.md). O arquivo 06_migracao_integridade.sql citado no material antigo não estava na origem. Os exemplos acadêmicos não são contas prontas para login.
