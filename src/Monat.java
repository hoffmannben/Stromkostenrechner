import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

public class Monat {
    public static final String[] MONATSNAMEN = {
            "Januar", "Februar", "März", "April", "Mai", "Juni",
            "Juli", "August", "September", "Oktober", "November", "Dezember"
    };

    private String monat;
    private int jahr;
    private TreeMap<Integer, Woche> wochen = new TreeMap<>();

    public Monat(String monat, int jahr) {
        this.monat = monat;
        this.jahr = jahr;
    }

    // Wandelt z.B. "11", "nov", "november" oder "Maerz" in den richtigen Monatsnamen um
    public static String monatsnameFinden(String eingabe) {
        String e = eingabe.trim().toLowerCase().replace("ae", "ä");
        try {
            int nummer = Integer.parseInt(e);
            if (nummer >= 1 && nummer <= 12) {
                return MONATSNAMEN[nummer - 1];
            }
            return null;
        } catch (NumberFormatException ignored) {
        }
        if (e.length() < 3) {
            return null;
        }
        for (String name : MONATSNAMEN) {
            if (name.toLowerCase().startsWith(e)) {
                return name;
            }
        }
        return null;
    }

    public int getMonatsNummer() {
        for (int i = 0; i < MONATSNAMEN.length; i++) {
            if (MONATSNAMEN[i].equals(monat)) {
                return i + 1;
            }
        }
        return 0;
    }

    public void wocheEintragen(Woche woche) {
        wochen.put(woche.getNummer(), woche);
    }

    public boolean wocheLoeschen(int nummer) {
        return wochen.remove(nummer) != null;
    }

    public List<Woche> getWochen() {
        return new ArrayList<>(wochen.values());
    }

    public double getGeld() {
        double summe = 0;
        for (Woche woche : wochen.values()) {
            summe += woche.getKosten();
        }
        return summe;
    }

    public double getPcStunden() {
        double summe = 0;
        for (Woche woche : wochen.values()) {
            summe += woche.getPcStunden();
        }
        return summe;
    }

    public double getMonitorStunden() {
        double summe = 0;
        for (Woche woche : wochen.values()) {
            summe += woche.getMonitorStunden();
        }
        return summe;
    }

    public double getKwh() {
        double summe = 0;
        for (Woche woche : wochen.values()) {
            summe += Calculator.kwh(woche);
        }
        return summe;
    }

    public String getMonat() {
        return monat;
    }
    public int getJahr() {
        return jahr;
    }
    public String getBezeichnung() {
        return monat + " " + jahr;
    }
}
