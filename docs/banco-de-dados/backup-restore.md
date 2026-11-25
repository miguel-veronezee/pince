# Backup e restauração local

Implementação e ensaios em 25/11/2026. A segunda cópia em outro dispositivo foi
adiada pelo usuário até a preparação da hospedagem cloud.

## Política operacional

| Campo | Configuração |
|---|---|
| Responsável operacional | Usuário Windows que registrou a tarefa; substituto da equipe ainda a definir |
| Frequência | Diariamente às 20h, America/Sao_Paulo, e antes de alterações de estrutura |
| Tarefa Windows | `PINCE - backup diario` |
| Destino local | `.local-backups/diarios/`, ignorado pelo Git |
| Credencial | `.local-backups/pgpass.conf`, ACL restrita ao usuário e SYSTEM |
| Retenção proposta | 7 diárias e 4 semanais; revisão manual, sem exclusão automática |
| Segundo destino | Adiado explicitamente pelo usuário; não existe cópia externa comprovada |
| RPO pretendido | 24h, condicionado à execução diária bem-sucedida |
| RTO pretendido | 1h; tempo de restauração medido abaixo não equivale ao tempo total de recuperação |

A tarefa usa o token interativo do usuário, sem armazenar senha Windows. Requer
que esse usuário esteja conectado e o computador ligado. `StartWhenAvailable`
permite recuperar o horário perdido. Execução sem sessão requer reconfiguração
administrativa. O fuso Windows foi conferido como `E. South America Standard Time`.

O ensaio da tarefa em 25/11/2026 às 19h40 terminou com **LastTaskResult = 0**.
Próxima execução registrada: 25/11/2026 às 20h. Isso comprova o teste da tarefa,
não garante que execuções futuras ocorrerão.

## Scripts

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/backup.ps1 -Servidor localhost -Banco pince -Usuario postgres
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/agendar-backup.ps1
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/restaurar-backup.ps1 -Arquivo CAMINHO_DO_DUMP
```

O backup usa formato custom, confere o catálogo e grava SHA256. A restauração
confere o hash quando disponível, cria uma base nova com prefixo `pince_restore_`,
restaura em transação e reaplica os grants. Nunca sobrescreve uma base existente.
Não use o leitor de relatórios para backup completo.

## Evidências observadas

Backup da tarefa: `pince-20261125-194033-090.dump`.

SHA256: `2E4FC522446CC2E08F737779717B2D0FAB531C9BBA01AA18816E7D63A9B5704A`.

Foram restauradas bases separadas no PostgreSQL local e uma cópia isolada no Docker.
Na comparação anterior a qualquer movimentação de homologação:

| Verificação | Origem e cópia |
|---|---|
| Produtos | 10 |
| Movimentos | 16 |
| Saldo total dos produtos | 284,000 |
| Saldo total dos lotes | 284,000 |
| Divergências produto × lotes | 0 |
| Views / triggers / índices | 4 / 4 / 70 |
| Histórico Flyway | V1–V5, todas com sucesso |

No PostgreSQL isolado do Docker, `pg_restore` levou **0,556 segundo**. Esse valor
mede apenas a restauração deste banco pequeno, sem provisionamento e homologação.
A aplicação de produção iniciou com o banco restaurado. Login e quatro relatórios
com CSV funcionaram. Uma entrada de 2 e saída de 1 no lote 1 alteraram o saldo de
50 para 51 e o histórico de 16 para 18 movimentos apenas nessa cópia.

Os dumps contêm dados e hashes: não são enviados ao GitHub. O dump com `--no-acl`
depende do script de acessos para recuperar concessões; senhas dos papéis são
redefinidas separadamente. Mantenha os backups locais até existir uma segunda
cópia externa e repita o ensaio após migrar para cloud.
