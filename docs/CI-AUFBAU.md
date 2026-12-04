# Aufbau der Pipeline: was passiert wo?

Ablage im Projekt: `backend_RedoGo/docs/CI-AUFBAU.md`

---

## 1. Überblick

Die Pipeline besteht aus drei Prüfschritten. Beim ersten Fehler bricht sie ab.

```
Start (ci.cmd / ci.sh)
   │
   ├─ 1. Java prüfen
   ├─ 2. Zeilenenden prüfen (LF)
   └─ 3. Build + alle Tests  (mvnw -B verify)
            │
            └─ Ergebnis: "Pipeline erfolgreich" oder Abbruch mit Fehler
```

Lokal startest du sie mit `.\ci.cmd` (Windows) oder `bash ci.sh` (Linux/macOS). Auf GitHub startet dieselbe Pipeline über `ci.yml`, die intern `ci.sh` aufruft.

---

## 2. Welche Datei ist wofür?

| Datei | Aufgabe |
|---|---|
| `ci.sh` | Die Pipeline für Linux, macOS und Git Bash. Enthält die drei Schritte. Wird auch von GitHub verwendet. |
| `ci.ps1` | Dieselbe Pipeline für Windows (PowerShell). Enthält ebenfalls die drei Schritte. |
| `ci.cmd` | Kleiner Starter für `ci.ps1`. Umgeht die PowerShell-Sperre für Skripte. Du tippst nur `.\ci.cmd`. |
| `.github/workflows/ci.yml` | Beschreibt die Pipeline für GitHub: Linux, Windows und macOS, Java einrichten, `ci.sh` ausführen, Berichte hochladen. Läuft vorerst nur manuell. |
| `.gitattributes` | Legt die Zeilenenden fest: LF im Repository, CRLF nur für `.cmd`, `.bat`, `.ps1` beim Auschecken unter Windows. |
| `mvnw` / `mvnw.cmd` | Maven Wrapper für Linux/macOS bzw. Windows. Lädt Maven selbst herunter, du musst es nicht installieren. |
| `.mvn/wrapper/maven-wrapper.properties` | Legt fest, welche Maven-Version der Wrapper lädt. |
| `pom.xml` | Projektdefinition: Abhängigkeiten, Java-Version (`java.version`), Build-Plugins. Die Pipeline liest die Java-Version von hier. |
| `src/test/resources/application.properties` | Testkonfiguration mit H2-Datenbank im Speicher. Deshalb brauchen die Tests weder PostgreSQL noch Docker. |
| `src/test/java/...` | Die Tests, die in Schritt 3 laufen. |
| `docs/*.md` | Anleitungen zur Pipeline. |

Wichtig: `ci.sh`, `ci.ps1` und `ci.yml` machen inhaltlich dasselbe. Deshalb gibt es keinen Unterschied zwischen „lokal grün“ und „GitHub grün“.

---

## 3. Was passiert in jedem Schritt?

### Schritt 1: Java prüfen

Wo: `ci.sh` bzw. `ci.ps1`, Abschnitt „1/3 Java pruefen“.

1. Liest `<java.version>` aus der `pom.xml` (z. B. 25). Fehlt der Eintrag, gilt ein Standardwert im Skript.
2. Prüft, ob der Befehl `java` existiert.
3. Liest die installierte Version aus `java -version`.
4. Vergleicht: installierte Version muss **mindestens** der geforderten entsprechen.

Fehlerbeispiele:
- `Java wurde nicht gefunden` → kein JDK installiert oder nicht im PATH
- `Java 21 gefunden, das Projekt braucht Java 25` → falsches JDK aktiv

### Schritt 2: Zeilenenden prüfen

Wo: `ci.sh` bzw. `ci.ps1`, Abschnitt „2/3 Zeilenenden pruefen“.

1. Prüft, ob `.gitattributes` existiert.
2. Fragt Git mit `git ls-files --eol`, wie die Dateien **im Repository** gespeichert sind. Jede Textdatei mit CRLF oder gemischten Zeilenenden wird als Fehler gemeldet. Das ist die Sicht von GitHub.
3. Prüft im **Arbeitsverzeichnis** die Dateien `mvnw` und `ci.sh`. Sie werden unter Linux/macOS direkt ausgeführt und müssen LF haben, sonst kommt `bad interpreter: /bin/sh^M`.
4. Ist kein Git-Repository vorhanden (z. B. ZIP-Download), wird nur Punkt 3 geprüft.

Bei einem Fehler bricht die Pipeline hier ab, die Tests laufen dann nicht. Die Lösung ist einmalig `git add --renormalize .` und danach ein Commit.

### Schritt 3: Build und alle Tests

Wo: Befehl `mvnw -B verify` (Windows: `mvnw.cmd`, Linux/macOS: `sh ./mvnw`).

`-B` steht für Batch-Modus, also saubere Logausgabe ohne Farben und Fortschrittsbalken. Maven führt der Reihe nach aus:

| Reihenfolge | Maven-Plugin | Was passiert |
|---|---|---|
| 1 | `cyclonedx` | Erzeugt eine Liste aller Abhängigkeiten (SBOM) |
| 2 | `resources` | Kopiert `src/main/resources` nach `target/classes` |
| 3 | `compiler:compile` | Kompiliert den Quellcode (inklusive Lombok und MapStruct) |
| 4 | `resources:testResources` | Kopiert die Testkonfiguration (H2) |
| 5 | `compiler:testCompile` | Kompiliert die Tests |
| 6 | `surefire:test` | **Führt alle Tests aus** |
| 7 | `jar` | Baut die JAR-Datei |
| 8 | `spring-boot:repackage` | Verpackt die JAR als startbare Spring-Boot-Anwendung |

Schlägt ein Test fehl, stoppt Maven vor Punkt 7. Es entsteht keine JAR und die Pipeline endet mit einem Fehler. Die Testberichte liegen in `target/surefire-reports`.

Im Beispiellauf auf deinem Rechner: 351 Tests, keine Fehler, `BUILD SUCCESS`.

---

## 4. Ablauf auf GitHub (`ci.yml`)

Aktuell nur manuell startbar (Tab Actions, „Run workflow“). Die Schritte im Workflow:

| Schritt | Was passiert |
|---|---|
| Matrix | Der Job läuft parallel auf `ubuntu-latest`, `windows-latest` und `macos-latest`. Ein Fehler auf einem System bricht die anderen nicht ab. |
| `actions/checkout` | Lädt den Code. Dank `.gitattributes` mit LF-Zeilenenden. |
| `actions/setup-java` | Installiert Temurin-Java in der angegebenen Version und speichert den Maven-Cache. |
| `bash ci.sh` | Führt dieselbe Pipeline aus wie lokal (Java prüfen, Zeilenenden prüfen, Tests). |
| Testberichte hochladen | Lädt `target/surefire-reports` pro Betriebssystem hoch, auch bei Fehlern. |
| JAR hochladen | Nur unter Linux, lädt die fertige JAR hoch. |

Wichtig: Die Java-Version steht an zwei Stellen und muss übereinstimmen: in der `pom.xml` (`java.version`) und in `ci.yml` (`java-version`).

---

## 5. Zeilenenden: was wird wo umgewandelt?

Das macht `.gitattributes`, nicht die Pipeline. Die Pipeline prüft nur, ob es geklappt hat.

| Dateityp | Im Repository | Beim Auschecken |
|---|---|---|
| `.java`, `.xml`, `.yml`, `.md`, `.properties`, `.sql` | LF | LF |
| `mvnw`, `ci.sh` | LF | LF |
| `.cmd`, `.bat`, `.ps1` | LF | CRLF (Windows erwartet das) |
| `.png`, `.jar`, `.class` | unverändert | unverändert |

Umgewandelt werden nur die unsichtbaren Zeilenumbrüche. Inhalt, Umlaute und Code bleiben gleich. Die Umwandlung passiert bei `git add` und `git commit`, nicht beim Speichern im Editor.

---

## 6. Was die Pipeline nicht macht

- Sie startet die Anwendung nicht. Dafür bleibt der IntelliJ-Run-Button oder `mvnw spring-boot:run`.
- Sie braucht keine Datenbank und kein Docker. Die Tests nutzen H2 im Speicher.
- Sie baut kein Docker-Image. Der frühere Docker-Job wurde entfernt, weil es kein Dockerfile gibt.
- Sie läuft auf GitHub nicht automatisch. Dafür in `ci.yml` unter `on:` die Zeilen `pull_request` und `push` aktivieren.

---

## 7. Wenn etwas schiefgeht

| Meldung | Wo kommt sie her? | Lösung |
|---|---|---|
| `Java wurde nicht gefunden` | Schritt 1 | JDK installieren, PATH oder `JAVA_HOME` prüfen |
| `Java X gefunden, das Projekt braucht Java Y` | Schritt 1 | Passendes JDK aktivieren oder `java.version` in der `pom.xml` anpassen |
| `Diese Dateien haben CRLF/gemischte Zeilenenden` | Schritt 2 | `git add --renormalize .` und committen |
| `mvnw enthaelt CRLF` | Schritt 2 | `git add --renormalize .`, dann `git checkout -- mvnw ci.sh` |
| `Tests run: ..., Failures: 1` | Schritt 3 | Bericht in `target/surefire-reports` ansehen, Test oder Code korrigieren |
| Unter Windows: `bash ci.sh` meldet „Linux“ und kein Java | Falsche Shell (WSL) | Stattdessen `.\ci.cmd` verwenden |
