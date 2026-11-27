public class Laptop {
    public static final double STANDARD_WATT = 170;

    private double laufzeit;
    private double watt;

    public Laptop(double laufzeit, double watt) {
        this.laufzeit = laufzeit;
        this.watt = watt;
    }

    public Laptop(double laufzeit) {
        this(laufzeit, STANDARD_WATT);
    }

    public double getLaufzeit() {
        return laufzeit;
    }
    public void setLaufzeit(double laufzeit) {
        this.laufzeit = laufzeit;
    }
    public double getWatt() {
        return watt;
    }
    public void setWatt(double watt) {
        this.watt = watt;
    }
}
