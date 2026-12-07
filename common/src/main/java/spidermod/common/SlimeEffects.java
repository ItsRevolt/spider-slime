package spidermod.common;

import java.util.Random;

/** Landing particles / sound parameters, ported from vanilla {@code Slime.tick}. */
public final class SlimeEffects {
    private SlimeEffects() {}

    /** Number of particles on landing (size * 8, one shared value on every target). */
    public static int landingParticleCount(float size) {
        return Math.max(1, Math.round(size * 8));
    }

    /** Horizontal offset {dx, dz} of one landing particle from the entity's centre. */
    public static double[] landingParticleOffset(float size, Random rng) {
        float angle = rng.nextFloat() * (float) (Math.PI * 2);
        float f1 = rng.nextFloat() * 0.5F + 0.5F;
        return new double[] {Math.sin(angle) * size * 0.5F * f1, Math.cos(angle) * size * 0.5F * f1};
    }

    /**
     * Velocity {vx, vy, vz} for one landing particle. Vanilla's slime particle picks a random velocity itself;
     * the generic item particle we use for a pink one damps its own to 10% and adds ours, so supply it here
     * to keep the same spread and hop.
     */
    public static double[] landingParticleVelocity(Random rng) {
        double x = (rng.nextDouble() * 2 - 1) * 0.4;
        double y = (rng.nextDouble() * 2 - 1) * 0.4;
        double z = (rng.nextDouble() * 2 - 1) * 0.4;
        double speed = (rng.nextDouble() + rng.nextDouble() + 1) * 0.15;
        double len = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        double k = speed / len * 0.4 * 0.9;
        return new double[] {x * k, y * k + 0.1 * 0.9, z * k};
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
