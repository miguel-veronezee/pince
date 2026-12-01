#!/usr/bin/env bash
# Restaura um dump do PINCE em uma base NOVA e isolada (prefixo pince_restore_).
#
# Nunca sobrescreve a base de trabalho: createdb falha se o nome já existir.
# Confere o SHA256, restaura em transação única, reaplica sql/08_acessos.sql e
# compara a contagem de registros das tabelas principais.
#
# Uso: scripts/restaurar-supabase.sh ARQUIVO.dump [pince_restore_nome]
# Variáveis: PINCE_PROPRIEDADES (conexão), PINCE_RESTORE_DESCARTAR=1 (remove a base ao final).
set -euo pipefail

ARQUIVO="${1:?Informe o arquivo .dump}"
DESTINO="${2:-pince_restore_$(date +%Y%m%d_%H%M%S)}"
RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
PROPRIEDADES="${PINCE_PROPRIEDADES:-$RAIZ/application-local.properties}"
BIN="${PG_BIN:-$(command -v pg_restore >/dev/null 2>&1 && dirname "$(command -v pg_restore)" || echo /opt/homebrew/opt/libpq/bin)}"

[[ "$DESTINO" =~ ^pince_restore_[a-z0-9_]+$ ]] || {
  echo "O destino deve ser uma base nova com prefixo pince_restore_." >&2; exit 1; }

ler() { grep -E "^$1=" "$PROPRIEDADES" | tail -1 | cut -d= -f2- || true; }
URL="$(ler spring.flyway.url)"; [ -n "$URL" ] || URL="$(ler spring.datasource.url)"
USUARIO="$(ler spring.flyway.user)"; [ -n "$USUARIO" ] || USUARIO="$(ler spring.datasource.username)"
SENHA="$(ler spring.flyway.password)"; [ -n "$SENHA" ] || SENHA="$(ler spring.datasource.password)"
SEM_PREFIXO="${URL#jdbc:postgresql://}"
SERVIDOR_PORTA="${SEM_PREFIXO%%/*}"
BANCO_PARAMS="${SEM_PREFIXO#*/}"
ORIGEM="${BANCO_PARAMS%%\?*}"
export PGHOST="${SERVIDOR_PORTA%%:*}" PGPORT="${SERVIDOR_PORTA##*:}"
export PGUSER="$USUARIO" PGPASSWORD="$SENHA" PGSSLMODE=require

if [ -f "$ARQUIVO.sha256" ]; then
  ( cd "$(dirname "$ARQUIVO")" && shasum -a 256 -c "$(basename "$ARQUIVO").sha256" >/dev/null ) \
    || { echo "SHA256 divergente: restauração interrompida." >&2; exit 1; }
fi

"$BIN/createdb" --maintenance-db="$ORIGEM" "$DESTINO"
INICIO=$(date +%s)
# A base nova já possui o schema public: a entrada CREATE SCHEMA do dump é ignorada.
LISTA="$(mktemp)"; trap 'rm -f "$LISTA"' EXIT
"$BIN/pg_restore" --list "$ARQUIVO" | grep -vE '^[0-9]+; [0-9]+ [0-9]+ SCHEMA - public ' > "$LISTA"
"$BIN/pg_restore" --dbname="$DESTINO" --no-owner --no-acl --exit-on-error --single-transaction \
  --use-list="$LISTA" "$ARQUIVO"
FIM=$(date +%s)
PGOPTIONS='-c client_min_messages=warning' \
  "$BIN/psql" -X -q -v ON_ERROR_STOP=1 -d "$DESTINO" -f "$RAIZ/sql/08_acessos.sql"

CONTAGEM="SELECT 'produto', count(*) FROM produto UNION ALL SELECT 'lote', count(*) FROM lote
  UNION ALL SELECT 'movimentacao', count(*) FROM movimentacao UNION ALL SELECT 'pedido', count(*) FROM pedido
  UNION ALL SELECT 'usuario', count(*) FROM usuario UNION ALL SELECT 'flyway', count(*) FROM flyway_schema_history"
diff <("$BIN/psql" -X -At -d "$ORIGEM" -c "$CONTAGEM") <("$BIN/psql" -X -At -d "$DESTINO" -c "$CONTAGEM") \
  && echo "Contagens iguais entre $ORIGEM e $DESTINO." \
  || echo "Contagens diferentes: a origem pode ter mudado depois do backup." >&2

echo "Restauração concluída em $DESTINO ($((FIM - INICIO)) s)."
if [ "${PINCE_RESTORE_DESCARTAR:-0}" = "1" ]; then
  "$BIN/dropdb" --force --maintenance-db="$ORIGEM" "$DESTINO"
  echo "Base de ensaio $DESTINO removida."
fi
