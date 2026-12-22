<#
.SYNOPSIS
    Cài đặt và chạy nhanh hệ thống Đấu giá đồ cổ trực tuyến bằng 1 câu lệnh.
.EXAMPLE
    powershell -ExecutionPolicy Bypass -File .\setup.ps1
    powershell -ExecutionPolicy Bypass -File .\setup.ps1 -NoRun
    powershell -ExecutionPolicy Bypass -File .\setup.ps1 -ResetDb
#>
param(
    [switch]$NoRun,
    [switch]$ResetDb
)

$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
Set-Location $root

function Test-Port1433 {
    try {
        $client = New-Object System.Net.Sockets.TcpClient
        $ok = $client.ConnectAsync('127.0.0.1', 1433).Wait(1500)
        $client.Close()
        return $ok
    } catch {
        return $false
    }
}

function Find-Jdk21 {
    $candidates = @()
    if ($env:JAVA_HOME) { $candidates += $env:JAVA_HOME }
    foreach ($base in @(
        'C:\Program Files\Eclipse Adoptium',
        'C:\Program Files\Java',
        'C:\Program Files\Microsoft',
        'C:\Program Files\Zulu',
        'C:\Program Files\BellSoft'
    )) {
        if (Test-Path $base) {
            Get-ChildItem $base -Directory -Filter '*21*' -ErrorAction SilentlyContinue | ForEach-Object {
                $candidates += $_.FullName
            }
        }
    }
    foreach ($dir in ($candidates | Select-Object -Unique)) {
        $javaExe = Join-Path $dir 'bin\java.exe'
        if (Test-Path $javaExe) {
            $prevPref = $ErrorActionPreference
            $ErrorActionPreference = 'Continue'
            $ver = (& $javaExe -version 2>&1 | Out-String)
            $ErrorActionPreference = $prevPref
            if ($ver -match '"21\.') {
                return $dir
            }
        }
    }
    return $null
}

Write-Host '=== [1/4] Kiem tra JDK 21 ===' -ForegroundColor Cyan
$jdk21 = Find-Jdk21
if (-not $jdk21) {
    Write-Host 'Khong tim thay JDK 21. Dang cai dat Eclipse Temurin JDK 21 bang winget...' -ForegroundColor Yellow
    if (-not (Get-Command winget -ErrorAction SilentlyContinue)) {
        Write-Host 'LOI: May chua co winget. Vui long cai JDK 21 thu cong roi chay lai setup.ps1.' -ForegroundColor Red
        exit 1
    }
    winget install --id EclipseAdoptium.Temurin.21.JDK -e --accept-package-agreements --accept-source-agreements --silent
    $jdk21 = Find-Jdk21
    if (-not $jdk21) {
        Write-Host 'LOI: Khong tim thay JDK 21 sau khi cai dat. Vui long mo terminal moi va chay lai.' -ForegroundColor Red
        exit 1
    }
}
$env:JAVA_HOME = $jdk21
$env:PATH = "$jdk21\bin;$env:PATH"
$userJavaHome = [Environment]::GetEnvironmentVariable('JAVA_HOME', 'User')
if ($userJavaHome -ne $jdk21) {
    [Environment]::SetEnvironmentVariable('JAVA_HOME', $jdk21, 'User')
}
Write-Host "OK: JAVA_HOME = $jdk21" -ForegroundColor Green

Write-Host '=== [2/4] Kiem tra SQL Server (Mixed Mode + TCP/IP 1433) ===' -ForegroundColor Cyan
if (-not (Get-Command sqlcmd -ErrorAction SilentlyContinue)) {
    Write-Host 'LOI: Khong tim thay lenh sqlcmd. Vui long cai SQL Server + SSMS / SQL Server Command Line Utilities.' -ForegroundColor Red
    exit 1
}

$needSqlConfig = $false
$portOpen = Test-Port1433
$mixedModeOk = $false
if ($portOpen) {
    $winOnly = (sqlcmd -S 'localhost,1433' -E -h -1 -W -l 3 -Q "SET NOCOUNT ON; SELECT CAST(SERVERPROPERTY('IsIntegratedSecurityOnly') AS INT);" 2>$null | Out-String).Trim()
    if ($LASTEXITCODE -eq 0 -and $winOnly -eq '0') {
        $mixedModeOk = $true
    }
}

if (-not ($portOpen -and $mixedModeOk)) {
    $needSqlConfig = $true
}

if ($needSqlConfig) {
    $principal = New-Object Security.Principal.WindowsPrincipal([Security.Principal.WindowsIdentity]::GetCurrent())
    $isAdmin = $principal.IsInRole([Security.Principal.WindowsBuiltInRole]::Administrator)

    $instances = Get-ChildItem 'HKLM:\SOFTWARE\Microsoft\Microsoft SQL Server' -ErrorAction SilentlyContinue |
        Where-Object { $_.PSChildName -match '^MSSQL\d+\.' }
    $target = $instances | Where-Object { $_.PSChildName -match '\.MSSQLSERVER$' } | Select-Object -First 1
    if (-not $target) {
        $target = $instances | Where-Object { $_.PSChildName -match '\.SQLEXPRESS$' } | Select-Object -First 1
    }
    if (-not $target) {
        $target = $instances | Select-Object -First 1
    }
    if (-not $target) {
        Write-Host 'LOI: Khong tim thay SQL Server instance nao tren may.' -ForegroundColor Red
        exit 1
    }

    $instName = ($target.PSChildName -split '\.', 2)[1]
    $svcName = if ($instName -eq 'MSSQLSERVER') { 'MSSQLSERVER' } else { "MSSQL`$$instName" }
    $authKey = Join-Path $target.PSPath 'MSSQLServer'
    $tcpKey = Join-Path $target.PSPath 'MSSQLServer\SuperSocketNetLib\Tcp'
    $ipAllKey = Join-Path $tcpKey 'IPAll'

    if (-not $isAdmin) {
        Write-Host "LOI: SQL Server ($svcName) can bat Mixed Mode va TCP/IP cong 1433." -ForegroundColor Red
        Write-Host 'Vui long mo PowerShell bang quyen "Run as Administrator", roi chay lai:' -ForegroundColor Yellow
        Write-Host '  powershell -ExecutionPolicy Bypass -File .\setup.ps1' -ForegroundColor White
        exit 1
    }

    Write-Host "Dang cau hinh $svcName (Mixed Mode + TCP/IP cong 1433)..." -ForegroundColor Yellow
    Set-ItemProperty -Path $authKey -Name 'LoginMode' -Value 2
    Set-ItemProperty -Path $tcpKey -Name 'Enabled' -Value 1
    Set-ItemProperty -Path $ipAllKey -Name 'TcpDynamicPorts' -Value ''
    Set-ItemProperty -Path $ipAllKey -Name 'TcpPort' -Value '1433'
    Restart-Service -Name $svcName -Force
    Start-Sleep -Seconds 2
    if (-not (Test-Port1433)) {
        Write-Host "LOI: Da bat TCP/IP 1433 nhung van chua ket noi duoc localhost:1433. Vui long kiem tra dich vu $svcName." -ForegroundColor Red
        exit 1
    }
    Write-Host "OK: Da cau hinh va khoi dong lai $svcName." -ForegroundColor Green
} else {
    Write-Host 'OK: SQL Server localhost:1433 (Mixed Mode) da san sang.' -ForegroundColor Green
}

Write-Host '=== [3/4] Nap CSDL DauGiaDoCo tu database.sql ===' -ForegroundColor Cyan
$sqlFile = Join-Path $root 'database.sql'
if (-not (Test-Path $sqlFile)) {
    Write-Host 'LOI: Khong tim thay file database.sql.' -ForegroundColor Red
    exit 1
}
sqlcmd -S 'localhost,1433' -E -b -f 65001 -i $sqlFile
if ($LASTEXITCODE -ne 0) {
    Write-Host 'LOI: Nap database.sql that bai.' -ForegroundColor Red
    exit 1
}
sqlcmd -S 'localhost,1433' -U 'daugia' -P 'DauGia@123' -d 'DauGiaDoCo' -b -h -1 -Q 'SET NOCOUNT ON; SELECT 1;' | Out-Null
if ($LASTEXITCODE -ne 0) {
    Write-Host 'LOI: Tai khoan daugia / DauGia@123 khong dang nhap duoc vao DauGiaDoCo.' -ForegroundColor Red
    exit 1
}
Write-Host 'OK: CSDL DauGiaDoCo va tai khoan daugia da san sang.' -ForegroundColor Green

if ($NoRun -or $ResetDb) {
    Write-Host '=== [4/4] Bo qua buoc chay web (co -NoRun / -ResetDb) ===' -ForegroundColor Cyan
    Write-Host 'Chay web khi can bang lenh: .\mvnw.cmd spring-boot:run' -ForegroundColor Green
    exit 0
}

Write-Host '=== [4/4] Khoi chay ung dung tai http://localhost:8080 ===' -ForegroundColor Cyan
Write-Host 'Nhan Ctrl+C de dung server.' -ForegroundColor Yellow
& (Join-Path $root 'mvnw.cmd') spring-boot:run
