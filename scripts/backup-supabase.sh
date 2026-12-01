#!/usr/bin/env bash
# Backup lógico do schema public do banco PINCE no Supabase (macOS/Linux).
#
# Lê a conexão do proprietário (Flyway) em application-local.properties, que é
# ignorado pelo Git. Gera um dump em formato custom, confere o índice com
# pg_restore --list, grava o SHA256 e aplica a retenção da política.
#
# Uso: scripts/backup-supabase.sh [diretorio-destino]
# Requer pg_dump/pg_restore 17 ou superior (macOS: brew install libpq).
set -euo pipefail

RAIZ="$(cd "$(dirname "$0")/.." && pwd)"
PROPRIEDADES="${PINCE_PROPRIEDADES:-$RAIZ/application-local.properties}"
DESTINO="${1:-$RAIZ/.local-backups/supabase}"
RETENCAO_DIAS="${PINCE_RETENCAO_DIAS:-7}"
BIN="${PG_BIN:-$(command -v pg_dump >/dev/null 2>&1 && dirname "$(command -v pg_dump)" || echo /opt/homebrew/opt/libpq/bin)}"

ler() { grep -E "^$1=" "$PROPRIEDADES" | tail -1 | cut -d= -f2- || true; }

[ -f "$PROPRIEDADES" ] || { echo "Arquivo de conexão não encontrado: $PROPRIEDADES" >&2; exit 1; }
URL="$(ler spring.flyway.url)"; [ -n "$URL" ] || URL="$(ler spring.datasource.url)"
USUARIO="$(ler spring.flyway.user)"; [ -n "$USUARIO" ] || USUARIO="$(ler spring.datasource.username)"
SENHA="$(ler spring.flyway.password)"; [ -n "$SENHA" ] || SENHA="$(ler spring.datasource.password)"

SEM_PREFIXO="${URL#jdbc:postgresql://}"
SERVIDOR_PORTA="${SEM_PREFIXO%%/*}"
BANCO_PARAMS="${SEM_PREFIXO#*/}"
export PGHOST="${SERVIDOR_PORTA%%:*}"
export PGPORT="${SERVIDOR_PORTA##*:}"
export PGDATABASE="${BANCO_PARAMS%%\?*}"
export PGUSER="$USUARIO"
export PGPASSWORD="$SENHA"
export PGSSLMODE=require

mkdir -p "$DESTINO"
chmod 700 "$DESTINO"
MARCA="$(date +%Y%m%d-%H%M%S)"
ARQUIVO="$DESTINO/pince-supabase-$MARCA.dump"

# Somente o schema da aplicação: auth, storage e demais schemas pertencem ao Supabase.
"$BIN/pg_dump" --schema=public --format=custom --no-owner --no-acl --file="$ARQUIVO"
"$BIN/pg_restore" --list "$ARQUIVO" >/dev/null
( cd "$DESTINO" && shasum -a 256 "$(basename "$ARQUIVO")" > "$(basename "$ARQUIVO").sha256" )
chmod 600 "$ARQUIVO" "$ARQUIVO.sha256"

# Retenção: remove apenas dumps deste script mais antigos que o limite.
find "$DESTINO" -maxdepth 1 -name 'pince-supabase-*.dump*' -mtime +"$RETENCAO_DIAS" -print -delete

echo "Backup criado e índice conferido: $ARQUIVO"
