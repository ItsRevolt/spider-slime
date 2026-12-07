package spidermod.common;

/**
 * Size and shape maths shared by every platform so the rendered slime is
 * identical everywhere. Mirrors vanilla {@code SlimeRenderer.scale}.
 */
public final class SlimeScale {
    /** Width of the vanilla spider's hitbox that maps to a size-1 slime. */
    public static final float BASE_WIDTH = 0.6F;
    public static final float MIN_SCALE = 1.2F;
    public static final float MAX_SCALE = 2.5F;
    /** Vanilla slime shadow radius per unit of size. */
    public static final float SHADOW_PER_SIZE = 0.25F;

    private SlimeScale() {}

    /** Slime "size" for an entity with the given hitbox width. */
    public static float sizeFor(float entityWidth) {
        float s = entityWidth / BASE_WIDTH;
        return s < MIN_SCALE ? MIN_SCALE : (s > MAX_SCALE ? MAX_SCALE : s);
    }

    public static float shadowRadius(float size) {
        return SHADOW_PER_SIZE * size;
    }

    /**
     * Vanilla slime squish: returns {x/z, y} scale factors (already multiplied by size).
     *
     * @param squish interpolated squish factor (see {@link SquishState#interpolated})
     */
    public static float[] squishScale(float squish, float size) {
        float f1 = squish / (size * 0.5F + 1.0F);
        float f2 = 1.0F / (f1 + 1.0F);
        return new float[] {f2 * size, size / f2};
    }
}
