
package net.v972.dinnerware.block.entity.renderer;

/**
 * Limits recursive preparation of Dinnerware special item models.
 * <p>
 * Each nested plate or tray renderer occupies one depth level. </br>
 * Independent items do not accumulate depth.
 */
public final class DinnerwareRenderDepthGuard {
    private static final int MAX_DEPTH = 16;

    private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

    private DinnerwareRenderDepthGuard() {
    }

    public static boolean tryEnter() {
        int depth = DEPTH.get();

        if (depth >= MAX_DEPTH) {
            return false;
        }

        DEPTH.set(depth + 1);
        return true;
    }

    public static void exit() {
        int depth = DEPTH.get();

        if (depth <= 1) {
            DEPTH.remove();
        } else {
            DEPTH.set(depth - 1);
        }
    }
}
