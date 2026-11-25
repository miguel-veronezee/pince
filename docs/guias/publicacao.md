# Publicação do PINCE

O código está preparado para hospedagem, mas o deploy público foi adiado pelo
usuário. Não há URL cloud validada nesta entrega.

## Artefatos prontos

- `Dockerfile`: build Java 21 com Maven Wrapper, runtime JRE 21 e usuário sem root.
- `.dockerignore`: exclui credenciais, dumps, logs e guias pessoais do contexto.
- `application-producao.properties`: porta do provedor, cookies Secure/HttpOnly,
  cache de templates, logs sem debug e conexões distintas para runtime e Flyway.
- `ProducaoConfig`: interrompe inicialização se `producao` e `demonstracao`
  estiverem ativos juntos; dois testes verificam esse comportamento.
- `sql/08_acessos.sql`: papéis e concessões para a base dedicada.

```powershell
docker build -t pince:local .
```

O build foi executado com sucesso. O contêiner foi testado localmente com
PostgreSQL isolado restaurado do backup. Isso não valida DNS, TLS nem conectividade
de uma instalação pública.

## Quando conectar a hospedagem

1. Criar o PostgreSQL e anotar conexão e prazo do plano. Para preservar contas e
   dados, restaurar o backup em uma base vazia antes de iniciar Flyway.
2. Aplicar `sql/08_acessos.sql` e definir senhas técnicas fora do repositório.
3. Criar um Web Service Docker apontando para a branch testada e Dockerfile da raiz.
4. Configurar health check `/login` e as variáveis abaixo, sem carregar o arquivo
   `application-local.properties` no servidor.
5. Publicar, testar HTTPS, ambos os perfis de usuário, CSRF, relatórios, gravação e
   persistência após reinício. Fazer backup externo antes da expiração do banco.

| Variável | Conteúdo |
|---|---|
| SPRING_PROFILES_ACTIVE | producao |
| PINCE_DB_URL | JDBC PostgreSQL do provedor, com TLS |
| PINCE_DB_USUARIO | pince_app |
| PINCE_DB_SENHA | Segredo SQL de runtime |
| PINCE_MIGRADOR_USUARIO | Proprietário/migrador |
| PINCE_MIGRADOR_SENHA | Segredo SQL de migração |
| PORT | Fornecida pela hospedagem |

O login de tela não é a credencial SQL. O backup preserva as contas existentes;
não é necessário bootstrap de administrador ao restaurá-lo. A aplicação não
sincroniza automaticamente os bancos local e cloud.

O roteiro atual prevê Render para a aplicação e o banco. O plano Free do banco
expira em 30 dias, e o serviço web Free suspende após 15 minutos sem tráfego.
Confira as condições e o plano escolhido antes da criação: [Render Free](https://render.com/docs/free).
Use o [suporte a Docker](https://render.com/docs/docker) e mantenha os segredos no
painel. A segunda cópia externa de backups e a validação pública continuam pendentes.
