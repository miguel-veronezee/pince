param(
    [Parameter(Mandatory=$true)][string]$Servidor,
    [Parameter(Mandatory=$true)][string]$Banco,
    [Parameter(Mandatory=$true)][string]$Usuario,
    [string]$Bin = 'C:\Program Files\PostgreSQL\18\bin',
    [string]$Destino,
    [int]$Porta = 5432,
    [string]$ArquivoSenha,
    # Supabase: use -Esquema public para não copiar os schemas internos do provedor.
    [string]$Esquema
)
$ErrorActionPreference = 'Stop'
if (!$Destino) { $Destino = Join-Path $PSScriptRoot '../.local-backups/diarios' }
if (!$ArquivoSenha) { $ArquivoSenha = Join-Path $PSScriptRoot '../.local-backups/pgpass.conf' }
if (Test-Path -LiteralPath $ArquivoSenha) {
    $env:PGPASSFILE = (Resolve-Path -LiteralPath $ArquivoSenha).Path
}
New-Item -ItemType Directory -Path $Destino -Force | Out-Null
$raizBackup = (Resolve-Path -LiteralPath $Destino).Path
$marca = Get-Date -Format 'yyyyMMdd-HHmmss-fff'
$arquivo = Join-Path $raizBackup "pince-$marca.dump"
$argumentos = @("--host=$Servidor", "--port=$Porta", "--username=$Usuario", "--dbname=$Banco",
    '--format=custom', '--no-owner', '--no-acl', '--no-password', "--file=$arquivo")
if ($Esquema) { $argumentos += "--schema=$Esquema" }
& "$Bin\pg_dump.exe" @argumentos
if ($LASTEXITCODE -ne 0) { throw 'Falha no pg_dump. O arquivo não deve ser considerado backup válido.' }
& "$Bin\pg_restore.exe" --list $arquivo | Out-Null
if ($LASTEXITCODE -ne 0) { throw 'Arquivo de backup não pôde ser lido.' }
$hash = Get-FileHash -LiteralPath $arquivo -Algorithm SHA256
"$($hash.Hash)  $([IO.Path]::GetFileName($arquivo))" |
    Set-Content -LiteralPath "$arquivo.sha256" -Encoding UTF8
Write-Output "Backup criado e índice conferido: $arquivo"
