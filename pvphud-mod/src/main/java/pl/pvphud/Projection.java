package pl.pvphud;

import org.joml.Matrix4f;
import org.joml.Vector4f;

/** Rzutowanie punktów świata na ekran (macierze zapisywane w każdej klatce renderowania świata). */
public final class Projection {
    private static final Matrix4f MATRIX = new Matrix4f();
    private static double camX, camY, camZ;
    private static boolean valid;

    private Projection() {
    }

    /** Od 1.21.9 Fabric nie daje macierzy świata: wtedy liczymy je z kamery (fromCamera). */
    public static boolean useCamera;

    /** Macierze z pozycji i obrotu kamery oraz ostatniego FOV (z zoomem). */
    public static void fromCamera(double x, double y, double z, org.joml.Quaternionf rotation, float fovDegrees, float aspect) {
        Matrix4f proj = new Matrix4f().perspective((float) Math.toRadians(fovDegrees), aspect, 0.05f, 4096f);
        Matrix4f view = new Matrix4f().rotation(new org.joml.Quaternionf(rotation).conjugate());
        update(proj, view, x, y, z);
    }

    public static void update(Matrix4f projection, Matrix4f view, double x, double y, double z) {
        MATRIX.set(projection).mul(view);
        camX = x;
        camY = y;
        camZ = z;
        valid = true;
    }

    /** Zwraca {x, y} w pikselach GUI albo null, gdy punkt jest za kamerą. */
    public static float[] toScreen(double x, double y, double z, int screenW, int screenH) {
        if (!valid) return null;
        Vector4f v = new Vector4f((float) (x - camX), (float) (y - camY), (float) (z - camZ), 1f);
        MATRIX.transform(v);
        if (v.w <= 0.05f) return null;
        float nx = v.x / v.w, ny = v.y / v.w;
        return new float[]{(nx * 0.5f + 0.5f) * screenW, (1f - (ny * 0.5f + 0.5f)) * screenH};
    }
}
