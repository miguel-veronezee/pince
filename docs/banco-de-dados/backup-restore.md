# Backup e restauração

O banco de trabalho da equipe é o PostgreSQL 17 do Supabase (seção 1). A política do
PostgreSQL local em Windows, usada até 25/11/2026, continua válida para instalações
locais (seção 2).

## 1. Banco compartilhado no Supabase

### Política

| Campo | Configuração |
|---|---|
| Escopo | Schema `public` (tabelas, views, procedures, triggers, índices e histórico Flyway). Os schemas internos do Supabase (`auth`, `storage` etc.) ficam fora: não pertencem à aplicação |
| Tipo | Backup lógico com `pg_dump --format=custom --no-owner --no-acl` |
| Frequência | Diária às 20h (America/Sao_Paulo) e sempre antes de aplicar nova migração ou carga de dados |
| Responsável | Integrante que administra o projeto no Supabase; um segundo integrante executa o mesmo script como substituto |
| Credencial | Proprietário do schema (`spring.flyway.*` em `application-local.properties`, ignorado pelo Git). A conta `pince_leitor` não é usada para backup |
| Destino primário | `.local-backups/supabase/` na máquina do responsável (pasta `700`, arquivos `600`, ignorada pelo Git) |
| Segunda cópia | Cópia semanal manual do último dump e do `.sha256` para o armazenamento externo da equipe (por exemplo, Google Drive institucional). Ainda não comprovada: registrar a primeira cópia nesta página |
| Integridade | `pg_restore --list` após o dump e SHA256 gravado em arquivo separado |
| Retenção | 7 backups diários no destino primário (remoção automática pelo script) e 4 semanais na segunda cópia |
| RPO | 24 horas |
| RTO | 1 hora, incluindo criação da base, restauração e conferência |
| Ensaio de restauração | Mensal e após cada nova migração, em base isolada `pince_restore_*` descartada ao final |

O plano Free do Supabase não oferece backups gerenciados para download nem
recuperação a um ponto no tempo (PITR); por isso a política usa `pg_dump` próprio.
Projetos Free também são pausados após 7 dias sem uso, o que reforça a cópia externa.

### Scripts (macOS/Linux)

```bash
# Requer pg_dump 17+ (macOS: brew install libpq)
scripts/backup-supabase.sh
# Restaura em base NOVA pince_restore_*, confere SHA256, reaplica sql/08_acessos.sql
# e compara contagens. PINCE_RESTORE_DESCARTAR=1 remove a base ao final.
PINCE_RESTORE_DESCARTAR=1 scripts/restaurar-supabase.sh .local-backups/supabase/ARQUIVO.dump
```

Agendamento diário no macOS/Linux (`crontab -e`):

```cron
0 20 * * * cd /caminho/para/pince && scripts/backup-supabase.sh >> .local-backups/supabase/backup.log 2>&1
```

No Windows, os scripts da seção 2 aceitam o Supabase com
`-Servidor <host do session pooler> -Banco postgres -Usuario postgres.<id> -Esquema public`.

A restauração nunca sobrescreve a base de trabalho: `createdb` falha se o nome já
existir e o nome precisa começar com `pince_restore_`. Para recuperar a base de
trabalho, restaure primeiro em `pince_restore_*`, confira os dados e só então
substitua a base em uma janela combinada com a equipe.

### Evidências em 01/12/2026

| Verificação | Resultado |
|---|---|
| Backup anterior às alterações (V6, acessos, carga) | `pince-supabase-20261201-195443.dump`, índice conferido |
| Backup após as alterações | `pince-supabase-20261201-200104.dump`, índice e SHA256 conferidos |
| Restauração em `pince_restore_ensaio` no próprio Supabase | 13 s de `pg_restore` em transação única |
| Contagens produto, lote, movimentação, pedido, usuário e Flyway | Iguais entre origem e cópia |
| Acessos na cópia | `sql/08_acessos.sql` reaplicado sem erro |
| Limpeza | Base de ensaio removida ao final |

Os dumps não são enviados ao GitHub. O dump com `--no-acl` depende de
`sql/08_acessos.sql` para recuperar as concessões; as senhas dos papéis
são definidas à parte.

## 2. PostgreSQL local (Windows)

Implementação e ensaios em 25/11/2026. A segunda cópia em outro dispositivo foi
adiada pelo usuário até a preparação da hospedagem cloud.

### Política operacional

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

### Scripts

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/backup.ps1 -Servidor localhost -Banco pince -Usuario postgres
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/agendar-backup.ps1
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/restaurar-backup.ps1 -Arquivo CAMINHO_DO_DUMP
```

O backup usa formato custom, confere o catálogo e grava SHA256. A restauração
confere o hash quando disponível, cria uma base nova com prefixo `pince_restore_`,
restaura em transação e reaplica os grants. Nunca sobrescreve uma base existente.
Não use o leitor de relatórios para backup completo.

### Evidências observadas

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
