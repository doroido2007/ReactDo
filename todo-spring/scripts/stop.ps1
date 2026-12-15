. "$PSScriptRoot\common.ps1"

if (@(Get-AppProcesses).Count -eq 0) {
    Write-Host 'todoリストは起動していません。'
    exit 0
}
Stop-App
if (Test-PortInUse) { throw "ポート $port がまだ使われています。" }
Write-Host 'todoリストを止めました。'
