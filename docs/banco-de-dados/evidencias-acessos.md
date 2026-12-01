# Acessos SQL verificados

## Modelo de acesso

Provisionamento em [08_acessos.sql](../../sql/08_acessos.sql), transacional e reexecutável.

| Papel | Tipo | Privilégios |
|---|---|---|
| `pince_execucao` | Grupo (NOLOGIN) | CRUD nos cadastros e pedidos; apenas `SELECT`/`INSERT` em movimentacao e auditorias (histórico imutável); `EXECUTE` nas procedures; leitura das views |
| `pince_relatorios` | Grupo (NOLOGIN) | Somente `SELECT` nas views de relatório; nenhuma tabela |
| `pince_app` | Usuário (LOGIN), membro de `pince_execucao` | Conta da aplicação em tempo de execução |
| `pince_leitor` | Usuário (LOGIN), membro de `pince_relatorios` | Consultas manuais de relatório |
| `postgres` | Proprietário | Somente Flyway (migrações), backup e restauração |

Nenhum papel da aplicação é superusuário, cria bancos ou administra papéis.
`PUBLIC` perde `CREATE` no schema e todos os privilégios em tabelas, sequências e rotinas.
No Supabase, o script também remove os acessos padrão de `anon` e `authenticated`
(papéis da API de Dados, que a aplicação não usa) e mantém o `CONNECT` de `PUBLIC`
na base, porque os serviços internos do provedor conectam nela.

## Reavaliação local em 01/12/2026

O script foi reaplicado na instância temporária PostgreSQL 18.3, porta 55439,
base `pince_validacao_20261102`. Os 53 testes passaram com `pince_app` e conexão
Flyway separada como `postgres`. Consultas `has_schema_privilege` e
`has_table_privilege` confirmaram: runtime sem CREATE em public e sem DELETE
em movimentacao; leitor sem SELECT em usuario e com SELECT em
vw_relatorio_pedidos. O ambiente foi criado exclusivamente para esta revisão.

## Registro anterior no Supabase em 01/12/2026

PostgreSQL 17.12, base `postgres`, conexão pelo session pooler com usuário `<papel>.<id-do-projeto>`.

| Conexão real | Consulta views | Lê usuario | Cria tabelas | Apaga movimentacao | Lê histórico Flyway | Executa procedures |
|---|---|---|---|---|---|---|
| pince_app | Sim | Sim, necessário para autenticação | Não | Não | Não | Sim |
| pince_leitor | Sim | Não | Não | Não | Não | Não |

`current_user` e `session_user` coincidiram com cada conta. `CREATE TABLE` (em transação
desfeita), `DELETE` com condição falsa sobre movimentacao e, para o leitor, `SELECT` em
usuario foram recusados com `permission denied`. Após o script, `anon` e `authenticated`
ficaram com **0** concessões no schema public.

A aplicação passou a conectar como `pince_app`; o Flyway usa a conta proprietária
(`spring.flyway.*`). A suíte completa (**53 testes**) passou com o runtime restrito na base
descartável `pince_validacao_20261102`, criada no mesmo cluster do Supabase e
provisionada com o mesmo script de acessos.

## Verificação local em 25/11/2026

PostgreSQL 18.3, bases `pince` e
`pince_validacao_20261102`. Provisionamento em [08_acessos.sql](../../sql/08_acessos.sql).

| Conexão real | Consulta views | Lê usuario | Cria tabelas | Apaga movimentacao | Lê histórico Flyway |
|---|---|---|---|---|---|
| pince_app | Sim | Sim, necessário para autenticação | Não | Não | Não |
| pince_leitor | Sim | Não | Não | Não | Não |

`current_user` e `session_user` coincidiram com cada conta testada. A consulta de
senhas pelo leitor, um `CREATE TABLE` transacional pelo runtime e um `DELETE`
com condição falsa sobre movimentacao foram recusados por privilégios insuficientes.
Nenhum dado foi removido. Os logs locais estão em `output/acessos-*.log`,
`output/leitor-negado.log` e `output/runtime-*-negado.log` (não versionados).

O runtime participa de `pince_execucao`; o leitor, de `pince_relatorios`.
São contas sem superusuário, criação de banco ou administração de papéis.
Flyway usa conexão própria de migrador. As 44 verificações automatizadas passaram
com runtime restrito: cadastros, entradas/saídas, compras, auditoria, relatórios,
preferências e permissões de tela. Os testes não usaram a base principal.

O perfil da tela continua verificado pelo Java. O runtime precisa ler os hashes
para autenticar e escrever nas tabelas utilizadas pelas procedures, que executam
com os privilégios do chamador. Portanto, esse modelo não obriga alguém que possua
a credencial SQL a movimentar saldo exclusivamente pelas procedures.

O script é transacional e reutiliza os papéis do cluster ao provisionar uma base
restaurada, recusando atributos de papel incompatíveis. Novas tabelas e rotinas
exigem revisar concessões. Senhas técnicas permanecem apenas em arquivos locais
ignorados ou, no futuro deploy, nos secrets do provedor.
