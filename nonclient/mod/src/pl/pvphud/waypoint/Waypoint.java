package pl.pvphud.waypoint;

public class Waypoint {
   public String name;
   public int x;
   public int y;
   public int z;
   public int color;
   public String dimension;
   public boolean visible = true;
   public boolean death;

   public double distanceTo(double px, double py, double pz) {
      double dx = this.x + 0.5 - px;
      double dy = this.y + 0.5 - py;
      double dz = this.z + 0.5 - pz;
      return Math.sqrt(dx * dx + dy * dy + dz * dz);
   }
}
