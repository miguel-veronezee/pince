# Executar e testar o PINCE

Use JDK 21, PostgreSQL e Maven Wrapper. No Eclipse, importe o pom.xml da raiz como projeto Maven e selecione JDK 21. A aplicação usa o perfil seguro por padrão e exige login em <http://localhost:8080>.

## Escolher o banco

Para desenvolvimento individual, crie uma base vazia chamada pince no PostgreSQL local. Para trabalhar com a equipe, utilize a conexão do banco compartilhado no Supabase, obtida com o responsável. O banco compartilhado dispensa uma instalação local do PostgreSQL, mas a aplicação Java continua executando na máquina de cada integrante.

Crie application-local.properties na raiz do projeto, ao lado do pom.xml. O arquivo é ignorado pelo Git. Exemplo local:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pince
spring.datasource.username=pince_app
spring.datasource.password=<SENHA-DA-APLICACAO>
spring.flyway.url=jdbc:postgresql://localhost:5432/pince
spring.flyway.user=<PROPRIETARIO-DO-BANCO>
spring.flyway.password=<SENHA-DO-PROPRIETARIO>
```

No Supabase, use o endereço do Session pooler fornecido pelo responsável, com sslmode=require. Os usuários costumam incluir o identificador do projeto: pince_app.<ID> para a aplicação e postgres.<ID> para o migrador. Copie os valores da conexão configurada pela equipe; não publique credenciais no repositório.

## Instalação nova

1. Crie uma base vazia. Configure temporariamente datasource e Flyway com o proprietário para preparar a instalação.
2. Defina PINCE_ADMIN_LOGIN e PINCE_ADMIN_SENHA no ambiente. A senha deve ter pelo menos 10 caracteres e no máximo 72 bytes em UTF-8.
3. Execute a aplicação: Flyway aplica V1–V6 e o primeiro administrador é criado somente se não existir outro administrador ativo. Encerre a aplicação após conferir a inicialização.
4. Aplique sql/08_acessos.sql como proprietário na base dedicada, defina as senhas dos usuários SQL fora do Git e configure o datasource com pince_app. Mantenha o Flyway com a conta proprietária.
5. Remova as variáveis do primeiro administrador e inicie novamente.

Em uma instalação existente, utilize a conta de tela fornecida pelo responsável; o provisionamento não redefine senhas. Contas de tela e contas SQL são independentes.

Não execute sql/01–05 na base da aplicação. Esses arquivos representam o esquema acadêmico inicial. Faça backup antes de migrações; em bases antigas, o baseline de versão 1 pressupõe estrutura compatível com V1. Consulte a [evolução do banco](../banco-de-dados/evolucao-banco.md).

## Iniciar

```powershell
.\mvnw.cmd spring-boot:run
```

No Linux/macOS, use ./mvnw spring-boot:run. No Eclipse, execute PinceApplication com o diretório de trabalho na raiz. A configuração padrão limita o servidor a 127.0.0.1.

Para experimentar o fluxo, cadastre categoria, unidade, localização, fornecedor, produto e lote. Registre uma entrada, confira a disponibilidade e depois faça uma saída para um setor. Consulte o histórico para identificar responsável, quantidade e valor.

O perfil demonstracao permite acesso local sem login com uma conta administrativa automática. Ele grava dados reais no banco configurado: utilize uma base separada e nunca o publique. As rotas de usuários e troca de senha ficam bloqueadas nesse perfil.

## Testes

Sem banco, execute os testes de domínio e de proteção do perfil de produção:

```powershell
.\mvnw.cmd '-Dtest=DominioTest,ProducaoConfigTest' test
```

A suíte completa exige uma base descartável chamada pince_validacao_20261102. O perfil test aponta por padrão para localhost:5432, mas variáveis de ambiente podem sobrepor a configuração. Confira **datasource e Flyway** antes de executar: nunca use a base compartilhada de trabalho como destino dos testes.

```powershell
$env:SPRING_DATASOURCE_URL='jdbc:postgresql://localhost:5432/pince_validacao_20261102'
$env:SPRING_FLYWAY_URL=$env:SPRING_DATASOURCE_URL
# Configure os usuários e senhas da base de teste no ambiente.
.\mvnw.cmd verify
```

Flyway prepara a estrutura vazia. Para executar com pince_app, aplique também os grants nessa base. Alguns cenários de concorrência confirmam transações e deixam dados sintéticos; a suíte não deve compartilhar uma base operacional. O resultado mais recente está na [validação](../entrega/validacao-final.md).

## JavaDoc

```powershell
.\mvnw.cmd javadoc:javadoc
```

Abra target/reports/apidocs/index.html. Todas as classes e os métodos públicos estão documentados. Para conferir a cobertura, execute o `javadoc` do JDK com `-Xdoclint:all -protected`; restam apenas avisos de estilo. Não versione target/.

## Dados de demonstração

O script [sql/06_dados_demonstracao.sql](../../sql/06_dados_demonstracao.sql) carrega dados fictícios (produtos PINCE-DEMO-1 a PINCE-DEMO-5, fornecedores, lotes, setores e pedidos nos cinco estados) e deve ser executado somente depois das migrações:

```powershell
psql -X -h localhost -U postgres -d pince -v ON_ERROR_STOP=1 -f sql/06_dados_demonstracao.sql
```

A carga é transacional, não duplica ao ser repetida e não apaga dados existentes. Os usuários fictícios não têm senha utilizável. Os scripts sql/01 a sql/05 são o esquema acadêmico anterior e não devem ser executados sobre a base da aplicação.

## Perfil de produção

O código está preparado para hospedagem (Dockerfile, `application-producao.properties`), mas a publicação não foi feita. Com `SPRING_PROFILES_ACTIVE=producao`, informe por variáveis de ambiente: `PINCE_DB_URL` (JDBC com TLS), `PINCE_DB_USUARIO` e `PINCE_DB_SENHA` (conta pince_app), `PINCE_MIGRADOR_USUARIO` e `PINCE_MIGRADOR_SENHA` (conta proprietária das migrações) e `PORT`. Os perfis producao e demonstracao não podem ficar ativos juntos. Aplique sql/08_acessos.sql antes de usar a conta restrita.

## Operação

Consulte [acessos SQL](../banco-de-dados/evidencias-acessos.md) e [backup e restauração](../banco-de-dados/backup-restore.md). As credenciais da conta proprietária servem às migrações; o uso normal deve permanecer com a conta restrita.
