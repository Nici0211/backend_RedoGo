# Aufbau der Pipeline: was passiert wo?

Ablage im Projekt: `backend_RedoGo/docs/CI-AUFBAU.md`

---

## 1. Überblick

Die Pipeline besteht aus vier Schritten. Beim ersten Fehler bricht sie ab.

```
Start (ci.cmd / ci.sh)
   │
   ├─ 1. Java prüfen
   ├─ 2. Zeilenenden prüfen (LF)
   ├─ 3. Testauswahl  (ci/SelectTests.java)  ->  ALL, NONE oder TESTS
   └─ 4. Build + Tests (mvnw -B verify, je nach Auswahl)
            │
            └─ Ergebnis: "Pipeline erfolgreich" oder Abbruch mit Fehler
               Bei Erfolg wird der Stand als "grün" gemerkt (.ci/last-green.txt)
```

Lokal startest du sie mit `.\ci.cmd` (Windows) oder `bash ci.sh` (Linux/macOS). Optionen (`--all`, `--test ...`) stehen in `CI-START.md`. Auf GitHub startet dieselbe Pipeline über `ci.yml`, die intern `ci.sh` aufruft.

---

## 2. Welche Datei ist wofür?

| Datei | Aufgabe |
|---|---|
| `ci.sh` | Die Pipeline für Linux, macOS und Git Bash. Enthält die vier Schritte. Wird auch von GitHub verwendet. |
| `ci.ps1` | Dieselbe Pipeline für Windows (PowerShell). Enthält ebenfalls die vier Schritte. |
| `ci/SelectTests.java` | Wählt die Tests aus (Schritt 3). Reines Java, startet mit `java ci/SelectTests.java`, braucht keine zusätzlichen Tools. |
| `.ci/` | Wird automatisch angelegt und steht in `.gitignore`. `last-green.txt` ist der Stand des letzten grünen Laufs, `selection.txt` die aktuelle Auswahl. Kann jederzeit gelöscht werden: dann laufen beim nächsten Mal alle Tests. |
| `ci.cmd` | Kleiner Starter für `ci.ps1`. Umgeht die PowerShell-Sperre für Skripte. Du tippst nur `.\ci.cmd`. |
| `.github/workflows/ci.yml` | Beschreibt die Pipeline für GitHub: Linux, Windows und macOS, Java einrichten, `ci.sh` ausführen, Berichte hochladen. Läuft vorerst nur manuell. |
| `.gitattributes` | Legt die Zeilenenden fest: LF im Repository, CRLF nur für `.cmd`, `.bat`, `.ps1` beim Auschecken unter Windows. |
| `mvnw` / `mvnw.cmd` | Maven Wrapper für Linux/macOS bzw. Windows. Lädt Maven selbst herunter, du musst es nicht installieren. |
| `.mvn/wrapper/maven-wrapper.properties` | Legt fest, welche Maven-Version der Wrapper lädt. |
| `pom.xml` | Projektdefinition: Abhängigkeiten, Java-Version (`java.version`), Build-Plugins. Die Pipeline liest die Java-Version von hier. |
| `src/test/resources/application.properties` | Testkonfiguration mit H2-Datenbank im Speicher. Deshalb brauchen die Tests weder PostgreSQL noch Docker. |
| `src/test/java/...` | Die Tests, die in Schritt 4 laufen. |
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

### Schritt 3: Testauswahl

Wo: `ci/SelectTests.java`, aufgerufen von `ci.sh` bzw. `ci.ps1`, Abschnitt „3/4 Tests auswaehlen“.

**Was hat sich geändert?** Verglichen wird mit dem Stand des letzten grünen Laufs (`.ci/last-green.txt`, Prüfsummen der Dateien, Zeilenenden zählen nicht). Nicht committete und neue Dateien zählen mit. Gibt es diesen Stand noch nicht (erster Lauf, GitHub), vergleicht das Programm über Git mit `main` (`origin/main`, bei Pull Requests mit dem Ziel-Branch). Mit `--base <ref>` kann ein anderer Git-Stand gewählt werden. Gibt es gar keinen Unterschied zum Vergleichsstand und noch nie einen grünen Lauf, laufen einmal alle Tests.

Beachtet werden nur `src/`, `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/` und `ci/SelectTests.java`. Änderungen an Doku, README oder den CI-Skripten lösen keine Tests aus.

**Welche Tests sind betroffen?** Das Programm liest den Quelltext (keine Kompilierung nötig):

1. Eine Klasse hängt von allen Klassen ab, die sie nennt (Controller → Service → Repository → Entity, DTOs, Mapper). Die Abhängigkeit wird weitergegeben: Ändert sich `LocationDto`, ist auch alles betroffen, was es direkt oder indirekt benutzt.
2. Ein Test hängt von den Klassen ab, die er nennt, und von den Controllern, deren URLs er aufruft (aus `@RequestMapping`, `@GetMapping` usw. gelesen). Die `@SpringBootTest`-Controller-Tests nennen den Controller nie im Code, sondern rufen ihn nur über URLs auf. Deshalb reicht reine Namenssuche nicht.
3. Es laufen die Tests, die eine geänderte Klasse über diese Abhängigkeiten erreichen, plus Tests, die selbst geändert wurden.
4. Ändert sich eine Klasse, die auf den ganzen Spring-Kontext wirkt (`@Configuration`, `@RestControllerAdvice`, `@SpringBootApplication`, `ApplicationRunner`/`CommandLineRunner`), laufen alle Tests, die den Kontext starten (`@SpringBootTest`). Bedingte Klassen (`@ConditionalOn...`, `@Profile`) zählen nicht dazu, weil sie in den Tests normalerweise aus sind.

**Sicherheitsnetz: dann laufen immer alle Tests**

- Geändert wurden `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/`, `ci/SelectTests.java`, `application.properties`, `data.sql` oder eine andere Nicht-Java-Datei unter `src/`.
- Es gibt weder einen grünen Lauf noch einen Git-Vergleichsstand.
- Eine geänderte Java-Datei lässt sich nicht zuordnen (z. B. außerhalb von `src/main/java` und `src/test/java`).
- Du startest mit `--all`.
- Das Auswahlprogramm selbst stürzt ab.

Wird kein Test getroffen (z. B. nur Doku geändert), überspringt die Pipeline die Tests, kompiliert aber weiter und baut die JAR.

**Eigene Auswahl:** `--all` startet alle Tests, `--test NAME` nur die genannten (Klassenname, Teilname, Paket, Muster mit `*` oder `Klasse#methode`). Ein Lauf mit `--test` merkt sich den Stand nicht als „grün“, weil dabei nicht alle Änderungen geprüft wurden.

Mit `--dry-run` zeigt das Programm nur an, was laufen würde, mit `--list` alle vorhandenen Tests.

Die Auswahl landet in `.ci/selection.txt` als `MODUS|MERKEN|TESTS`, z. B. `TESTS|1|RestaurantServiceDiffblueTest,RestaurantControllerTest`.

Grenzen: Die Auswahl arbeitet mit Namen und URLs im Quelltext. Reflection oder Namen, die erst zur Laufzeit zusammengesetzt werden, sieht sie nicht. Bei Unsicherheit wählt sie eher zu viele als zu wenige Tests aus. Vor einem Merge oder einer Abgabe deshalb einmal `--all`.

### Schritt 4: Build und Tests

Wo: Befehl `mvnw -B verify` (Windows: `mvnw.cmd`, Linux/macOS: `sh ./mvnw`). Je nach Auswahl:

| Auswahl | Maven-Aufruf |
|---|---|
| `ALL` | `mvnw -B verify` |
| `TESTS` | `mvnw -B verify -Dtest=Test1,Test2 -Dsurefire.failIfNoSpecifiedTests=false` |
| `NONE` | `mvnw -B verify -DskipTests` (Tests werden trotzdem kompiliert, nur nicht ausgeführt) |

`-B` steht für Batch-Modus, also saubere Logausgabe ohne Farben und Fortschrittsbalken. Maven führt der Reihe nach aus:

| Reihenfolge | Maven-Plugin | Was passiert |
|---|---|---|
| 1 | `cyclonedx` | Erzeugt eine Liste aller Abhängigkeiten (SBOM) |
| 2 | `resources` | Kopiert `src/main/resources` nach `target/classes` |
| 3 | `compiler:compile` | Kompiliert den Quellcode (inklusive Lombok und MapStruct) |
| 4 | `resources:testResources` | Kopiert die Testkonfiguration (H2) |
| 5 | `compiler:testCompile` | Kompiliert die Tests |
| 6 | `surefire:test` | **Führt die ausgewählten Tests aus** (bei `NONE` übersprungen) |
| 7 | `jar` | Baut die JAR-Datei |
| 8 | `spring-boot:repackage` | Verpackt die JAR als startbare Spring-Boot-Anwendung |

Schlägt ein Test fehl, stoppt Maven vor Punkt 7. Es entsteht keine JAR und die Pipeline endet mit einem Fehler. Der Stand wird dann **nicht** als „grün“ gemerkt: Beim nächsten Lauf gelten die Änderungen weiter als ungetestet. Die Testberichte liegen in `target/surefire-reports`.

Nach erfolgreichem Lauf (außer bei `--test`) ruft die Pipeline `java ci/SelectTests.java --mark-green` auf und speichert den aktuellen Stand in `.ci/last-green.txt`.

---

## 4. Ablauf auf GitHub (`ci.yml`)

Aktuell nur manuell startbar (Tab Actions, „Run workflow“). Die Schritte im Workflow:

| Schritt | Was passiert |
|---|---|
| Matrix | Der Job läuft parallel auf `ubuntu-latest`, `windows-latest` und `macos-latest`. Ein Fehler auf einem System bricht die anderen nicht ab. |
| `actions/checkout` | Lädt den Code mit voller Historie (`fetch-depth: 0`), damit die Testauswahl mit `main` vergleichen kann. Dank `.gitattributes` mit LF-Zeilenenden. |
| `actions/setup-java` | Installiert Temurin-Java in der angegebenen Version und speichert den Maven-Cache. |
| `bash ci.sh` | Führt dieselbe Pipeline aus wie lokal (Java prüfen, Zeilenenden prüfen, Testauswahl, Build). Mit den Eingaben `all_tests` und `tests` beim manuellen Start lassen sich alle oder einzelne Tests erzwingen. |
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
- Sie merkt sich auf GitHub keinen grünen Lauf (jeder Lauf startet frisch). Dort wird immer mit `main` bzw. dem Ziel-Branch verglichen.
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
| `Kein Test passt zu "..."` | Schritt 3 | `--list` zeigt alle Testnamen |
| Es laufen zu wenige Tests | Schritt 3 | Einmal `--all` starten oder `.ci/` löschen. Die Auswahl nennt bei jedem Lauf, warum ein Test gewählt wurde. |
| `Testauswahl fehlgeschlagen` | Schritt 3 | Die Pipeline läuft dann mit allen Tests weiter. Fehlermeldung darüber lesen. |
| `Tests run: ..., Failures: 1` | Schritt 4 | Bericht in `target/surefire-reports` ansehen, Test oder Code korrigieren |
| Unter Windows: `bash ci.sh` meldet „Linux“ und kein Java | Falsche Shell (WSL) | Stattdessen `.\ci.cmd` verwenden |
