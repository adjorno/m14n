<#
.SYNOPSIS
Restores a database backup into a temporary PostgreSQL container and compares the number of rows.
.DESCRIPTION
Needs a running Docker. The container has no network access and is deleted afterwards,
because backups contain personal data. Ends with code 0 on success and 1 on failure.
.PARAMETER Folder
The folder with the .dump files. The newest one is tested.
.EXAMPLE
powershell -ExecutionPolicy Bypass -File scripts\test-backup-restore.ps1
#>
param([string]$Folder = (Join-Path $HOME 'Backups/m14n'))

$image = 'postgres:17'
$container = "m14n-restore-test-$PID"

function Assert-Success($step) {
    if ($LASTEXITCODE -ne 0) { throw "$step ended with code $LASTEXITCODE." }
}

function Wait-Database {
    foreach ($attempt in 1..60) {
        # The image first starts a setup server without TCP, so only TCP proves that the final one is ready.
        docker exec $container pg_isready --quiet --host=127.0.0.1
        if ($LASTEXITCODE -eq 0) { return }
        Start-Sleep -Seconds 1
    }
    throw 'The temporary database did not start.'
}

function Get-BackupRowCount {
    $count = 'pg_restore --data-only --file=- /backup.dump | awk ''/^COPY /{table=$2; rows=0; copying=1; next} copying && /^\\\.$/{print table, rows; copying=0} copying{rows++}'''
    docker exec $container bash -o pipefail -c $count
    Assert-Success 'Reading the backup'
}

function Get-RestoredRowCount($tables) {
    $query = ($tables | ForEach-Object { "select '$_ ' || count(*) from $_" }) -join ' union all '
    docker exec $container psql --username=postgres --no-align --tuples-only --command=$query
    Assert-Success 'Counting the restored rows'
}

$started = $false
try {
    if (-not (Get-Command docker -ErrorAction SilentlyContinue)) { throw 'Docker is not installed or not in PATH.' }
    $backup = Get-ChildItem $Folder -Filter *.dump -ErrorAction Stop | Sort-Object LastWriteTime | Select-Object -Last 1
    if (-not $backup) { throw "No .dump file found in $Folder." }
    Write-Output "Testing $($backup.Name)"

    $mount = "type=bind,source=$($backup.FullName),target=/backup.dump,readonly"
    docker run --detach --rm --name $container --network none --mount $mount `
        --env POSTGRES_HOST_AUTH_METHOD=trust $image | Out-Null
    Assert-Success 'Starting the container'
    $started = $true
    Wait-Database

    docker exec $container pg_restore --username=postgres --dbname=postgres `
        --no-owner --no-acl --exit-on-error /backup.dump
    Assert-Success 'Restoring the backup'

    $expected = @(Get-BackupRowCount | Sort-Object)
    if ($expected.Count -eq 0) { throw 'The backup contains no tables.' }
    $restored = @(Get-RestoredRowCount ($expected | ForEach-Object { $_.Split(' ')[0] }) | Sort-Object)
    $restored | ForEach-Object { Write-Output "  $_" }
    if (Compare-Object $expected $restored) { throw "Different number of rows. Backup: $($expected -join ', ')" }

    Write-Output "OK: all $($expected.Count) tables were restored completely."
    exit 0
} catch {
    Write-Output "FAILED: $($_.Exception.Message)"
    exit 1
} finally {
    if ($started) { docker stop $container | Out-Null }
}
