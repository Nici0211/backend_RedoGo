# Lokale CI-Pipeline fuer Windows (PowerShell) - auch mit pwsh unter Linux/macOS lauffaehig.
# Fuehrt dieselben Schritte aus wie ci.sh und .github/workflows/ci.yml:
#   1. Java-Version pruefen
#   2. Zeilenenden pruefen (LF im Repository)
#   3. Build + alle Tests (mvnw verify)
# Start:  .\ci.cmd        (oder)   powershell -ExecutionPolicy Bypass -File .\ci.ps1
$ErrorActionPreference = 'Stop'
Set-Location -Path $PSScriptRoot
$script:Failed = $false

function Step($text)  { Write-Host ""; Write-Host "==> $text" -ForegroundColor Cyan }
function Ok($text)    { Write-Host "    OK: $text" -ForegroundColor Green }
function Fail($text)  { Write-Host "    FEHLER: $text" -ForegroundColor Red; $script:Failed = $true }

$onWindows = ($PSVersionTable.PSEdition -ne 'Core') -or $IsWindows
Write-Host ("Lokale CI-Pipeline auf: " + $(if ($onWindows) { 'Windows' } else { 'Linux/macOS (pwsh)' }))

# ---------- 1. Java ----------
Step "1/3 Java pruefen"
$required = 25
$m = Select-String -Path 'pom.xml' -Pattern '<java.version>(\d+)</java.version>' | Select-Object -First 1
if ($m) { $required = [int]$m.Matches[0].Groups[1].Value }

if (-not (Get-Command java -ErrorAction SilentlyContinue)) {
    Fail "Java wurde nicht gefunden. Bitte JDK $required (z. B. Temurin) installieren."
    exit 1
}
# java -version schreibt nach stderr -> in Windows PowerShell 5.1 sonst ein Fehler
$prev = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
$verLine = (& java -version 2>&1 | Select-Object -First 1).ToString()
$ErrorActionPreference = $prev
if ($verLine -notmatch 'version "(\d+)') {
    Fail "Java-Version nicht erkennbar: $verLine"
    exit 1
}
$javaMajor = [int]$Matches[1]
if ($javaMajor -lt $required) {
    Fail "Java $javaMajor gefunden, das Projekt braucht Java $required (java.version in pom.xml)."
    exit 1
}
Ok "Java $javaMajor (benoetigt: $required)"

# ---------- 2. Zeilenenden ----------
Step "2/3 Zeilenenden pruefen"
if (-not (Test-Path '.gitattributes')) { Fail ".gitattributes fehlt." }

$inRepo = $false
if (Get-Command git -ErrorAction SilentlyContinue) {
    # git schreibt Fehler nach stderr -> in Windows PowerShell 5.1 sonst ein Abbruch
    $prev = $ErrorActionPreference
    $ErrorActionPreference = 'Continue'
    & git rev-parse --is-inside-work-tree 2>&1 | Out-Null
    $inRepo = ($LASTEXITCODE -eq 0)
    $ErrorActionPreference = $prev
}
if ($inRepo) {
    # Im Index (= das, was GitHub sieht) darf keine Textdatei CRLF enthalten.
    $bad = @()
    foreach ($line in (& git ls-files --eol)) {
        $parts = $line -split "`t", 2
        if ($parts.Count -eq 2 -and $parts[0] -match '^i/(crlf|mixed)') { $bad += $parts[1] }
    }
    if ($bad.Count -gt 0) {
        Fail "Diese Dateien haben CRLF/gemischte Zeilenenden im Repository:"
        $bad | ForEach-Object { Write-Host "        $_" -ForegroundColor Red }
        Write-Host "    Einmalig beheben:  git add --renormalize .   und danach committen." -ForegroundColor Yellow
    } else {
        Ok "Alle Textdateien im Repository nutzen LF"
    }
} else {
    Write-Host "    Hinweis: kein Git-Repository -> Index-Pruefung uebersprungen."
}

# Diese Dateien werden unter Linux/macOS/Git Bash direkt ausgefuehrt: dort muss LF stehen.
$before = $script:Failed
foreach ($f in @('mvnw', 'ci.sh')) {
    if ((Test-Path $f) -and ([IO.File]::ReadAllText((Join-Path $PSScriptRoot $f)).Contains("`r"))) {
        Fail "$f enthaelt CRLF. Loesung: git add --renormalize . ; danach Datei neu auschecken (git checkout -- $f)."
    }
}
if ($script:Failed -eq $before) { Ok "Skripte (mvnw, ci.sh) haben LF" }

if ($script:Failed) {
    Write-Host ""
    Write-Host "Pipeline abgebrochen: Zeilenenden zuerst korrigieren (siehe docs\CI-LOKAL.md)." -ForegroundColor Red
    exit 1
}

# ---------- 3. Build + Tests ----------
Step "3/3 Build und alle Tests (mvnw -B verify)"
if ($onWindows) { & .\mvnw.cmd -B verify } else { & sh ./mvnw -B verify }
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "Pipeline FEHLGESCHLAGEN (Maven Exit-Code $LASTEXITCODE). Berichte: target\surefire-reports" -ForegroundColor Red
    exit $LASTEXITCODE
}

Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host " Pipeline erfolgreich: alle Tests haben funktioniert" -ForegroundColor Green
Write-Host " Testberichte: target\surefire-reports" -ForegroundColor Green
Write-Host "==============================================" -ForegroundColor Green
