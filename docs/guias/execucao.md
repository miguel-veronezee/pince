# Execução e testes

## Acesso com login e demonstração opcional

Ao executar sem perfil explícito, o projeto usa `seguro` e exige login em <http://localhost:8080>. Configure o primeiro administrador conforme a seção abaixo, se necessário. Em **Mais opções → Configurações**, cada conta pode salvar preferências e o administrador pode alterar a identificação da organização. Tema e densidade são aplicados nas páginas; o nome da organização aparece no cabeçalho. A aplicação fica limitada a `127.0.0.1`.

Para demonstração local sem login, execute explicitamente com `--spring.profiles.active=demonstracao` (argumento do programa no Eclipse ou após o nome do JAR). Nesse modo, `demonstracao.local` identifica as operações; usuários e troca de senha ficam desativados. As alterações continuam gravadas no banco; não é uma simulação descartável. Não publique esse perfil. Os testes normais usam `test` e verificam login e permissões. Ao trocar a senha, a sessão é encerrada imediatamente.

Para testar: abra **Cadastros → Produtos**, preencha categoria, unidade e localização; cadastre um lote e use **Entrada / saída** para alterar a quantidade. Consulte o resultado em **Disponibilidade** ou **Consultas**. Há cadastro de fornecedores; cadastro de clientes ainda não faz parte do sistema.

Use Java 21, PostgreSQL e Maven Wrapper (ou Maven instalado). No Eclipse, importe esta raiz em **File → Import → Maven → Existing Maven Projects**, com JDK 21.

## Configuração

### Contas locais configuradas

Na base local `pince`, os dois acessos principais documentados são:

| Login | Perfil | Permissões |
|---|---|---|
| `adm` | Administrador | Todas as funções, incluindo usuários, compras, relatórios e configurações globais. Senha existente preservada. |
| `funcionario` | Funcionário (`OPERADOR`) | Consultas, histórico, movimentação de estoque, produtos, fornecedores, preferências pessoais e troca da própria senha. |

O funcionário não pode administrar usuários, alterar organização, gerir pedidos, acessar relatórios gerenciais, definir custos iniciais nem manter cadastros administrativos como categorias e setores. As restrições são verificadas no servidor, inclusive em envios POST diretos. A senha inicial foi entregue na conversa e não deve ser versionada; altere-a em **Minha senha** após entrar.

Na conferência somente de leitura de **30/11/2026**, `adm` e `funcionario` estavam ativos e com hashes BCrypt de custo 12. Também foi encontrada a conta ativa `miguelzinho`, com perfil `ADMINISTRADOR` e o mesmo formato de hash. Portanto, existem **três contas ativas**, não apenas duas. Nenhuma conta ou senha foi alterada pela revisão. A necessidade desse acesso administrativo adicional deve ser conferida pelo responsável pela instalação.

Para demonstração sem login, use uma base separada: a conta `demonstracao.local` está desativada na base de trabalho. Essa configuração de contas é local; uma instalação nova continua usando o provisionamento por variáveis de ambiente. Não há senha padrão embutida no código. Conferir o formato do hash não comprova a força ou o sigilo da senha escolhida.

Crie uma base vazia `pince`. O padrão é `localhost:5432`, usuário `postgres`. Configure `PINCE_DB_SENHA`; para outra conexão, use `SPRING_DATASOURCE_URL` e `SPRING_DATASOURCE_USERNAME`. Também é possível usar `application-local.properties`, ignorado pelo Git:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pince
spring.datasource.username=postgres
spring.datasource.password=SUA_SENHA_LOCAL
```

Para o primeiro administrador, configure `PINCE_ADMIN_LOGIN` e `PINCE_ADMIN_SENHA`, conforme a validação de UsuarioService. Não existe senha padrão. Remova essas variáveis após o provisionamento.

Execute `.\mvnw.cmd spring-boot:run`. A interface fica em <http://localhost:8080>, limitada à máquina local por padrão.

## Banco

Flyway aplica V1–V5 de `src/main/resources/db/migration` na inicialização; Hibernate não cria tabelas. Em uma base existente, faça backup e valide uma cópia antes de iniciar: o baseline versão 1 pressupõe estrutura compatível com V1. Não execute os scripts de `sql/` sobre a base da aplicação. Consulte a [evolução do banco](../banco-de-dados/evolucao-banco.md).

## Testes

```powershell
# Domínio, sem banco
.\mvnw.cmd -Dtest=DominioTest test
# Suíte completa, com PostgreSQL
.\mvnw.cmd test
```

O perfil test usa exclusivamente `pince_validacao_20261102` em localhost:5432, com as credenciais locais. Crie essa base descartável antes de executar; Flyway prepara uma base vazia. O teste de concorrência confirma gravações e mantém sua massa nessa base; os demais testes de fluxo usam rollback. Não direcione os testes para a base de trabalho.

A suíte cobre regras de negócio, autenticação, permissões, idempotência, compras, consultas e concorrência; não substitui homologação, teste de carga e restauração de backup.

## Conexões separadas

A instalação local usa `pince_app` para operações e `postgres` somente para Flyway.
O arquivo `application-local.properties`, ignorado pelo Git, contém as credenciais.
Não apague esse arquivo ao atualizar. As contas de tela `adm` e `funcionario` são
independentes dessas contas SQL.

Para uma instalação nova, aplique as migrações com o proprietário e execute
`sql/08_acessos.sql` na base dedicada. Defina as senhas fora do Git e configure
`spring.datasource.username/password` para runtime e
`spring.flyway.url/user/password` para o migrador.

O perfil `test` fixa tanto datasource quanto Flyway em `pince_validacao_20261102`.
Os grants também devem ser aplicados nessa base para executar a suíte com runtime
restrito. Nesta revisão, todos os testes passaram usando essa separação.

Consulte [backup/restore](../banco-de-dados/backup-restore.md) e
[publicação](publicacao.md) para a operação e o futuro deploy.
