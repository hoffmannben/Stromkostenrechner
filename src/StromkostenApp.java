import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

public class StromkostenApp {
    private Scanner scanner = new Scanner(System.in);
    private List<Monat> monate;
    private Monat aktuellerMonat;

    public void starten() {
        monate = MonatSpeicher.laden();
        System.out.println(monate.size() + " Monat(e) aus " + MonatSpeicher.DATEI + " geladen.");

        boolean läuft = true;
        while (läuft) {
            menueAnzeigen();

            String auswahl = scanner.nextLine().trim();

            switch (auswahl) {
                case "1":
                    monatAuswaehlen();
                    break;
                case "2":
                    wocheEintragen();
                    break;
                case "3":
                    wocheLoeschen();
                    break;
                case "4":
                    monatsuebersicht();
                    break;
                case "5":
                    gesamtuebersicht();
                    break;
                case "0":
                    läuft = false;
                    break;
                default:
                    System.out.println("Ungültige Auswahl.");
            }
        }
    }

    private void menueAnzeigen() {
        System.out.println();
        System.out.println("=== Stromkosten ===");
        System.out.printf("Laptop/PC: %.0f W | Monitor: %.0f W | Preis: %.2f €/kWh%n",
                Laptop.STANDARD_WATT, Monitor.STANDARD_WATT, Strompreis.getInstance().getPreis());
        if (aktuellerMonat != null) {
            System.out.printf("Aktueller Monat: %s (%.2f €)%n",
                    aktuellerMonat.getBezeichnung(), aktuellerMonat.getGeld());
        }
        System.out.println();
        System.out.println("1 - Monat anlegen / auswählen");
        System.out.println("2 - Woche eintragen");
        System.out.println("3 - Woche löschen");
        System.out.println("4 - Übersicht aktueller Monat");
        System.out.println("5 - Übersicht alle Monate");
        System.out.println("0 - Beenden");
        System.out.print("Auswahl: ");
    }

    private void monatAuswaehlen() {
        String name = null;
        while (name == null) {
            System.out.print("Monat (Name oder Zahl 1-12): ");
            name = Monat.monatsnameFinden(scanner.nextLine());
            if (name == null) {
                System.out.println("Unbekannter Monat.");
            }
        }
        int jahr = (int) zahlEinlesen("Jahr [" + LocalDate.now().getYear() + "]: ",
                LocalDate.now().getYear(), 2000, 2100);

        Monat monat = MonatSpeicher.finden(monate, name, jahr);
        if (monat == null) {
            monat = new Monat(name, jahr);
            monate.add(monat);
            System.out.println(monat.getBezeichnung() + " wurde angelegt.");
        } else {
            System.out.println(monat.getBezeichnung() + " wurde ausgewählt.");
        }
        aktuellerMonat = monat;
    }

    private void wocheEintragen() {
        if (!monatVorhanden()) {
            return;
        }
        int nummer = (int) zahlEinlesen("Woche (1-5): ", -1, 1, 5);
        double pcStunden = zahlEinlesen("Stunden am PC in Woche " + nummer + ": ", -1, 0, 168);

        double monitorStunden = 0;
        if (pcStunden > 0 && jaNein("Monitor benutzt? (j/n): ")) {
            monitorStunden = zahlEinlesen("Stunden mit Monitor [" + zahlText(pcStunden) + "]: ",
                    pcStunden, 0, 168);
        }

        Woche woche = new Woche(nummer, pcStunden, monitorStunden);
        aktuellerMonat.wocheEintragen(woche);
        MonatSpeicher.speichern(monate);

        System.out.printf("Woche %d gespeichert: %.2f €%n", nummer, woche.getKosten());
    }

    private void wocheLoeschen() {
        if (!monatVorhanden()) {
            return;
        }
        int nummer = (int) zahlEinlesen("Welche Woche löschen? (1-5): ", -1, 1, 5);
        if (aktuellerMonat.wocheLoeschen(nummer)) {
            MonatSpeicher.speichern(monate);
            System.out.println("Woche " + nummer + " wurde gelöscht.");
        } else {
            System.out.println("Woche " + nummer + " ist nicht eingetragen.");
        }
    }

    private void monatsuebersicht() {
        if (!monatVorhanden()) {
            return;
        }
        System.out.println();
        System.out.println("--- " + aktuellerMonat.getBezeichnung() + " ---");
        if (aktuellerMonat.getWochen().isEmpty()) {
            System.out.println("Noch keine Wochen eingetragen.");
            return;
        }
        System.out.println("Woche | PC-Std. | Monitor-Std. |  Kosten");
        for (Woche woche : aktuellerMonat.getWochen()) {
            System.out.printf("  %d   | %7.1f | %12.1f | %6.2f €%n",
                    woche.getNummer(), woche.getPcStunden(), woche.getMonitorStunden(), woche.getKosten());
        }
        System.out.printf("Summe | %7.1f | %12.1f | %6.2f €  (%.2f kWh)%n",
                aktuellerMonat.getPcStunden(), aktuellerMonat.getMonitorStunden(),
                aktuellerMonat.getGeld(), aktuellerMonat.getKwh());
    }

    private void gesamtuebersicht() {
        System.out.println();
        System.out.println("--- Alle Monate ---");
        double gesamt = 0;
        for (Monat monat : MonatSpeicher.sortiert(monate)) {
            System.out.printf("%-15s %3d Woche(n) %7.1f h %8.2f €%n",
                    monat.getBezeichnung(), monat.getWochen().size(), monat.getPcStunden(), monat.getGeld());
            gesamt += monat.getGeld();
        }
        System.out.printf("Gesamt: %.2f €%n", gesamt);
    }

    private boolean monatVorhanden() {
        if (aktuellerMonat == null) {
            System.out.println("Bitte zuerst einen Monat anlegen oder auswählen (1).");
            return false;
        }
        return true;
    }

    // Liest eine Zahl ein (Komma oder Punkt). standard < 0 bedeutet: Eingabe ist Pflicht.
    private double zahlEinlesen(String frage, double standard, double min, double max) {
        while (true) {
            System.out.print(frage);
            String eingabe = scanner.nextLine().trim().replace(',', '.');
            if (eingabe.isEmpty() && standard >= 0) {
                return standard;
            }
            try {
                double zahl = Double.parseDouble(eingabe);
                if (zahl >= min && zahl <= max) {
                    return zahl;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.println("Bitte eine Zahl zwischen " + zahlText(min) + " und " + zahlText(max) + " eingeben.");
        }
    }

    private boolean jaNein(String frage) {
        while (true) {
            System.out.print(frage);
            String eingabe = scanner.nextLine().trim().toLowerCase();
            if (eingabe.startsWith("j") || eingabe.startsWith("y")) {
                return true;
            }
            if (eingabe.startsWith("n")) {
                return false;
            }
        }
    }

    private String zahlText(double zahl) {
        return zahl == Math.floor(zahl) ? String.valueOf((long) zahl) : String.valueOf(zahl);
    }
}
