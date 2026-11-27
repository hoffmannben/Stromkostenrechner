public class Woche {
    private int nummer;
    private double pcStunden;
    private double monitorStunden;

    public Woche(int nummer, double pcStunden, double monitorStunden) {
        this.nummer = nummer;
        this.pcStunden = pcStunden;
        this.monitorStunden = monitorStunden;
    }

    public int getNummer() {
        return nummer;
    }
    public double getPcStunden() {
        return pcStunden;
    }
    public double getMonitorStunden() {
        return monitorStunden;
    }
    public boolean isMonitorBenutzt() {
        return monitorStunden > 0;
    }

    public double getKosten() {
        return Calculator.wochenKosten(this, Strompreis.getInstance());
    }
}
