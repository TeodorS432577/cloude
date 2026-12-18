package pl.pvphud.waypoint;

public class Waypoint {
    public String name;
    public int x, y, z;
    public int color;
    public String dimension;
    public boolean visible = true;
    public boolean death;

    public double distanceTo(double px, double py, double pz) {
        double dx = x + 0.5 - px, dy = y + 0.5 - py, dz = z + 0.5 - pz;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
