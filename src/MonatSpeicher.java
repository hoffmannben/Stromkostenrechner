import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Speichert alle Monate in einer lesbaren CSV-Datei (stromdaten.csv),
 * die mit ins Git-Repository committet werden kann.
 *
 * Format pro Zeile: jahr;monat;woche;pcStunden;monitorStunden
 */
public class MonatSpeicher {
    public static final Path DATEI = Path.of("stromdaten.csv");
    private static final String KOPFZEILE = "jahr;monat;woche;pcStunden;monitorStunden";

    public static void speichern(List<Monat> monate) {
        List<String> zeilen = new ArrayList<>();
        zeilen.add(KOPFZEILE);
        for (Monat monat : sortiert(monate)) {
            for (Woche woche : monat.getWochen()) {
                zeilen.add(String.format(Locale.ROOT, "%d;%s;%d;%.2f;%.2f",
                        monat.getJahr(), monat.getMonat(), woche.getNummer(),
                        woche.getPcStunden(), woche.getMonitorStunden()));
            }
        }
        try {
            Files.write(DATEI, zeilen, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Fehler beim Speichern: " + e.getMessage());
        }
    }

    public static List<Monat> laden() {
        List<Monat> monate = new ArrayList<>();
        if (!Files.exists(DATEI)) {
            return monate;
        }
        try {
            List<String> zeilen = Files.readAllLines(DATEI, StandardCharsets.UTF_8);
            for (int i = 1; i < zeilen.size(); i++) {
                String zeile = zeilen.get(i).trim();
                if (zeile.isEmpty()) {
                    continue;
                }
                String[] teile = zeile.split(";");
                try {
                    int jahr = Integer.parseInt(teile[0]);
                    String name = teile[1];
                    int nummer = Integer.parseInt(teile[2]);
                    double pc = Double.parseDouble(teile[3]);
                    double monitor = Double.parseDouble(teile[4]);

                    Monat monat = finden(monate, name, jahr);
                    if (monat == null) {
                        monat = new Monat(name, jahr);
                        monate.add(monat);
                    }
                    monat.wocheEintragen(new Woche(nummer, pc, monitor));
                } catch (RuntimeException e) {
                    System.out.println("Zeile " + (i + 1) + " in " + DATEI + " wird übersprungen: " + zeile);
                }
            }
        } catch (IOException e) {
            System.out.println("Fehler beim Laden: " + e.getMessage());
        }
        return sortiert(monate);
    }

    public static Monat finden(List<Monat> monate, String name, int jahr) {
        for (Monat monat : monate) {
            if (monat.getMonat().equals(name) && monat.getJahr() == jahr) {
                return monat;
            }
        }
        return null;
    }

    public static List<Monat> sortiert(List<Monat> monate) {
        List<Monat> kopie = new ArrayList<>(monate);
        kopie.sort(Comparator.comparingInt(Monat::getJahr).thenComparingInt(Monat::getMonatsNummer));
        return kopie;
    }
}
