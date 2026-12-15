# start.ps1 と stop.ps1 で共通の設定と関数
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$runtimeDir = Join-Path $projectRoot '.runtime'
$jar = Join-Path $projectRoot 'target\todo-spring-0.0.1-SNAPSHOT.jar'
$port = 8080
$appUrl = "http://localhost:$port/"
$checkUrl = "http://127.0.0.1:$port/tasks"

# このプロジェクトのアプリとして動いている java.exe を探す
function Get-AppProcesses {
    @(Get-CimInstance Win32_Process -Filter "Name='java.exe'" | Where-Object {
        $commandLine = [string]$_.CommandLine
        $commandLine.ToLowerInvariant().Contains($jar.ToLowerInvariant()) -or
            $commandLine.Contains('com.example.todo.TodoSpringApplication')
    })
}

function Test-PortInUse {
    [bool](Get-NetTCPConnection -State Listen -LocalPort $port -ErrorAction SilentlyContinue)
}

# アプリを止めて、ポートが空くまで待つ
function Stop-App {
    foreach ($process in Get-AppProcesses) {
        Stop-Process -Id $process.ProcessId -Force -ErrorAction SilentlyContinue
        Wait-Process -Id $process.ProcessId -Timeout 10 -ErrorAction SilentlyContinue
    }
    $deadline = (Get-Date).AddSeconds(10)
    while ((Test-PortInUse) -and (Get-Date) -lt $deadline) { Start-Sleep -Milliseconds 300 }
    Remove-Item -LiteralPath (Join-Path $runtimeDir 'app.pid') -ErrorAction SilentlyContinue
}
