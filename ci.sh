#!/usr/bin/env bash
# Lokale CI-Pipeline fuer Linux, macOS und Windows (Git Bash).
# Fuehrt dieselben Schritte aus wie .github/workflows/ci.yml:
#   1. Java-Version pruefen
#   2. Zeilenenden pruefen (LF im Repository)
#   3. Build + alle Tests (./mvnw verify)
# Start:  bash ci.sh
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
step "1/3 Java pruefen"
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
step "2/3 Zeilenenden pruefen"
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
  echo "Pipeline abgebrochen: Zeilenenden zuerst korrigieren (siehe docs/CI-LOKAL.md)." >&2
  exit 1
fi

# ---------- 3. Build + Tests ----------
step "3/3 Build und alle Tests (mvnw -B verify)"
sh ./mvnw -B verify

echo
echo "=============================================="
echo " Pipeline erfolgreich: alle Tests gruen ($OS)"
echo " Testberichte: target/surefire-reports"
echo "=============================================="
