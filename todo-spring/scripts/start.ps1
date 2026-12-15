param([switch]$NoBrowser)
. "$PSScriptRoot\common.ps1"

if (-not (Get-Command java.exe -ErrorAction SilentlyContinue)) {
    throw 'Java が見つかりません。Java 17 以上をインストールしてください。'
}

# すでに動いていれば、止めてから起動し直す（変更したコードを反映するため）
if (@(Get-AppProcesses).Count -gt 0) {
    Write-Host '起動中のtodoリストを止めて、起動し直します。'
    Stop-App
}
if (Test-PortInUse) {
    throw "ポート $port は別のアプリが使っています。そのアプリを止めてから、もう一度実行してください。"
}

# ソースがJARより新しければ、作り直す
$sources = @(Get-ChildItem -LiteralPath (Join-Path $projectRoot 'src\main') -Recurse -File) + @(Get-Item -LiteralPath (Join-Path $projectRoot 'pom.xml'))
$needBuild = -not (Test-Path -LiteralPath $jar)
if (-not $needBuild) {
    $jarTime = (Get-Item -LiteralPath $jar).LastWriteTimeUtc
    $needBuild = @($sources | Where-Object { $_.LastWriteTimeUtc -gt $jarTime }).Count -gt 0
}
if ($needBuild) {
    Write-Host 'アプリを組み立てています。初回は、必要なライブラリのダウンロードに数分かかります。'
    Push-Location $projectRoot
    try { & (Join-Path $projectRoot 'mvnw.cmd') -q -DskipTests package } finally { Pop-Location }
    if ($LASTEXITCODE -ne 0) { throw 'アプリの組み立てに失敗しました。上のメッセージを確認してください。' }
    # Spring Boot はJARの日付を1980年に固定するので、次回の比べる基準として今の時刻にしておく
    (Get-Item -LiteralPath $jar).LastWriteTime = Get-Date
}

# 画面を出さずに起動し、ログは .runtime フォルダに書く
New-Item -ItemType Directory -Path $runtimeDir -Force | Out-Null
$javaTmp = Join-Path $runtimeDir 'java-tmp'
New-Item -ItemType Directory -Path $javaTmp -Force | Out-Null
$log = Join-Path $runtimeDir 'app.log'
$errorLog = Join-Path $runtimeDir 'app-error.log'
$process = Start-Process -FilePath 'java.exe' -WorkingDirectory $projectRoot -WindowStyle Hidden -PassThru `
    -ArgumentList @("`"-Djdk.net.unixdomain.tmpdir=$javaTmp`"", '-jar', "`"$jar`"") `
    -RedirectStandardOutput $log -RedirectStandardError $errorLog
Set-Content -LiteralPath (Join-Path $runtimeDir 'app.pid') -Value $process.Id

Write-Host '起動を待っています...'
$ready = $false
$deadline = (Get-Date).AddSeconds(90)
while ((Get-Date) -lt $deadline -and -not $process.HasExited) {
    try {
        Invoke-WebRequest -Uri $checkUrl -UseBasicParsing -TimeoutSec 2 | Out-Null
        $ready = $true
        break
    } catch {
        Start-Sleep -Milliseconds 500
    }
}
if (-not $ready) {
    Stop-App
    Write-Host '--- ログの最後 ---'
    Get-Content -LiteralPath $log, $errorLog -Tail 15 -ErrorAction SilentlyContinue
    throw "起動できませんでした。ログは $runtimeDir にあります。"
}

Write-Host "todoリストを起動しました: $appUrl"
Write-Host '止めるときは stop.bat を実行してください。'
if (-not $NoBrowser) { Start-Process $appUrl }
