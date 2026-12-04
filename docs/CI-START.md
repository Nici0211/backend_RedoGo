# Pipeline starten

Im Ordner `backend_RedoGo` ausführen. Die Pipeline prüft Java, Zeilenenden (LF) und führt alle Tests aus.

## Windows

```powershell
.\ci.cmd
```

> Nicht `bash ci.sh` in PowerShell verwenden: Das startet oft WSL (Linux) ohne Java.

## Linux / macOS

```bash
bash ci.sh
```

## Ergebnis

- Erfolg: `Pipeline erfolgreich: alle Tests gruen`
- Fehler: Die Pipeline bricht ab und zeigt die Ursache.
- Testberichte: `target/surefire-reports`

## Voraussetzungen

- JDK in der Version aus der `pom.xml` (`java.version`), prüfen mit `java -version`
- Git
- Internet beim ersten Start
