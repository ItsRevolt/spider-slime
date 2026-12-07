package spidermod.common;

import java.util.Random;

/** Landing particles / sound parameters, ported from vanilla {@code Slime.tick}. */
public final class SlimeEffects {
    private SlimeEffects() {}

    /** Number of slime particles on landing (vanilla: size * 8). */
    public static int landingParticleCount(float size) {
        return Math.max(1, Math.round(size * 8));
    }

    /** Horizontal offset {dx, dz} of one landing particle from the entity's centre. */
    public static double[] landingParticleOffset(float size, Random rng) {
        float angle = rng.nextFloat() * (float) (Math.PI * 2);
        float f1 = rng.nextFloat() * 0.5F + 0.5F;
        return new double[] {Math.sin(angle) * size * 0.5F * f1, Math.cos(angle) * size * 0.5F * f1};
    }

    /** Vanilla squish sound volume (getSoundVolume: 0.4 * size). */
    public static float squishVolume(float size) {
        return 0.4F * size;
    }

    /** Vanilla squish sound pitch. */
    public static float squishPitch(Random rng) {
        return ((rng.nextFloat() - rng.nextFloat()) * 0.2F + 1.0F) / 0.8F;
    }
}
