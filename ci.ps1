# Lokale CI-Pipeline fuer Windows (PowerShell) - auch mit pwsh unter Linux/macOS lauffaehig.
# Fuehrt dieselben Schritte aus wie ci.sh und .github/workflows/ci.yml:
#   1. Java-Version pruefen
#   2. Zeilenenden pruefen (LF im Repository)
#   3. Testauswahl (ci/SelectTests.java): nur Tests, die von Aenderungen betroffen sind
#   4. Build + ausgewaehlte Tests (mvnw verify)
# Start:  .\ci.cmd                      (automatisch: nur betroffene Tests)
#         .\ci.cmd --all                (alle Tests)
#         .\ci.cmd --test NAME [NAME]   (nur diese Tests, z. B. RestaurantControllerTest)
#         .\ci.cmd --help               (alle Optionen)
# Ohne ci.cmd:  powershell -ExecutionPolicy Bypass -File .\ci.ps1 [Optionen]
$ErrorActionPreference = 'Stop'
Set-Location -Path $PSScriptRoot
$script:Failed = $false

function Step($text)  { Write-Host ""; Write-Host "==> $text" -ForegroundColor Cyan }
function Ok($text)    { Write-Host "    OK: $text" -ForegroundColor Green }
function Fail($text)  { Write-Host "    FEHLER: $text" -ForegroundColor Red; $script:Failed = $true }

$onWindows = ($PSVersionTable.PSEdition -ne 'Core') -or $IsWindows
Write-Host ("Lokale CI-Pipeline auf: " + $(if ($onWindows) { 'Windows' } else { 'Linux/macOS (pwsh)' }))

# ---------- 1. Java ----------
Step "1/4 Java pruefen"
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
Step "2/4 Zeilenenden pruefen"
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
    Write-Host "Pipeline abgebrochen: Zeilenenden zuerst korrigieren (siehe docs\CI-AUFBAU.md)." -ForegroundColor Red
    exit 1
}

# ---------- 3. Testauswahl ----------
Step "3/4 Tests auswaehlen"
New-Item -ItemType Directory -Force -Path '.ci' | Out-Null
Remove-Item -Force '.ci\selection.txt' -ErrorAction SilentlyContinue
# java schreibt Hinweise nach stderr -> in Windows PowerShell 5.1 sonst ein Abbruch
$prev = $ErrorActionPreference
$ErrorActionPreference = 'Continue'
& java ci/SelectTests.java @args
$selRc = $LASTEXITCODE
$ErrorActionPreference = $prev
if ($selRc -eq 2) {
    Write-Host ""
    Write-Host "Pipeline abgebrochen: ungueltige Angabe (siehe oben)." -ForegroundColor Red
    exit 2
}
if ($selRc -ne 0) {
    Write-Host "    Hinweis: Testauswahl fehlgeschlagen (Code $selRc) -> es laufen sicherheitshalber ALLE Tests." -ForegroundColor Yellow
    Set-Content -Path '.ci\selection.txt' -Value 'ALL|1|' -Encoding ASCII
}
if (-not (Test-Path '.ci\selection.txt')) {
    # --help, --list oder --dry-run: nur Auskunft, nichts bauen
    exit 0
}
$sel = (Get-Content '.ci\selection.txt' -TotalCount 1) -split '\|', 3
$mode = $sel[0]
$mark = $sel[1]
$tests = if ($sel.Count -ge 3) { $sel[2] } else { '' }

# ---------- 4. Build + Tests ----------
$mvnArgs = @('-B', 'verify')
switch ($mode) {
    'ALL' {
        Step "4/4 Build und alle Tests (mvnw -B verify)"
        $result = 'alle Tests haben funktioniert'
    }
    'TESTS' {
        Step "4/4 Build und ausgewaehlte Tests (mvnw -B verify -Dtest=...)"
        $mvnArgs += @("-Dtest=$tests", '-Dsurefire.failIfNoSpecifiedTests=false')
        $result = 'ausgewaehlte Tests haben funktioniert'
    }
    default {
        Step "4/4 Build ohne Tests (keine Aenderung betrifft einen Test)"
        $mvnArgs += '-DskipTests'
        $result = 'Build ok, Tests uebersprungen'
    }
}
# nur Ergebnisse von diesem Lauf zaehlen
Remove-Item -Recurse -Force 'target\surefire-reports' -ErrorAction SilentlyContinue
if ($onWindows) { & .\mvnw.cmd @mvnArgs } else { & sh ./mvnw @mvnArgs }
$mvnRc = $LASTEXITCODE
# Erfolgreiche Tests in .ci festhalten, auch wenn einzelne fehlschlagen
& java ci/SelectTests.java --erfolgreiche
if ($mvnRc -ne 0) {
    Write-Host ""
    Write-Host "Pipeline FEHLGESCHLAGEN (Maven Exit-Code $mvnRc). Berichte: target\surefire-reports" -ForegroundColor Red
    exit $mvnRc
}

# Nur wenn alles gruen war: Stand merken (der naechste Lauf vergleicht damit).
# Bei --test wird nichts gemerkt, weil dort nicht alle Aenderungen geprueft wurden.
if ($mark -eq '1') { & java ci/SelectTests.java --mark-green }

Write-Host ""
Write-Host "==============================================" -ForegroundColor Green
Write-Host " Pipeline erfolgreich: $result" -ForegroundColor Green
Write-Host " Testberichte: target\surefire-reports" -ForegroundColor Green
Write-Host "==============================================" -ForegroundColor Green
