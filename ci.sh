#!/usr/bin/env bash
# Lokale CI-Pipeline fuer Linux, macOS und Windows (Git Bash).
# Fuehrt dieselben Schritte aus wie .github/workflows/ci.yml:
#   1. Java-Version pruefen
#   2. Zeilenenden pruefen (LF im Repository)
#   3. Testauswahl (ci/SelectTests.java): nur Tests, die von Aenderungen betroffen sind
#   4. Build + ausgewaehlte Tests (./mvnw verify)
# Start:  bash ci.sh                      (automatisch: nur betroffene Tests)
#         bash ci.sh --all                (alle Tests)
#         bash ci.sh --test NAME [NAME]   (nur diese Tests, z. B. RestaurantControllerTest)
#         bash ci.sh --help               (alle Optionen)
set -euo pipefail
cd "$(dirname "$0")"

FAILED=0
step() { printf '\n==> %s\n' "$1"; }
ok()   { printf '    OK: %s\n' "$1"; }
fail() { printf '    FEHLER: %s\n' "$1" >&2; FAILED=1; }

case "$(uname -s)" in
  Linux*)               OS="Linux" ;;
  Darwin*)              OS="macOS" ;;
  MINGW*|MSYS*|CYGWIN*) OS="Windows (Git Bash)" ;;
  *)                    OS="$(uname -s)" ;;
esac
echo "Lokale CI-Pipeline auf: $OS"

# ---------- 1. Java ----------
step "1/4 Java pruefen"
REQUIRED="$(sed -n 's:.*<java.version>\([0-9]*\)</java.version>.*:\1:p' pom.xml | head -n1 || true)"
REQUIRED="${REQUIRED:-25}"
if ! command -v java >/dev/null 2>&1; then
  fail "Java wurde nicht gefunden. Bitte JDK $REQUIRED (z. B. Temurin) installieren."
  exit 1
fi
JAVA_MAJOR="$(java -version 2>&1 | head -n1 | sed 's/.*version "\([0-9]*\).*/\1/' || true)"
case "$JAVA_MAJOR" in
  ''|*[!0-9]*) fail "Java-Version nicht erkennbar (java -version pruefen)."; exit 1 ;;
esac
if [ "$JAVA_MAJOR" -lt "$REQUIRED" ]; then
  fail "Java $JAVA_MAJOR gefunden, das Projekt braucht Java $REQUIRED (java.version in pom.xml)."
  exit 1
fi
ok "Java $JAVA_MAJOR (benoetigt: $REQUIRED)"

# ---------- 2. Zeilenenden ----------
step "2/4 Zeilenenden pruefen"
[ -f .gitattributes ] || fail ".gitattributes fehlt."

if command -v git >/dev/null 2>&1 && git rev-parse --is-inside-work-tree >/dev/null 2>&1; then
  # Im Index (= das, was GitHub sieht) darf keine Textdatei CRLF enthalten.
  BAD="$(git ls-files --eol | awk -F'\t' '$1 ~ /^i\/(crlf|mixed)/ { print $2 }')"
  if [ -n "$BAD" ]; then
    fail "Diese Dateien haben CRLF/gemischte Zeilenenden im Repository:"
    printf '%s\n' "$BAD" | sed 's/^/        /' >&2
    echo "    Einmalig beheben:  git add --renormalize .   und danach committen." >&2
  else
    ok "Alle Textdateien im Repository nutzen LF"
  fi
else
  echo "    Hinweis: kein Git-Repository -> Index-Pruefung uebersprungen."
fi

# Diese Dateien werden direkt ausgefuehrt: im Arbeitsverzeichnis muss LF stehen,
# sonst meldet Linux/macOS "bad interpreter" bzw. "\r: command not found".
for f in mvnw ci.sh; do
  if [ -f "$f" ] && grep -q "$(printf '\r')" "$f"; then
    fail "$f enthaelt CRLF. Loesung: git add --renormalize . ; danach Datei neu auschecken (git checkout -- $f)."
  fi
done
[ "$FAILED" -eq 0 ] && ok "Skripte (mvnw, ci.sh) haben LF"

if [ "$FAILED" -ne 0 ]; then
  echo
  echo "Pipeline abgebrochen: Zeilenenden zuerst korrigieren (siehe docs/CI-AUFBAU.md)." >&2
  exit 1
fi

# ---------- 3. Testauswahl ----------
step "3/4 Tests auswaehlen"
mkdir -p .ci
rm -f .ci/selection.txt
SEL_RC=0
java ci/SelectTests.java "$@" || SEL_RC=$?
if [ "$SEL_RC" -eq 2 ]; then
  echo "Pipeline abgebrochen: ungueltige Angabe (siehe oben)." >&2
  exit 2
fi
if [ "$SEL_RC" -ne 0 ]; then
  echo "    Hinweis: Testauswahl fehlgeschlagen (Code $SEL_RC) -> es laufen sicherheitshalber ALLE Tests." >&2
  printf 'ALL|1|\n' > .ci/selection.txt
fi
if [ ! -f .ci/selection.txt ]; then
  # --help, --list oder --dry-run: nur Auskunft, nichts bauen
  exit 0
fi
IFS='|' read -r MODE MARK TESTS < .ci/selection.txt

# ---------- 4. Build + Tests ----------
rm -rf target/surefire-reports   # nur Ergebnisse von diesem Lauf zaehlen
RC=0
case "$MODE" in
  ALL)
    step "4/4 Build und alle Tests (mvnw -B verify)"
    sh ./mvnw -B verify || RC=$?
    RESULT="alle Tests gruen"
    ;;
  TESTS)
    step "4/4 Build und ausgewaehlte Tests (mvnw -B verify -Dtest=...)"
    sh ./mvnw -B verify "-Dtest=$TESTS" -Dsurefire.failIfNoSpecifiedTests=false || RC=$?
    RESULT="ausgewaehlte Tests gruen"
    ;;
  *)
    step "4/4 Build ohne Tests (keine Aenderung betrifft einen Test)"
    sh ./mvnw -B verify -DskipTests || RC=$?
    RESULT="Build ok, Tests uebersprungen"
    ;;
esac

# Erfolgreiche Tests in .ci festhalten, auch wenn einzelne fehlschlagen
java ci/SelectTests.java --erfolgreiche || true
[ "$RC" -eq 0 ] || exit "$RC"

# Nur wenn alles gruen war: Stand merken (der naechste Lauf vergleicht damit).
# Bei --test wird nichts gemerkt, weil dort nicht alle Aenderungen geprueft wurden.
if [ "$MARK" = "1" ]; then
  java ci/SelectTests.java --mark-green
fi

echo
echo "=============================================="
echo " Pipeline erfolgreich: $RESULT ($OS)"
echo " Testberichte: target/surefire-reports"
echo "=============================================="
