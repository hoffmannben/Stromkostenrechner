public class Calculator {

    // Kosten in Euro = Watt * Stunden / 1000 * Preis pro kWh
    public static double kosten(double watt, double stunden, Strompreis strompreis) {
        return watt * stunden / 1000 * strompreis.getPreis();
    }

    public static double stromkostenRechner(Laptop laptop, Strompreis strompreis) {
        return kosten(laptop.getWatt(), laptop.getLaufzeit(), strompreis);
    }

    public static double stromkostenRechner(Laptop laptop, Monitor monitor, Strompreis strompreis) {
        // Jedes Gerät wird mit seiner eigenen Laufzeit gerechnet
        return stromkostenRechner(laptop, strompreis)
                + kosten(monitor.getWatt(), monitor.getLaufzeit(), strompreis);
    }

    public static double wochenKosten(Woche woche, Strompreis strompreis) {
        Laptop laptop = new Laptop(woche.getPcStunden());
        Monitor monitor = new Monitor(woche.getMonitorStunden());
        return stromkostenRechner(laptop, monitor, strompreis);
    }

    public static double kwh(Woche woche) {
        return (Laptop.STANDARD_WATT * woche.getPcStunden()
                + Monitor.STANDARD_WATT * woche.getMonitorStunden()) / 1000;
    }
}
