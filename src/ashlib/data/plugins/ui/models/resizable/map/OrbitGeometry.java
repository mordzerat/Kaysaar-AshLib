package ashlib.data.plugins.ui.models.resizable.map;

import java.util.function.BooleanSupplier;

/** Shared by every system map. Only the game thread reads or fills the cache. */
final class OrbitGeometry {
    private static final int MIN_SEGMENTS = 32;
    private static final int MAX_SEGMENTS = 512;
    private static final float[][] circles = new float[MAX_SEGMENTS + 1][];
    private static BooleanSupplier pendingDone;
    private static boolean complete;

    private OrbitGeometry() {}

    /** The renderer treats the interleaved x/y pairs as read-only. */
    static float[] vertices(float radius) {
        float circumference = (float) (2f * Math.PI * radius);
        int segments = Math.max(MIN_SEGMENTS, Math.min(MAX_SEGMENTS, (int) (circumference / 4f)));
        // Never wait for the worker, even on the first frame or after a cancelled job.
        if (circles[segments] == null) circles[segments] = circle(segments);
        return circles[segments];
    }

    private static float[] circle(int segments) {
        float[] vertices = new float[2 * segments];
        for (int i = 0; i < segments; i++) {
            float angle = (float) (i * (2 * Math.PI / segments));
            vertices[2 * i] = (float) Math.cos(angle);
            vertices[2 * i + 1] = (float) Math.sin(angle);
        }
        return vertices;
    }

    static void precompute(boolean enabled) {
        if (!enabled || complete || (pendingDone != null && !pendingDone.getAsBoolean())) return;
        try {
            pendingDone = Jobs.submit();
        } catch (NoClassDefFoundError unavailable) {
            // xCORE releases before Jobs API 1 only support combat AI.
        }
    }

    // A unit circle depends solely on its segment count. No view, zoom or save can
    // invalidate the result, and the job never retains a panel or campaign object.
    static float[][] buildTable() {
        float[][] table = new float[MAX_SEGMENTS + 1][];
        for (int n = MIN_SEGMENTS; n <= MAX_SEGMENTS; n++) table[n] = circle(n);
        return table;
    }

    static void install(float[][] table) {
        for (int n = MIN_SEGMENTS; n <= MAX_SEGMENTS; n++) {
            if (circles[n] == null) circles[n] = table[n];
        }
        complete = true;
        pendingDone = null;
    }

    /** Isolate the optional dependency from the renderer. */
    private static final class Jobs {
        static BooleanSupplier submit() {
            if (xcore.XCoreJobs.apiVersion() != 1) return null;
            return xcore.XCoreJobs.trySubmit("ashlib", OrbitGeometry::buildTable,
                    OrbitGeometry::install, error -> pendingDone = null)
                    .<BooleanSupplier>map(job -> job::isDone).orElse(null);
        }
    }
}
