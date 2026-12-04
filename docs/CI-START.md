# Pipeline starten

Im Ordner `backend_RedoGo` ausführen. Die Pipeline prüft Java und Zeilenenden (LF), wählt aus, welche Tests von deinen Änderungen betroffen sind, und führt nur diese aus.

## Windows

```powershell
.\ci.cmd
```

> Nicht `bash ci.sh` in PowerShell verwenden: Das startet oft WSL (Linux) ohne Java.

## Linux / macOS

```bash
bash ci.sh
```

## Welche Tests laufen?

| Aufruf | Was läuft |
|---|---|
| `bash ci.sh` | Nur Tests, die von Änderungen seit dem letzten grünen Lauf betroffen sind. Ohne relevante Änderung: keine Tests (es wird nur gebaut). |
| `bash ci.sh --all` | Alle Tests. |
| `bash ci.sh --test RestaurantControllerTest` | Nur dieser Test. Mehrere: `--test A B` oder `--test A,B`. |
| `bash ci.sh --test service` | Alle Tests, deren Klassenname oder Paket „service“ enthält. |
| `bash ci.sh --test "*Controller*"` | Alle Tests, die zum Muster passen. |
| `bash ci.sh --test RestaurantControllerTest#methode` | Nur eine Testmethode. |
| `bash ci.sh --list` | Alle vorhandenen Tests anzeigen. |
| `bash ci.sh --dry-run` | Nur anzeigen, was laufen würde. Nichts wird gebaut oder getestet. |
| `bash ci.sh --base main` | Änderungen gegen `main` statt gegen den letzten grünen Lauf vergleichen. |
| `bash ci.sh --help` | Alle Optionen. |

Unter Windows genauso, nur mit `.\ci.cmd` statt `bash ci.sh`.

## Ergebnis

- Erfolg: `Pipeline erfolgreich: ...` (alle / ausgewählte Tests grün oder Tests übersprungen)
- Fehler: Die Pipeline bricht ab und zeigt die Ursache.
- Testberichte: `target/surefire-reports`

## Voraussetzungen

- JDK in der Version aus der `pom.xml` (`java.version`), prüfen mit `java -version`
- Git
- Internet beim ersten Start
