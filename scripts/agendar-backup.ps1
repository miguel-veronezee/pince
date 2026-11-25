param(
    [string]$Nome = 'PINCE - backup diario',
    [string]$Servidor = 'localhost',
    [string]$Banco = 'pince',
    [string]$Usuario = 'postgres'
)
$ErrorActionPreference = 'Stop'
if ((Get-TimeZone).Id -ne 'E. South America Standard Time') {
    throw 'Configure o fuso de Sao Paulo antes de agendar o backup as 20h.'
}
$scriptBackup = Join-Path $PSScriptRoot 'backup.ps1'
$conta = [System.Security.Principal.WindowsIdentity]::GetCurrent().Name
$argumentos = '-NoProfile -WindowStyle Hidden -ExecutionPolicy Bypass -File "{0}" -Servidor "{1}" -Banco "{2}" -Usuario "{3}"' -f $scriptBackup, $Servidor, $Banco, $Usuario
$acao = New-ScheduledTaskAction -Execute 'powershell.exe' -Argument $argumentos
$gatilho = New-ScheduledTaskTrigger -Daily -At '20:00'
$principal = New-ScheduledTaskPrincipal -UserId $conta -LogonType Interactive -RunLevel Limited
$opcoes = New-ScheduledTaskSettingsSet -StartWhenAvailable -AllowStartIfOnBatteries -DontStopIfGoingOnBatteries -ExecutionTimeLimit (New-TimeSpan -Hours 1) -MultipleInstances IgnoreNew
Register-ScheduledTask -TaskName $Nome -Action $acao -Trigger $gatilho -Principal $principal -Settings $opcoes -Description 'Backup local PINCE enquanto o usuario estiver conectado; credenciais protegidas em pgpass.conf.' -Force | Out-Null
Write-Output "Tarefa configurada: $Nome, diariamente as 20h (Sao Paulo)."
