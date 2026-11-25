# Acessos SQL verificados

Verificação local em 25/11/2026, PostgreSQL 18.3, bases `pince` e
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
