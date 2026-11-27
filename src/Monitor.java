public class Monitor {
    public static final double STANDARD_WATT = 25;

    private double watt;
    private double laufzeit;

    public Monitor(double watt, double laufzeit) {
        this.watt = watt;
        this.laufzeit = laufzeit;
    }

    public Monitor(double laufzeit) {
        this(STANDARD_WATT, laufzeit);
    }

    public double getWatt() {
        return watt;
    }
    public double getLaufzeit() {
        return laufzeit;
    }

    public void setWatt(double watt) {
        this.watt = watt;
    }
    public void setLaufzeit(double laufzeit) {
        this.laufzeit = laufzeit;
    }
}
