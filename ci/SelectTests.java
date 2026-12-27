import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Waehlt aus, welche Tests nach einer Aenderung laufen muessen.
 *
 * Start (im Projektordner):   java ci/SelectTests.java [Optionen]
 * Wird normalerweise von ci.sh / ci.ps1 aufgerufen. Das Ergebnis steht in .ci/selection.txt
 * in der Form  MODUS|MERKEN|TESTS  (MODUS = ALL, NONE oder TESTS).
 *
 * Nur Java-Standardbibliothek, laeuft auf Windows, Linux und macOS.
 * Ausgaben bewusst ASCII (keine Umlaute), damit die Windows-Konsole sie nicht verfaelscht.
 */
public class SelectTests {

    // ------------------------------------------------------------------ Konstanten

    static final Path ROOT = Paths.get("").toAbsolutePath();
    static final Path STATE_DIR = ROOT.resolve(".ci");
    static final Path SNAPSHOT = STATE_DIR.resolve("last-green.txt");
    static final Path SELECTION = STATE_DIR.resolve("selection.txt");

    static final String MAIN_JAVA = "src/main/java/";
    static final String TEST_JAVA = "src/test/java/";

    /** Diese Dateien aendern das Verhalten aller Tests -> dann laufen immer alle Tests. */
    static final Set<String> BUILD_FILES = Set.of("pom.xml", "mvnw", "mvnw.cmd", "ci/SelectTests.java");

    static final Set<String> TEST_ANNOTATIONS =
            Set.of("Test", "ParameterizedTest", "RepeatedTest", "TestFactory", "TestTemplate");

    /** Tests, die den ganzen Spring-Kontext starten. */
    static final Set<String> CONTEXT_TEST_ANNOTATIONS = Set.of("SpringBootTest", "DataJpaTest", "WebMvcTest",
            "JdbcTest", "DataJdbcTest", "AutoConfigureMockMvc", "AutoConfigureTestDatabase");

    /** Klassen mit diesen Annotationen wirken auf den ganzen Kontext (alle Kontext-Tests). */
    static final Set<String> GLOBAL_ANNOTATIONS = Set.of("Configuration", "ControllerAdvice",
            "RestControllerAdvice", "SpringBootApplication", "EnableAutoConfiguration", "ConfigurationProperties");

    static final Pattern IDENT = Pattern.compile("[A-Za-z_$][A-Za-z0-9_$]*");
    static final Pattern TYPE_DECL = Pattern.compile("(?<![.\\w])(?:class|interface|enum|record)\\s+([A-Za-z_]\\w*)");
    static final Pattern ANNOTATION = Pattern.compile("@([A-Za-z_]\\w*)");
    static final Pattern PACKAGE = Pattern.compile("(?m)^\\s*package\\s+([\\w.]+)\\s*;");
    static final Pattern MAPPING = Pattern.compile("@(Get|Post|Put|Delete|Patch|Request)Mapping\\b\\s*(?:\\(([^)]*)\\))?");
    static final Pattern PLACEHOLDER = Pattern.compile("\"\\$\\$(\\d+)\"");
    static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ------------------------------------------------------------------ Datentypen

    /** Eine Java-Datei aus src/main/java oder src/test/java. */
    static final class Src {
        String rel;
        String stem;
        String pkg = "";
        boolean test;
        Set<String> idents = new java.util.HashSet<>();
        List<String> strings = new ArrayList<>();
        Set<String> declared = new TreeSet<>();
        Set<String> annos = new TreeSet<>();
        String code = "";
        boolean testClass;
        boolean contextTest;
        boolean global;
        boolean controller;
        List<String> routes = new ArrayList<>();

        String qualified() { return pkg.isEmpty() ? stem : pkg + "." + stem; }
    }


    static final class Changes {
        String baseline = "";
        String problem;                       // gesetzt, wenn kein Vergleich moeglich war
        boolean nothingToCompare;             // Git-Vergleich ohne jeden Unterschied
        boolean implicitBase;                 // Vergleichsstand wurde nicht ausdruecklich angegeben
        Set<String> modified = new TreeSet<>();
        Set<String> deleted = new TreeSet<>();
    }

    static final class Link {
        final Src from;      // von welcher Klasse kommt die Auswirkung (null = Startpunkt)
        final String text;   // Beschreibung
        Link(Src from, String text) { this.from = from; this.text = text; }
    }

    static final class UsageError extends RuntimeException {
        UsageError(String m) { super(m); }
    }

    // ------------------------------------------------------------------ main

    public static void main(String[] args) {
        int rc;
        try {
            rc = run(args);
        } catch (UsageError e) {
            System.err.println("FEHLER: " + e.getMessage());
            rc = 2;
        } catch (Exception e) {
            e.printStackTrace();
            rc = 1;
        }
        System.out.flush();
        System.exit(rc);
    }

    static int run(String[] args) throws Exception {
        boolean all = false, list = false, dry = false, markGreen = false, help = false;
        String base = null;
        List<String> names = new ArrayList<>();

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            switch (a) {
                case "--all", "-a" -> all = true;
                case "--list", "-l" -> list = true;
                case "--dry-run", "-n" -> dry = true;
                case "--mark-green" -> markGreen = true;
                case "--erfolgreiche" -> { }
                case "--help", "-h", "/?" -> help = true;
                case "--base" -> {
                    if (i + 1 >= args.length) throw new UsageError("--base braucht einen Git-Verweis (z. B. main).");
                    base = args[++i];
                }
                case "--test", "--tests", "-t" -> {
                    int before = names.size();
                    while (i + 1 < args.length && !args[i + 1].startsWith("-")) addNames(names, args[++i]);
                    if (names.size() == before) throw new UsageError(a + " braucht mindestens einen Testnamen.");
                }
                default -> {
                    if (a.startsWith("-")) throw new UsageError("Unbekannte Option: " + a + "  (Hilfe: --help)");
                    addNames(names, a);   // Name ohne Option = Testname
                }
            }
        }

        if (help) { usage(); return 0; }
        if (!Files.exists(ROOT.resolve("pom.xml"))) {
            throw new UsageError("pom.xml nicht gefunden. Bitte im Projektordner starten: " + ROOT);
        }
        if (all && !names.isEmpty()) throw new UsageError("--all und --test passen nicht zusammen.");

        if (Arrays.asList(args).contains("--erfolgreiche")) {
            writeSuccessful();
            return 0;
        }

        if (markGreen) {
            writeSnapshot();
            System.out.println("    Stand als \"gruen\" gemerkt (.ci/last-green.txt).");
            return 0;
        }

        Files.deleteIfExists(SELECTION);   // alte Auswahl nie versehentlich verwenden

        Map<String, Src> srcs = loadSources();

        if (list) {
            System.out.println("Vorhandene Tests (" + testsOf(srcs).size() + "):");
            for (Src t : testsOf(srcs)) System.out.println("  " + t.stem + "   (" + t.qualified() + ")");
            return 0;
        }

        if (all) {
            System.out.println("Testauswahl: ALLE Tests (--all)");
            return emit(dry, "ALL", true, "");
        }
        if (!names.isEmpty()) {
            List<Src> tests = testsOf(srcs);
            List<String> mavenNames = resolveNames(names, tests);
            System.out.println("Testauswahl: nur die angegebenen Tests (" + mavenNames.size() + ")");
            for (String n : mavenNames) System.out.println("    " + n);
            System.out.println("    Hinweis: Dieser Lauf prueft nicht alle Aenderungen -> der Stand wird nicht als \"gruen\" gemerkt.");
            return emit(dry, "TESTS", false, String.join(",", mavenNames));
        }

        return auto(srcs, base, dry);
    }

    /** Schreibt die erfolgreichen Tests des letzten Laufs nach .ci/erfolgreiche-tests.txt. */
    static void writeSuccessful() throws Exception {
        Path reports = ROOT.resolve("target/surefire-reports");
        if (!Files.isDirectory(reports)) return;   // nichts getestet -> alte Liste behalten
        List<String> ok = new ArrayList<>();
        int total = 0;
        List<Path> files;
        try (Stream<Path> s = Files.list(reports)) {
            files = s.filter(p -> p.getFileName().toString().matches("TEST-.*\\.xml")).sorted().toList();
        }
        var builder = javax.xml.parsers.DocumentBuilderFactory.newInstance().newDocumentBuilder();
        for (Path file : files) {
            var cases = builder.parse(file.toFile()).getElementsByTagName("testcase");
            for (int i = 0; i < cases.getLength(); i++) {
                var t = (org.w3c.dom.Element) cases.item(i);
                total++;
                if (t.getElementsByTagName("failure").getLength() == 0
                        && t.getElementsByTagName("error").getLength() == 0
                        && t.getElementsByTagName("skipped").getLength() == 0) {
                    ok.add(t.getAttribute("classname").replaceAll(".*\\.", "") + ": " + t.getAttribute("name"));
                }
            }
        }
        if (total == 0) return;
        List<String> lines = new ArrayList<>();
        lines.add("Letzter Testlauf: " + LocalDateTime.now().format(STAMP));
        lines.add("Erfolgreich: " + ok.size() + " von " + total + " Tests");
        lines.add("");
        lines.addAll(ok);
        Files.createDirectories(STATE_DIR);
        Files.write(STATE_DIR.resolve("erfolgreiche-tests.txt"), lines, StandardCharsets.UTF_8);
        System.out.println("    Erfolgreich: " + ok.size() + " von " + total + " Tests (.ci/erfolgreiche-tests.txt)");
    }

    static void addNames(List<String> names, String arg) {
        for (String p : arg.split(",")) if (!p.isBlank()) names.add(p.trim());
    }

    static void usage() {
        System.out.println("""
                Testauswahl fuer die lokale Pipeline

                Aufruf (ueber die Pipeline, im Projektordner):
                  Windows:        .\\ci.cmd [Optionen]
                  Linux / macOS:  bash ci.sh [Optionen]

                Ohne Option: Es laufen nur die Tests, die von deinen Aenderungen betroffen sind.
                Gibt es keine relevante Aenderung, werden die Tests uebersprungen.

                Optionen:
                  --all, -a               alle Tests ausfuehren
                  --test, -t NAME [...]   nur diese Tests ausfuehren (mehrere durch Leerzeichen oder Komma)
                                          NAME = Klasse (RestaurantControllerTest), Klasse#methode,
                                          Teilname (Restaurant), Paket (service) oder Muster (*Controller*)
                  --list, -l              alle vorhandenen Tests anzeigen und beenden
                  --dry-run, -n           nur anzeigen, was laufen wuerde (nichts bauen, nichts testen)
                  --base REF              Aenderungen gegen diesen Git-Stand vergleichen (z. B. main)
                  --help, -h              diese Hilfe

                Beispiele:
                  bash ci.sh --all
                  bash ci.sh --test RestaurantControllerTest UserServiceDiffblueTest
                  bash ci.sh --test service
                  bash ci.sh --dry-run
                """);
    }

    /** Schreibt die Auswahl fuer ci.sh / ci.ps1 (ausser bei --dry-run). */
    static int emit(boolean dry, String mode, boolean mark, String tests) throws IOException {
        if (dry) {
            System.out.println();
            System.out.println("    (--dry-run: es wird nichts gebaut und nichts getestet)");
            return 0;
        }
        Files.createDirectories(STATE_DIR);
        Files.writeString(SELECTION, mode + "|" + (mark ? "1" : "0") + "|" + tests + "\n", StandardCharsets.UTF_8);
        return 0;
    }

    // ------------------------------------------------------------------ Quellen einlesen

    static Map<String, Src> loadSources() throws IOException {
        Map<String, Src> map = new TreeMap<>();
        for (String dir : new String[]{MAIN_JAVA, TEST_JAVA}) {
            Path d = ROOT.resolve(dir);
            if (!Files.isDirectory(d)) continue;
            List<Path> files;
            try (Stream<Path> w = Files.walk(d)) {
                files = w.filter(p -> Files.isRegularFile(p) && p.toString().endsWith(".java")).sorted().collect(Collectors.toList());
            }
            for (Path p : files) {
                Src s = parse(rel(p), dir.equals(TEST_JAVA), readText(p));
                map.put(s.rel, s);
            }
        }
        return map;
    }

    static String rel(Path p) {
        return ROOT.relativize(p.toAbsolutePath()).toString().replace('\\', '/');
    }

    static String readText(Path p) throws IOException {
        byte[] b = Files.readAllBytes(p);
        try {
            return StandardCharsets.UTF_8.newDecoder().decode(java.nio.ByteBuffer.wrap(b)).toString();
        } catch (java.nio.charset.CharacterCodingException e) {
            return new String(b, StandardCharsets.ISO_8859_1);
        }
    }

    static List<Src> testsOf(Map<String, Src> srcs) {
        return srcs.values().stream().filter(s -> s.testClass).collect(Collectors.toList());
    }

    /**
     * Zerlegt eine Java-Datei: Kommentare weg, Strings in eine Liste ausgelagert
     * (im Code steht dann "$$0", "$$1", ...), danach Namen, Typen und Annotationen sammeln.
     */
    static Src parse(String rel, boolean test, String text) {
        Src s = new Src();
        s.rel = rel;
        s.test = test;
        String file = rel.substring(rel.lastIndexOf('/') + 1);
        s.stem = file.substring(0, file.length() - ".java".length());

        StringBuilder code = new StringBuilder(text.length());
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (c == '/' && i + 1 < n && text.charAt(i + 1) == '/') {
                while (i < n && text.charAt(i) != '\n') i++;
            } else if (c == '/' && i + 1 < n && text.charAt(i + 1) == '*') {
                int e = text.indexOf("*/", i + 2);
                i = e < 0 ? n : e + 2;
                code.append(' ');
            } else if (c == '"') {
                StringBuilder sb = new StringBuilder();
                if (text.startsWith("\"\"\"", i)) {                       // Textblock
                    int j = i + 3;
                    while (j < n && !text.startsWith("\"\"\"", j)) {
                        if (text.charAt(j) == '\\' && j + 1 < n) j++;
                        sb.append(text.charAt(j));
                        j++;
                    }
                    i = Math.min(n, j + 3);
                } else {
                    int j = i + 1;
                    while (j < n && text.charAt(j) != '"' && text.charAt(j) != '\n') {
                        if (text.charAt(j) == '\\' && j + 1 < n) j++;
                        sb.append(text.charAt(j));
                        j++;
                    }
                    i = j + 1;
                }
                code.append("\"$$").append(s.strings.size()).append('"');
                s.strings.add(sb.toString());
            } else if (c == '\'') {                                        // char-Literal wie '"'
                int j = i + 1;
                while (j < n && text.charAt(j) != '\'' && text.charAt(j) != '\n') {
                    if (text.charAt(j) == '\\') j++;
                    j++;
                }
                i = j + 1;
                code.append("' '");
            } else {
                code.append(c);
                i++;
            }
        }
        s.code = code.toString();

        Matcher m = IDENT.matcher(s.code);
        while (m.find()) s.idents.add(m.group());
        m = TYPE_DECL.matcher(s.code);
        while (m.find()) s.declared.add(m.group(1));
        s.declared.add(s.stem);
        m = ANNOTATION.matcher(s.code);
        while (m.find()) s.annos.add(m.group(1));
        m = PACKAGE.matcher(s.code);
        if (m.find()) s.pkg = m.group(1);

        if (test) {
            s.testClass = s.annos.stream().anyMatch(TEST_ANNOTATIONS::contains);
            s.contextTest = s.annos.stream().anyMatch(CONTEXT_TEST_ANNOTATIONS::contains);
        } else {
            analyzeMain(s);
        }
        return s;
    }

    static void analyzeMain(Src s) {
        boolean conditional = s.annos.stream().anyMatch(a -> a.startsWith("ConditionalOn") || a.equals("Profile"));
        boolean runner = Pattern.compile("\\b(implements|extends)\\b[^{]*\\b(ApplicationRunner|CommandLineRunner)\\b")
                .matcher(s.code).find();
        boolean enable = s.annos.stream().anyMatch(a -> a.startsWith("Enable"));
        // Bedingte Beans (@ConditionalOn..., @Profile) sind in den Tests normalerweise aus -> nicht global.
        s.global = !conditional && (runner || enable || s.annos.stream().anyMatch(GLOBAL_ANNOTATIONS::contains));

        s.controller = s.annos.contains("RestController") || s.annos.contains("Controller");
        if (!s.controller) return;

        Matcher cm = Pattern.compile("(?<![.\\w])class\\s+" + Pattern.quote(s.stem) + "\\b").matcher(s.code);
        int classIdx = cm.find() ? cm.start() : 0;
        String base = "";
        List<String> sub = new ArrayList<>();
        boolean anyMethod = false;
        Matcher m = MAPPING.matcher(s.code);
        while (m.find()) {
            List<String> paths = placeholders(s, m.group(2));
            if (m.start() < classIdx) {
                if (m.group(1).equals("Request") && !paths.isEmpty()) base = paths.get(0);
            } else {
                anyMethod = true;
                if (paths.isEmpty()) sub.add("");
                else sub.addAll(paths);
            }
        }
        if (!anyMethod) sub.add("");
        for (String p : sub) {
            String full = ("/" + base + "/" + p).replaceAll("/+", "/");
            if (full.length() > 1 && full.endsWith("/")) full = full.substring(0, full.length() - 1);
            s.routes.add(full);
        }
    }

    static List<String> placeholders(Src s, String args) {
        List<String> out = new ArrayList<>();
        if (args == null) return out;
        Matcher m = PLACEHOLDER.matcher(args);
        while (m.find()) out.add(s.strings.get(Integer.parseInt(m.group(1))));
        return out;
    }

    // ------------------------------------------------------------------ --test: Namen aufloesen

    static List<String> resolveNames(List<String> wanted, List<Src> tests) {
        if (tests.isEmpty()) throw new UsageError("Im Projekt wurden keine Tests gefunden.");
        Set<String> result = new LinkedHashSet<>();
        for (String w : wanted) {
            String cls = w, method = "";
            int hash = w.indexOf('#');
            if (hash >= 0) { cls = w.substring(0, hash); method = w.substring(hash); }
            String key = cls.toLowerCase(Locale.ROOT);

            List<Src> hit = new ArrayList<>();
            if (key.contains("*") || key.contains("?")) {
                Pattern p = globToRegex(key);
                for (Src t : tests) if (p.matcher(t.stem.toLowerCase(Locale.ROOT)).matches()
                        || p.matcher(t.qualified().toLowerCase(Locale.ROOT)).matches()) hit.add(t);
            } else {
                for (Src t : tests) if (t.stem.equalsIgnoreCase(cls) || t.qualified().equalsIgnoreCase(cls)) hit.add(t);
                if (hit.isEmpty()) {
                    for (Src t : tests) if (t.qualified().toLowerCase(Locale.ROOT).contains(key)) hit.add(t);
                }
            }
            if (hit.isEmpty()) {
                StringBuilder sb = new StringBuilder("Kein Test passt zu \"" + w + "\". Vorhandene Tests:");
                for (Src t : tests) sb.append("\n    ").append(t.stem);
                throw new UsageError(sb.toString());
            }
            if (!method.isEmpty() && hit.size() > 1) {
                throw new UsageError("\"" + w + "\" ist nicht eindeutig (" + hit.size()
                        + " Klassen passen). Bitte den Klassennamen genauer angeben.");
            }
            for (Src t : hit) {
                result.add(t.stem + method);
                if (method.isEmpty() && t.idents.contains("Nested")) result.add(t.stem + "$*");
            }
        }
        return new ArrayList<>(result);
    }

    static Pattern globToRegex(String glob) {
        StringBuilder sb = new StringBuilder();
        for (char c : glob.toCharArray()) {
            if (c == '*') sb.append(".*");
            else if (c == '?') sb.append('.');
            else sb.append(Pattern.quote(String.valueOf(c)));
        }
        return Pattern.compile(sb.toString());
    }

    // ------------------------------------------------------------------ Automatik

    static int auto(Map<String, Src> srcs, String baseOpt, boolean dry) throws Exception {
        System.out.println("Testauswahl (automatisch)");
        Changes ch = detectChanges(baseOpt);

        if (ch.problem != null) {
            System.out.println("    " + ch.problem);
            System.out.println("    -> sicherheitshalber laufen ALLE Tests.");
            return emit(dry, "ALL", true, "");
        }
        System.out.println("    Vergleich mit: " + ch.baseline);
        if (ch.nothingToCompare) {
            System.out.println("    Es gibt noch keinen geprueften Stand und keinen Unterschied zum Vergleichsstand.");
            System.out.println("    -> erster Lauf: ALLE Tests (danach gilt dieser Stand als Vergleich).");
            return emit(dry, "ALL", true, "");
        }

        List<String> allChanged = new ArrayList<>(ch.modified);
        allChanged.addAll(ch.deleted);
        if (allChanged.isEmpty()) {
            System.out.println("    Keine Aenderung an Quelltext, Tests oder Build-Dateien.");
            System.out.println("    -> Tests werden uebersprungen (es wird nur gebaut).");
            return emit(dry, "NONE", true, "");
        }
        System.out.println("    Geaenderte Dateien (" + allChanged.size() + "):");
        for (String p : ch.modified) System.out.println("      geaendert  " + p);
        for (String p : ch.deleted) System.out.println("      geloescht  " + p);

        // ---- Sicherheitsnetz: bei diesen Dateien laufen immer alle Tests
        List<String> allReasons = new ArrayList<>();
        for (String p : allChanged) {
            if (BUILD_FILES.contains(p) || p.startsWith(".mvn/")) {
                allReasons.add(p + " (Build-/Pipeline-Datei)");
            } else if (p.startsWith("src/") && !p.endsWith(".java")) {
                allReasons.add(p + " (Konfiguration/Ressource, wirkt auf alle Tests)");
            } else if (p.endsWith("/package-info.java") || p.endsWith("/module-info.java")) {
                allReasons.add(p + " (package-info/module-info)");
            } else if (p.endsWith(".java") && !p.startsWith(MAIN_JAVA) && !p.startsWith(TEST_JAVA)) {
                allReasons.add(p + " (Java-Datei ausserhalb von src/main/java und src/test/java)");
            }
        }
        if (!allReasons.isEmpty()) {
            System.out.println("    Sicherheitsnetz -> ALLE Tests wegen:");
            for (String r : allReasons) System.out.println("      " + r);
            return emit(dry, "ALL", true, "");
        }

        // ---- Abhaengigkeiten aufbauen
        List<Src> all = new ArrayList<>(srcs.values());
        Map<String, List<Src>> byName = new HashMap<>();
        for (Src s : all) for (String d : s.declared) byName.computeIfAbsent(d, k -> new ArrayList<>()).add(s);

        Map<Src, Map<Src, String>> uses = new HashMap<>();   // Datei -> (Datei, die sie braucht -> Art)
        for (Src s : all) {
            for (String id : s.idents) {
                List<Src> targets = byName.get(id);
                if (targets == null) continue;
                for (Src t : targets) {
                    if (t == s) continue;
                    if (!s.test && t.test) continue;         // Hauptcode kennt keine Testklassen
                    uses.computeIfAbsent(s, k -> new LinkedHashMap<>()).putIfAbsent(t, "nennt");
                }
            }
        }
        // Tests, die Controller nur ueber URLs aufrufen (MockMvc): URL-Verbindung
        for (Src c : all) {
            if (!c.controller) continue;
            for (Src t : all) {
                if (!t.test || t == c) continue;
                if (callsController(t, c)) uses.computeIfAbsent(t, k -> new LinkedHashMap<>()).putIfAbsent(c, "URL");
            }
        }
        Map<Src, List<Src>> usedBy = new HashMap<>();
        for (Map.Entry<Src, Map<Src, String>> e : uses.entrySet())
            for (Src target : e.getValue().keySet())
                usedBy.computeIfAbsent(target, k -> new ArrayList<>()).add(e.getKey());

        // ---- Startpunkte: geaenderte Dateien
        Map<Src, Link> reached = new LinkedHashMap<>();
        Deque<Src> queue = new ArrayDeque<>();
        Set<String> deletedNames = new TreeSet<>();
        for (String p : ch.modified) {
            Src s = srcs.get(p);
            if (s == null) {
                System.out.println("    Datei nicht lesbar/zuordenbar: " + p + " -> ALLE Tests.");
                return emit(dry, "ALL", true, "");
            }
            reached.put(s, new Link(null, "geaendert"));
            queue.add(s);
        }
        for (String p : ch.deleted) {
            String file = p.substring(p.lastIndexOf('/') + 1);
            deletedNames.add(file.substring(0, file.length() - ".java".length()));
        }
        for (Src s : all) {
            if (reached.containsKey(s)) continue;
            for (String d : deletedNames) {
                if (s.idents.contains(d)) {
                    reached.put(s, new Link(null, "nennt die geloeschte Klasse " + d));
                    queue.add(s);
                    break;
                }
            }
        }

        // ---- Wer haengt (auch indirekt) von den Aenderungen ab?
        while (!queue.isEmpty()) {
            Src cur = queue.poll();
            for (Src dep : usedBy.getOrDefault(cur, List.of())) {
                if (reached.containsKey(dep)) continue;
                reached.put(dep, new Link(cur, "nennt"));
                queue.add(dep);
            }
        }

        Map<Src, String> chosen = new LinkedHashMap<>();   // Test -> Begruendung
        for (Src s : reached.keySet()) {
            if (s.testClass) chosen.put(s, explain(s, reached, uses));
        }

        // ---- Aenderung wirkt auf den ganzen Spring-Kontext (Config, Exception-Handler, Runner ...)
        for (Map.Entry<Src, Link> e : reached.entrySet()) {
            Src g = e.getKey();
            if (g.test || !g.global) continue;
            for (Src t : all) {
                if (t.testClass && t.contextTest && !chosen.containsKey(t)) {
                    chosen.put(t, t.stem + " --Spring-Kontext--> " + explain(g, reached, uses));
                }
            }
        }
        // Controller ohne erkennbare URL: alle Kontext-Tests vorsichtshalber mitnehmen
        for (Src c : reached.keySet()) {
            if (c.controller && c.routes.isEmpty()) {
                for (Src t : all) {
                    if (t.testClass && t.contextTest && !chosen.containsKey(t))
                        chosen.put(t, t.stem + " --Spring-Kontext--> " + c.stem + " (URL nicht erkennbar)");
                }
            }
        }

        // ---- Ausgabe
        List<String> affectedMain = new ArrayList<>();
        for (Src s : reached.keySet()) if (!s.test) affectedMain.add(s.stem);
        if (!affectedMain.isEmpty()) {
            System.out.println("    Betroffene Klassen: " + String.join(", ", affectedMain));
        }

        List<Src> allTests = testsOf(srcs);
        if (chosen.isEmpty()) {
            System.out.println("    Kein vorhandener Test deckt diese Aenderung ab.");
            System.out.println("    -> Tests werden uebersprungen (es wird nur gebaut).");
            return emit(dry, "NONE", true, "");
        }
        System.out.println("    Es laufen " + chosen.size() + " von " + allTests.size() + " Tests:");
        for (Map.Entry<Src, String> e : chosen.entrySet())
            System.out.println("      " + e.getValue());
        List<String> skipped = new ArrayList<>();
        for (Src t : allTests) if (!chosen.containsKey(t)) skipped.add(t.stem);
        if (!skipped.isEmpty()) System.out.println("    Nicht betroffen (" + skipped.size() + "): " + String.join(", ", skipped));

        List<String> mvn = new ArrayList<>();
        for (Src t : chosen.keySet()) {
            mvn.add(t.stem);
            if (t.idents.contains("Nested")) mvn.add(t.stem + "$*");
        }
        return emit(dry, "TESTS", true, String.join(",", mvn));
    }

    /** Kette "Test -> ... -> geaenderte Datei" als Text. */
    static String explain(Src s, Map<Src, Link> reached, Map<Src, Map<Src, String>> uses) {
        StringBuilder sb = new StringBuilder();
        Src cur = s;
        int guard = 0;
        while (cur != null && guard++ < 50) {
            Link l = reached.get(cur);
            if (l == null) break;
            if (l.from == null) {
                sb.append(cur.stem).append(" (").append(l.text).append(")");
                break;
            }
            String via = uses.getOrDefault(cur, Map.of()).getOrDefault(l.from, "nennt");
            sb.append(cur.stem).append(via.equals("URL") ? " --URL--> " : " --> ");
            cur = l.from;
        }
        return sb.toString();
    }

    /** Ruft die Testdatei die Pfade dieses Controllers auf? (aus den Text-Literalen der Testdatei) */
    static boolean callsController(Src test, Src controller) {
        for (String route : controller.routes) {
            List<String> pieces = new ArrayList<>();
            for (String piece : route.split("\\{[^}]*\\}", -1)) if (!piece.isEmpty()) pieces.add(piece);
            if (pieces.isEmpty()) continue;
            boolean all = true;
            for (String piece : pieces) {
                boolean found = false;
                for (String lit : test.strings) {
                    if (lit.contains(piece)) { found = true; break; }
                }
                if (!found) { all = false; break; }
            }
            if (all) return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ Aenderungen erkennen

    static Changes detectChanges(String baseOpt) throws Exception {
        if (baseOpt == null && Files.exists(SNAPSHOT)) return snapshotChanges();
        return gitChanges(baseOpt);
    }

    /** Vergleich mit dem Stand des letzten gruenen Laufs (Datei-Pruefsummen, braucht kein Git). */
    static Changes snapshotChanges() throws Exception {
        Changes c = new Changes();
        Map<String, String> old = new TreeMap<>();
        String stamp = "?";
        for (String line : Files.readAllLines(SNAPSHOT, StandardCharsets.UTF_8)) {
            if (line.startsWith("# gruen:")) { stamp = line.substring("# gruen:".length()).trim(); continue; }
            if (line.startsWith("#") || line.isBlank()) continue;
            int sp = line.indexOf(' ');
            if (sp > 0) old.put(line.substring(sp + 1), line.substring(0, sp));
        }
        Map<String, String> cur = hashRelevant();
        for (Map.Entry<String, String> e : cur.entrySet()) {
            String o = old.get(e.getKey());
            if (o == null || !o.equals(e.getValue())) c.modified.add(e.getKey());
        }
        for (String p : old.keySet()) if (!cur.containsKey(p)) c.deleted.add(p);
        c.baseline = "letzter gruener Lauf (" + stamp + ")";
        return c;
    }

    static Changes gitChanges(String baseOpt) throws Exception {
        Changes c = new Changes();
        String env = System.getenv("CI_BASE");
        c.implicitBase = baseOpt == null && (env == null || env.isBlank());

        if (git("rev-parse", "--is-inside-work-tree").rc != 0) {
            c.problem = "Kein letzter gruener Lauf bekannt und kein Git-Repository gefunden.";
            return c;
        }
        List<String> cands = new ArrayList<>();
        if (baseOpt != null) cands.add(baseOpt);
        else {
            if (env != null && !env.isBlank()) cands.add(env.trim());
            cands.addAll(Arrays.asList("origin/main", "main", "origin/master", "master"));
        }
        String ref = null;
        for (String cand : cands) {
            if (git("rev-parse", "--verify", "--quiet", cand + "^{commit}").rc == 0) { ref = cand; break; }
        }
        if (ref == null) {
            if (baseOpt != null) throw new UsageError("Git-Verweis \"" + baseOpt + "\" nicht gefunden.");
            c.problem = "Kein letzter gruener Lauf bekannt und kein Vergleichsstand (main) in Git gefunden.";
            return c;
        }
        Res mb = git("merge-base", "HEAD", ref);
        String from = mb.rc == 0 && !mb.out.isBlank() ? mb.out.trim() : ref;
        Res diff = git("diff", "--name-only", "--no-renames", "-z", from);
        Res untracked = git("ls-files", "--others", "--exclude-standard", "-z");
        if (diff.rc != 0 || untracked.rc != 0) {
            c.problem = "Git-Vergleich ist fehlgeschlagen.";
            return c;
        }
        c.baseline = "Git-Stand " + ref + " (kein letzter gruener Lauf gespeichert)";

        Set<String> names = new TreeSet<>();
        for (String n : (diff.out + "\0" + untracked.out).split("\0")) if (!n.isBlank()) names.add(n.replace('\\', '/'));
        c.nothingToCompare = names.isEmpty() && c.implicitBase;
        for (String n : names) {
            if (!isRelevant(n)) continue;
            if (Files.exists(ROOT.resolve(n))) c.modified.add(n); else c.deleted.add(n);
        }
        return c;
    }

    record Res(int rc, String out) { }

    static Res git(String... args) {
        List<String> cmd = new ArrayList<>(List.of("git", "-c", "core.quotepath=off"));
        cmd.addAll(Arrays.asList(args));
        try {
            Process p = new ProcessBuilder(cmd).directory(ROOT.toFile())
                    .redirectError(ProcessBuilder.Redirect.DISCARD).start();
            byte[] out;
            try (InputStream in = p.getInputStream()) { out = in.readAllBytes(); }
            return new Res(p.waitFor(), new String(out, StandardCharsets.UTF_8));
        } catch (IOException | InterruptedException e) {
            return new Res(-1, "");
        }
    }

    // ------------------------------------------------------------------ Stand "gruen" merken

    /** Dateien, die fuer die Testauswahl zaehlen. Alles andere (Doku, README, CI-Skripte) wird ignoriert. */
    static boolean isRelevant(String rel) {
        if (rel.contains("/target/")) return false;
        return rel.startsWith("src/") || BUILD_FILES.contains(rel) || rel.startsWith(".mvn/");
    }

    static Map<String, String> hashRelevant() throws Exception {
        Map<String, String> map = new TreeMap<>();
        List<Path> files = new ArrayList<>();
        for (String d : new String[]{"src", ".mvn"}) {
            Path dir = ROOT.resolve(d);
            if (Files.isDirectory(dir)) {
                try (Stream<Path> w = Files.walk(dir)) {
                    w.filter(Files::isRegularFile).forEach(files::add);
                }
            }
        }
        for (String f : BUILD_FILES) {
            Path p = ROOT.resolve(f);
            if (Files.isRegularFile(p)) files.add(p);
        }
        for (Path p : files) {
            String r = rel(p);
            if (isRelevant(r)) map.put(r, sha1(Files.readAllBytes(p)));
        }
        return map;
    }

    /** Pruefsumme ohne Zeilenende-Zeichen (CRLF/LF-Unterschiede zaehlen nicht als Aenderung). */
    static String sha1(byte[] data) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream(data.length);
        for (byte b : data) if (b != '\r') bos.write(b);
        byte[] d = MessageDigest.getInstance("SHA-1").digest(bos.toByteArray());
        StringBuilder sb = new StringBuilder();
        for (byte b : d) sb.append(String.format("%02x", b));
        return sb.toString();
    }

    static void writeSnapshot() throws Exception {
        Files.createDirectories(STATE_DIR);
        List<String> lines = new ArrayList<>();
        lines.add("# Von SelectTests.java erzeugt. Nicht von Hand aendern, nicht einchecken (.ci/ steht in .gitignore).");
        lines.add("# gruen: " + LocalDateTime.now().format(STAMP));
        for (Map.Entry<String, String> e : hashRelevant().entrySet()) lines.add(e.getValue() + " " + e.getKey());
        Files.write(SNAPSHOT, lines, StandardCharsets.UTF_8);
    }
}
