import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Startet die Stromkosten-App als Webanwendung.
 * Nach dem Start im Browser http://localhost:8080 öffnen.
 * Die Daten landen wie bei der Konsolen-App in stromdaten.csv.
 */
public class WebApp {
    private static final int PORT = 8080;
    private static final Path HTML_DATEI = Path.of("web", "index.html");
    private static final Object SPERRE = new Object();

    private static List<Monat> monate;

    public static void main(String[] args) throws IOException {
        monate = MonatSpeicher.laden();

        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);
        server.createContext("/", WebApp::startseite);
        server.createContext("/api/daten", WebApp::daten);
        server.createContext("/api/woche", WebApp::wocheSpeichern);
        server.createContext("/api/woche/loeschen", WebApp::wocheLoeschen);
        server.start();

        System.out.println(monate.size() + " Monat(e) aus " + MonatSpeicher.DATEI + " geladen.");
        System.out.println("Stromkosten-App läuft auf http://localhost:" + PORT + "  (Beenden mit Strg+C oder Stop in IntelliJ)");
    }

    private static void startseite(HttpExchange ex) throws IOException {
        if (!ex.getRequestURI().getPath().equals("/")) {
            senden(ex, 404, "text/plain", "Nicht gefunden");
            return;
        }
        if (!Files.exists(HTML_DATEI)) {
            senden(ex, 500, "text/plain", HTML_DATEI.toAbsolutePath()
                    + " nicht gefunden. Bitte die App im Projektordner starten.");
            return;
        }
        senden(ex, 200, "text/html", Files.readString(HTML_DATEI, StandardCharsets.UTF_8));
    }

    private static void daten(HttpExchange ex) throws IOException {
        synchronized (SPERRE) {
            senden(ex, 200, "application/json", alsJson());
        }
    }

    private static void wocheSpeichern(HttpExchange ex) throws IOException {
        if (!pruefePost(ex)) {
            return;
        }
        try {
            Map<String, String> p = formularLesen(ex);
            String name = monatsname(p);
            int jahr = Integer.parseInt(p.get("jahr"));
            int woche = Integer.parseInt(p.get("woche"));
            double pc = zahl(p.get("pcStunden"));
            double monitor = zahl(p.get("monitorStunden"));
            if (woche < 1 || woche > 5 || pc < 0 || pc > 168 || monitor < 0 || monitor > 168) {
                throw new IllegalArgumentException("Werte außerhalb des erlaubten Bereichs");
            }
            synchronized (SPERRE) {
                Monat monat = MonatSpeicher.finden(monate, name, jahr);
                if (monat == null) {
                    monat = new Monat(name, jahr);
                    monate.add(monat);
                }
                monat.wocheEintragen(new Woche(woche, pc, monitor));
                MonatSpeicher.speichern(monate);
                senden(ex, 200, "application/json", alsJson());
            }
        } catch (RuntimeException e) {
            senden(ex, 400, "text/plain", "Ungültige Eingabe: " + e.getMessage());
        }
    }

    private static void wocheLoeschen(HttpExchange ex) throws IOException {
        if (!pruefePost(ex)) {
            return;
        }
        try {
            Map<String, String> p = formularLesen(ex);
            String name = monatsname(p);
            int jahr = Integer.parseInt(p.get("jahr"));
            int woche = Integer.parseInt(p.get("woche"));
            synchronized (SPERRE) {
                Monat monat = MonatSpeicher.finden(monate, name, jahr);
                if (monat != null && monat.wocheLoeschen(woche)) {
                    if (monat.getWochen().isEmpty()) {
                        monate.remove(monat);
                    }
                    MonatSpeicher.speichern(monate);
                }
                senden(ex, 200, "application/json", alsJson());
            }
        } catch (RuntimeException e) {
            senden(ex, 400, "text/plain", "Ungültige Eingabe: " + e.getMessage());
        }
    }

    // ---------- Hilfsmethoden ----------

    private static String alsJson() {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format(Locale.ROOT,
                "{\"laptopWatt\":%s,\"monitorWatt\":%s,\"preis\":%s,\"monate\":[",
                Laptop.STANDARD_WATT, Monitor.STANDARD_WATT, Strompreis.getInstance().getPreis()));
        boolean ersterMonat = true;
        for (Monat monat : MonatSpeicher.sortiert(monate)) {
            if (!ersterMonat) sb.append(',');
            ersterMonat = false;
            sb.append(String.format(Locale.ROOT,
                    "{\"monat\":\"%s\",\"nummer\":%d,\"jahr\":%d,\"kosten\":%.4f,\"kwh\":%.4f,\"pcStunden\":%s,\"monitorStunden\":%s,\"wochen\":[",
                    monat.getMonat(), monat.getMonatsNummer(), monat.getJahr(), monat.getGeld(),
                    monat.getKwh(), monat.getPcStunden(), monat.getMonitorStunden()));
            boolean ersteWoche = true;
            for (Woche woche : monat.getWochen()) {
                if (!ersteWoche) sb.append(',');
                ersteWoche = false;
                sb.append(String.format(Locale.ROOT,
                        "{\"woche\":%d,\"pcStunden\":%s,\"monitorStunden\":%s,\"kosten\":%.4f}",
                        woche.getNummer(), woche.getPcStunden(), woche.getMonitorStunden(), woche.getKosten()));
            }
            sb.append("]}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static boolean pruefePost(HttpExchange ex) throws IOException {
        if (!"POST".equals(ex.getRequestMethod())) {
            senden(ex, 405, "text/plain", "Nur POST erlaubt");
            return false;
        }
        return true;
    }

    private static Map<String, String> formularLesen(HttpExchange ex) throws IOException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> werte = new HashMap<>();
        for (String paar : body.split("&")) {
            int i = paar.indexOf('=');
            if (i > 0) {
                werte.put(URLDecoder.decode(paar.substring(0, i), StandardCharsets.UTF_8),
                        URLDecoder.decode(paar.substring(i + 1), StandardCharsets.UTF_8));
            }
        }
        return werte;
    }

    private static String monatsname(Map<String, String> p) {
        String name = Monat.monatsnameFinden(String.valueOf(p.get("monat")));
        if (name == null) {
            throw new IllegalArgumentException("Unbekannter Monat");
        }
        return name;
    }

    private static double zahl(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }
        return Double.parseDouble(text.trim().replace(',', '.'));
    }

    private static void senden(HttpExchange ex, int status, String typ, String inhalt) throws IOException {
        byte[] bytes = inhalt.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", typ + "; charset=utf-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(bytes);
        }
    }
}
