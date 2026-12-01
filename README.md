# PINCE: Plataforma Integrada de Controle de Estoque

Trabalho integrado de Programação II, Engenharia de Software I e Banco de Dados II: Ciência da Computação, UNOESC.

**Autores:** André Gabriel Sikorski Boeno, Ismael Stefanello Signor, Matheus Guaresi Furlan e Miguel Veroneze Rodrigues. [Identificação acadêmica](docs/projeto/contexto-academico.md).

> Entrega em consolidação. A [conferência dos critérios](docs/entrega/conferencia-requisitos.md) identifica evidências e pendências. O modelo de artigo da trilha ainda precisa ser disponibilizado para conferir a formatação UNOESC/ABNT.

## Resumo

O PINCE é uma aplicação web para controlar materiais de almoxarifado. O sistema reúne cadastros, lotes, entradas e saídas, pedidos de compra, auditoria e relatórios. A implementação utiliza Java 21, Spring Boot, Thymeleaf e PostgreSQL, com migrações Flyway e testes automatizados. Esta entrega descreve as funcionalidades existentes e as limitações ainda identificadas.

**Palavras-chave:** almoxarifado; controle de estoque; Java; PostgreSQL.

## 1. Introdução e modelo de negócio

O controle de materiais exige conhecer saldo, localização, origem, destino e responsáveis pelas movimentações. O projeto organiza essas informações e permite acompanhar compras e consumo por setor e categoria.

O administrador gerencia usuários e dados de apoio; o operador mantém produtos, fornecedores e movimentações; o gestor acompanha compras e relatórios. Consulte o [modelo de negócio](docs/projeto/modelo-negocio.md) e o [catálogo de requisitos](docs/requisitos/requisitos.md).

## 2. Desenvolvimento

A aplicação separa controllers, serviços, domínio e consultas JDBC. SaldoEstoque e PedidoCompra encapsulam regras de negócio. Uma classe abstrata de relatório e quatro especializações demonstram herança e polimorfismo. As movimentações usam transações e procedimentos armazenados para manter os saldos de produto e lote consistentes.

Foram desenvolvidos cadastros, autenticação, permissões, compras com recebimento parcial, auditoria e exportação CSV. O [planejamento Kanban](docs/planejamento/planejamento-kanban.md) contém uma proposta de processo; a evidência de sua aplicação pela equipe ainda precisa ser registrada.

### 2.1. Telas do sistema

O [catálogo de telas](docs/sistema/telas.md) relaciona as interfaces existentes e seus arquivos. **Faltam capturas reais das telas em execução**, com legendas e descrição dos fluxos, para completar esta seção do artigo.

### 2.2. Scripts de criação da base de dados

- [Criação do banco acadêmico](sql/01_create_database.sql), [tabelas](sql/02_create_tables.sql) e [índices](sql/03_indexes.sql).
O esquema da aplicação é criado pelas migrações Flyway, aplicadas em ordem na inicialização:

| Migração | Conteúdo |
|---|---|
| [V1](src/main/resources/db/migration/V1__estrutura_base.sql) | Tabelas, chaves primárias e estrangeiras, `UNIQUE`, `CHECK` e comentários |
| [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql) | Custo médio, recebimento por item, auditoria de pedidos, triggers, procedures e views |
| [V3](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql) | Auditoria imutável do custo inicial |
| [V4](src/main/resources/db/migration/V4__configuracoes.sql) | Preferências por usuário e configuração global |
| [V5](src/main/resources/db/migration/V5__indices_consultas.sql) | Índices das consultas de relatório |
| [V6](src/main/resources/db/migration/V6__views_relatorios.sql) | Views de relatório com junções |

Os scripts de [sql/](sql/) complementam as migrações: [acessos](sql/08_acessos.sql), [relatórios](sql/07_relatorios_atuais.sql) e [dados de demonstração](sql/06_dados_demonstracao.sql). Os arquivos [01](sql/01_create_database.sql)–[05](sql/05_consultas.sql) são a versão acadêmica inicial, preservada como histórico. Consulte a [evolução do banco](docs/banco-de-dados/evolucao-banco.md) antes de usar bases existentes.

### 2.3. Modelo relacional e normalização

O [diagrama relacional atual](docs/banco-de-dados/diagrama.md) descreve produtos, fornecedores, lotes, pedidos, movimentos e auditorias. A documentação explica a separação de dependências e os saldos materializados mantidos por transações.

### 2.4. Diagramas UML

- [Casos de uso e fonte PlantUML](docs/diagramas/modelos-software.md).
- [Sequência, atividades, estados e classes](docs/diagramas/implementacao.md).

Os diagramas foram conferidos em 30/11/2026. As atividades usam PlantUML com raias; as gravações de estoque foram corrigidas para representar a execução sequencial na mesma transação.

### 2.5. SELECTs e relatórios

Os relatórios cobrem estoque mínimo, saídas por período, produtos por fornecedor e consumo por categoria/unidade. Há filtros, paginação e exportação CSV.

- [Descrição dos relatórios](docs/relatorios/relatorios.md).
- [Scripts SELECT acadêmicos](sql/05_consultas.sql).
- [Consultas usadas pela aplicação](src/main/java/br/edu/unoesc/pince/relatorio/).

As quatro consultas Java usam as views criadas em V2 com junções e preservam filtros e totais. A migração V6 acrescenta cinco views de relatório que já contêm as junções; a conta `pince_leitor` consulta esses relatórios sem acesso às tabelas. Os [SELECTs atuais](sql/07_relatorios_atuais.sql) reúnem as duas formas; a migração V5 complementa os índices.

### 2.6. Dicionário de dados

O [dicionário atual V1–V5](docs/banco-de-dados/dicionario-atual.md) contém tipos, nulabilidade, padrões, chaves, constraints, índices e descrições. O [PDF histórico](docs/historico/banco-de-dados/data_dicionary_pince.pdf) foi preservado.

### 2.7. Banco de Dados II: onde está cada critério

| Critério | Implementação | Documentação |
|---|---|---|
| 1. Modelo lógico e normalização | Diagrama ER e justificativa de 1FN, 2FN e 3FN | [Modelo relacional](docs/banco-de-dados/diagrama.md), [dicionário de dados](docs/banco-de-dados/dicionario-atual.md) |
| 2. SQL dos relatórios com junções e views | 5 relatórios; 9 views (4 em V2, 5 em V6) | [SELECTs](sql/07_relatorios_atuais.sql), [relatórios](docs/relatorios/relatorios.md) |
| 3. Criação da base, tabelas, índices, views e constraints | Migrações V1–V6: PK, FK, `UNIQUE`, `CHECK`, `NOT NULL`, índices simples, compostos e parciais | [Migrações](src/main/resources/db/migration/), [evolução](docs/banco-de-dados/evolucao-banco.md) |
| 4. Usuários, grupos e privilégios | Grupos `pince_execucao` e `pince_relatorios`; usuários `pince_app` e `pince_leitor`; `REVOKE` de `PUBLIC`, `anon` e `authenticated` | [08_acessos.sql](sql/08_acessos.sql), [evidências](docs/banco-de-dados/evidencias-acessos.md) |
| 5. Triggers | `movimento_imutavel`, `auditoria_imutavel` e `custo_inicial_imutavel` (integridade: histórico não pode ser alterado nem apagado); `pedido_auditoria` (auditoria de cada mudança de status) | [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql), [V3](src/main/resources/db/migration/V3__auditoria_custo_inicial.sql) |
| 6. Stored procedures | `registrar_entrada` (recalcula custo médio e saldos) e `registrar_saida` (recusa saldo insuficiente e lote vencido); ambas idempotentes pela chave da operação | [V2](src/main/resources/db/migration/V2__operacoes_estoque_e_auditoria.sql), [evolução](docs/banco-de-dados/evolucao-banco.md) |
| 7. Backup e restore | `pg_dump` diário do schema public, SHA256, retenção de 7 dias, RPO 24 h, RTO 1 h; restauração ensaiada em base isolada | [Política e evidências](docs/banco-de-dados/backup-restore.md), [scripts](scripts/) |

Todos esses objetos estão aplicados no banco compartilhado do Supabase (PostgreSQL 17), conferidos em 01/12/2026.

## 3. Resultados e validação

Em **01/12/2026**, a suíte completa passou com **53 testes** usando a conta restrita `pince_app` em uma base descartável do Supabase, com Flyway conectado pela conta proprietária. No mesmo dia, um backup do banco compartilhado foi restaurado em base isolada com contagens idênticas.

Em **30/11/2026**, a [revisão de estrutura, diagramas e segurança](docs/entrega/revisao-estrutura-seguranca.md) passou **52 testes** com `mvn clean verify`. HTML e Java foram reorganizados e os diagramas corrigidos; a consulta das contas locais identificou também um terceiro administrador ativo.

Na execução de 25/11/2026, **44 testes foram aprovados** usando a conta SQL restrita `pince_app`, com Flyway conectado pelo migrador. A suíte cobre domínio, autenticação, permissões, compras, concorrência, configurações, equivalência dos relatórios/CSVs e bloqueio de produção com demonstração. O JAR e a imagem Docker foram gerados. Temas e densidade são aplicados nas telas. Consulte a [validação atual](docs/entrega/validacao-final.md).

A [matriz de conferência](docs/entrega/conferencia-requisitos.md) avalia cada item do enunciado. Privilégios SQL, views, índices e backup/restauração local foram implementados e verificados. Permanecem pendentes a publicação cloud (adiada pelo usuário), uma segunda cópia externa dos backups, JavaDoc completo, capturas acadêmicas e evidências de planejamento.

## 4. Conclusões

O projeto reúne uma base funcional para controle de estoque, com regras de negócio e persistência transacional. Os testes sustentam os cenários verificados, mas não comprovam homologação completa, desempenho em produção ou atendimento integral ao enunciado. As [conclusões detalhadas](docs/projeto/conclusoes.md) registram resultados e limites sem presumir ganhos não medidos.

## Referências e materiais

O enunciado utilizado foi fornecido pelo usuário nesta revisão. O modelo UNOESC e os dados bibliográficos das fontes acadêmicas ainda devem ser incorporados conforme a trilha e as orientações docentes. Esta lista de artefatos não substitui as referências bibliográficas exigidas.

## Executar e navegar no projeto

**Acesso local:** a execução padrão usa o perfil `seguro` e exige login em <http://localhost:8080>. A página **Mais opções → Configurações** permite salvar preferências da conta e, para administradores, o nome da organização. Para usar o modo local sem login, selecione explicitamente `--spring.profiles.active=demonstracao`; esse perfil não deve ser publicado.

Consulte o [mapa da estrutura](docs/guias/estrutura-projeto.md) e o [catálogo de telas por rota](docs/sistema/telas.md) para localizar arquivos e funcionalidades.

Use JDK 21 e PostgreSQL. A preparação do banco, variáveis de conexão, primeiro administrador, execução e testes estão no [guia de execução](docs/guias/execucao.md).

### Banco compartilhado no Supabase

A equipe usa um único banco PostgreSQL no Supabase (região São Paulo), então não é preciso instalar PostgreSQL localmente. A aplicação continua rodando na máquina de cada integrante.

1. Atualize o projeto com `git pull`.
2. Crie o arquivo `application-local.properties` na raiz do projeto (mesma pasta do `pom.xml`) com o conteúdo abaixo. Peça o host, o ID do projeto e as senhas ao responsável pelo projeto no Supabase, por canal privado. A aplicação usa a conta restrita `pince_app`; a conta proprietária fica só com o Flyway:

   ```properties
   spring.datasource.url=jdbc:postgresql://<HOST-DO-SESSION-POOLER>:5432/postgres?sslmode=require
   spring.datasource.username=pince_app.<ID-DO-PROJETO>
   spring.datasource.password=<SENHA-DO-PINCE_APP>
   spring.flyway.url=jdbc:postgresql://<HOST-DO-SESSION-POOLER>:5432/postgres?sslmode=require
   spring.flyway.user=postgres.<ID-DO-PROJETO>
   spring.flyway.password=<SENHA-DO-BANCO>
   ```

3. Execute `./mvnw spring-boot:run` (macOS/Linux) ou `.\mvnw.cmd spring-boot:run` (Windows) e acesse <http://localhost:8080>. No Eclipse, rode `PinceApplication` com o diretório de trabalho na raiz do projeto.
4. Entre com a conta de tela fornecida pelo responsável. Não é necessário configurar `PINCE_ADMIN_LOGIN`/`PINCE_ADMIN_SENHA`: o administrador já existe no banco.

Cuidados:

- O `application-local.properties` é ignorado pelo Git. **Nunca versione a senha do banco** nem a envie em issues ou commits.
- As tabelas são criadas e atualizadas pelo Flyway na inicialização. Dos scripts de `sql/`, só `08_acessos.sql` (após nova migração que crie tabela ou view) e `06_dados_demonstracao.sql` foram aplicados no Supabase; não execute `01`–`05`, que recriariam o esquema acadêmico.
- Faça backup com `scripts/backup-supabase.sh` antes de qualquer migração ou carga. Veja a [política de backup](docs/banco-de-dados/backup-restore.md).
- Use a conexão **Session pooler** do painel (Connect → Direct), não a conexão direta, que exige IPv6.
- A API de Dados do Supabase fica desativada: a aplicação acessa o banco somente via JDBC.
- No plano Free, o projeto é pausado após 7 dias sem uso; reative-o pelo painel do Supabase.
- Todos compartilham os mesmos dados. Os testes automatizados (`mvnw test`) nunca apontam para a base `postgres`: use a base local descrita no guia de execução ou a base descartável `pince_validacao_20261102` do mesmo projeto Supabase, informando as conexões por variáveis de ambiente (`SPRING_DATASOURCE_URL`, `SPRING_FLYWAY_URL` etc.).

| Pasta | Finalidade |
|---|---|
| [docs/](docs/README.md) | Documentação organizada por finalidade |
| [src/](src/) | Código, telas, migrações e testes |
| [sql/](sql/) | Scripts acadêmicos de referência |

O projeto Maven fica nesta raiz. Importe o pom.xml no Eclipse; não é necessária uma pasta programacao/.

## Operação e publicação

- [Acessos SQL e evidências](docs/banco-de-dados/evidencias-acessos.md).
- [Backup diário e restauração](docs/banco-de-dados/backup-restore.md).
- [Preparação para publicação cloud](docs/guias/publicacao.md).

A aplicação local continua em <http://localhost:8080>. A imagem de produção foi validada localmente; ainda não há URL pública.
