# Execução e testes

## Acesso direto para demonstração

Ao executar sem perfil explícito, o projeto usa `demonstracao`: abre diretamente em <http://localhost:8080>, sem login, com acesso a cadastros, compras, relatórios e estoque. O usuário técnico `demonstracao.local` identifica as operações no histórico. As alterações são gravadas no banco configurado; não é uma simulação descartável. A aplicação fica limitada a `127.0.0.1`.

As telas de usuários e troca de senha ficam desativadas nesse modo. A autenticação original foi preservada. Para reativá-la, execute com `--spring.profiles.active=seguro` (argumento do programa no Eclipse ou após o nome do JAR). Configure o primeiro administrador conforme a seção abaixo, se necessário. Os testes normais usam o perfil `test` e continuam verificando login e permissões.

Para testar: abra **Cadastros → Produtos**, preencha categoria, unidade e localização; cadastre um lote e use **Entrada / saída** para alterar a quantidade. Consulte o resultado em **Disponibilidade** ou **Consultas**. Há cadastro de fornecedores; cadastro de clientes ainda não faz parte do sistema.

Use Java 21, PostgreSQL e Maven Wrapper (ou Maven instalado). No Eclipse, importe esta raiz em **File → Import → Maven → Existing Maven Projects**, com JDK 21.

## Configuração

Crie uma base vazia `pince`. O padrão é `localhost:5432`, usuário `postgres`. Configure `PINCE_DB_SENHA`; para outra conexão, use `SPRING_DATASOURCE_URL` e `SPRING_DATASOURCE_USERNAME`. Também é possível usar `application-local.properties`, ignorado pelo Git:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/pince
spring.datasource.username=postgres
spring.datasource.password=SUA_SENHA_LOCAL
```

Para o primeiro administrador, configure `PINCE_ADMIN_LOGIN` e `PINCE_ADMIN_SENHA`, conforme a validação de UsuarioService. Não existe senha padrão. Remova essas variáveis após o provisionamento.

Execute `.\mvnw.cmd spring-boot:run`. A interface fica em <http://localhost:8080>, limitada à máquina local por padrão.

## Banco

Flyway aplica V1-V3 de `src/main/resources/db/migration` na inicialização; Hibernate não cria tabelas. Em uma base existente, faça backup e valide uma cópia antes de iniciar: o baseline versão 1 pressupõe estrutura compatível com V1. Não execute os scripts de `sql/` sobre a base da aplicação. Consulte a [evolução do banco](../banco-de-dados/evolucao-banco.md).

## Testes

```powershell
# Domínio, sem banco
.\mvnw.cmd -Dtest=DominioTest test
# Suíte completa, com PostgreSQL
.\mvnw.cmd test
```

O perfil test usa exclusivamente `pince_validacao_20261102` em localhost:5432, com as credenciais locais. Crie essa base descartável antes de executar; Flyway prepara uma base vazia. O teste de concorrência confirma gravações e mantém sua massa nessa base; os demais testes de fluxo usam rollback. Não direcione os testes para a base de trabalho.

A suíte cobre regras de negócio, autenticação, permissões, idempotência, compras, consultas e concorrência; não substitui homologação, teste de carga e restauração de backup.
