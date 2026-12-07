package spidermod.common;

import java.util.Random;

/** Decides when/where to spawn heart particles. Identical on every platform. */
public final class HeartParticles {
    private HeartParticles() {}

    public static boolean shouldSpawn(SpiderSlimeConfig cfg, int entityTickCount, int entityId) {
        if (!cfg.showHeartParticles) return false;
        int interval = Math.max(1, cfg.heartIntervalTicks);
        // Offset by entity id so a group of spiders does not pulse in unison.
        return (entityTickCount + entityId) % interval == 0;
    }

    /** One offset {dx, dy, dz} from the entity's feet position. */
    public static double[] offset(float size, Random rng) {
        double radius = size * 0.4;
        return new double[] {
            (rng.nextDouble() - 0.5) * 2.0 * radius,
            rng.nextDouble() * size * 0.6,
            (rng.nextDouble() - 0.5) * 2.0 * radius
        };
    }
}
