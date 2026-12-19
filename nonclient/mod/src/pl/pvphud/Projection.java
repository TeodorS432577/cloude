package pl.pvphud;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;

public final class Projection {
   private static final Matrix4f MATRIX = new Matrix4f();
   private static double camX;
   private static double camY;
   private static double camZ;
   private static boolean valid;
   public static boolean useCamera;

   private Projection() {
   }

   public static void fromCamera(double x, double y, double z, Quaternionf rotation, float fovDegrees, float aspect) {
      Matrix4f proj = new Matrix4f().perspective((float)Math.toRadians(fovDegrees), aspect, 0.05F, 4096.0F);
      Matrix4f view = new Matrix4f().rotation(new Quaternionf(rotation).conjugate());
      update(proj, view, x, y, z);
   }

   public static void update(Matrix4f projection, Matrix4f view, double x, double y, double z) {
      MATRIX.set(projection).mul(view);
      camX = x;
      camY = y;
      camZ = z;
      valid = true;
   }

   public static float[] toScreen(double x, double y, double z, int screenW, int screenH) {
      if (!valid) {
         return null;
      } else {
         Vector4f v = new Vector4f((float)(x - camX), (float)(y - camY), (float)(z - camZ), 1.0F);
         MATRIX.transform(v);
         if (v.w <= 0.05F) {
            return null;
         } else {
            float nx = v.x / v.w;
            float ny = v.y / v.w;
            return new float[]{(nx * 0.5F + 0.5F) * screenW, (1.0F - (ny * 0.5F + 0.5F)) * screenH};
         }
      }
   }
}
