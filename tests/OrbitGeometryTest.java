package ashlib.data.plugins.ui.models.resizable.map;

/** Compare every supported tessellation with the original render loop, without OpenGL. */
public final class OrbitGeometryTest {
    public static void main(String[] args) {
        OrbitGeometry.precompute(false);
        OrbitGeometry.precompute(true); // Missing xCORE or no active game.
        float[] firstFrame = OrbitGeometry.vertices(1);
        if (firstFrame.length != 2 * 32) throw new AssertionError("minimum");

        float[][] table = OrbitGeometry.buildTable();
        OrbitGeometry.install(table);
        if (firstFrame != OrbitGeometry.vertices(1)) throw new AssertionError("late delivery");
        if (table[512] != OrbitGeometry.vertices(26000)) throw new AssertionError("maximum");

        for (int n = 32; n <= 512; n++) {
            float radius = (float) ((n + 0.5) * 4 / (2 * Math.PI));
            float[] vertices = OrbitGeometry.vertices(radius);
            if (vertices.length != 2 * n || vertices != OrbitGeometry.vertices(radius)) {
                throw new AssertionError("geometry cache at " + n);
            }
            for (int i = 0; i < n; i++) {
                float t = (float) (i * (2 * Math.PI / n));
                if (vertices[2 * i] != (float) Math.cos(t) || vertices[2 * i + 1] != (float) Math.sin(t)) {
                    throw new AssertionError("vertex " + i + " of " + n);
                }
            }
        }
        System.out.println("OrbitGeometryTest passed");
    }
}
