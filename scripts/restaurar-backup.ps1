param(
    [Parameter(Mandatory=$true)][string]$Arquivo,
    [string]$Servidor = 'localhost',
    [string]$Usuario = 'postgres',
    [string]$BancoDestino,
    [int]$Porta = 5432,
    [string]$Bin = 'C:\Program Files\PostgreSQL\18\bin',
    [string]$ArquivoSenha
)
$ErrorActionPreference = 'Stop'
if (!$BancoDestino) { $BancoDestino = 'pince_restore_' + (Get-Date -Format 'yyyyMMdd_HHmmss') }
if ($BancoDestino -notmatch '^pince_restore_[a-z0-9_]+$') {
    throw 'O destino deve ser uma base nova com prefixo pince_restore_.'
}
if (!$ArquivoSenha) { $ArquivoSenha = Join-Path $PSScriptRoot '../.local-backups/pgpass.conf' }
$env:PGPASSFILE = (Resolve-Path -LiteralPath $ArquivoSenha).Path
$arquivoResolvido = (Resolve-Path -LiteralPath $Arquivo).Path
$hash = (Get-FileHash -LiteralPath $arquivoResolvido -Algorithm SHA256).Hash
if (Test-Path -LiteralPath "$arquivoResolvido.sha256") {
    $esperado = ((Get-Content -LiteralPath "$arquivoResolvido.sha256" -Raw).Trim() -split '\s+')[0]
    if ($hash -ne $esperado) { throw 'SHA256 divergente: restauração interrompida.' }
}
# createdb falha caso o nome exista. Nunca limpar ou sobrescrever uma base existente.
& "$Bin\createdb.exe" --no-password --host=$Servidor --port=$Porta --username=$Usuario $BancoDestino
if ($LASTEXITCODE -ne 0) { throw 'Não foi possível criar uma base nova; nenhuma restauração executada.' }
$relogio = [Diagnostics.Stopwatch]::StartNew()
# A base nova já possui o schema public; dumps com --schema=public trazem CREATE SCHEMA public.
$lista = [IO.Path]::GetTempFileName()
& "$Bin\pg_restore.exe" --list $arquivoResolvido |
    Where-Object { $_ -notmatch '^\d+; \d+ \d+ SCHEMA - public ' } |
    Set-Content -LiteralPath $lista -Encoding ASCII
& "$Bin\pg_restore.exe" --no-password --host=$Servidor --port=$Porta --username=$Usuario --dbname=$BancoDestino --no-owner --no-acl --exit-on-error --single-transaction "--use-list=$lista" $arquivoResolvido
$codigoRestauracao = $LASTEXITCODE
Remove-Item -LiteralPath $lista -ErrorAction SilentlyContinue
if ($codigoRestauracao -ne 0) { throw 'Restauração falhou. A base isolada foi preservada para diagnóstico.' }
$relogio.Stop()
$env:PGOPTIONS = '-c client_min_messages=warning'
& "$Bin\psql.exe" -X --no-password --host=$Servidor --port=$Porta --username=$Usuario --dbname=$BancoDestino -v ON_ERROR_STOP=1 -f (Join-Path $PSScriptRoot '../sql/08_acessos.sql')
if ($LASTEXITCODE -ne 0) { throw 'Dados restaurados, mas a configuração de acessos falhou.' }
[pscustomobject]@{
    Banco = $BancoDestino
    Backup = [IO.Path]::GetFileName($arquivoResolvido)
    SHA256 = $hash
    SegundosRestauracao = [Math]::Round($relogio.Elapsed.TotalSeconds, 3)
}
