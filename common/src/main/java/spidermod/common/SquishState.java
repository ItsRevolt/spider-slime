package spidermod.common;

/**
 * Per-entity squish state, a verbatim port of vanilla {@code Slime} fields
 * ({@code squish}, {@code oSquish}, {@code targetSquish}, {@code wasOnGround}).
 */
public final class SquishState {
    public float squish;
    public float oSquish;
    public float targetSquish;
    public boolean wasOnGround;
    /** True until the first tick, so a freshly spawned/loaded mob does not "land". */
    boolean initialised;
    /** Bookkeeping for {@link SquishTracker} pruning. */
    long lastSeenTick;

    /** Result of one tick. */
    public static final int NONE = 0, LANDED = 1, JUMPED = 2;

    /** Advances one game tick; same order as vanilla {@code Slime.tick}. */
    public int tick(boolean onGround) {
        squish += (targetSquish - squish) * 0.5F;
        oSquish = squish;
        int event = NONE;
        if (!initialised) {
            initialised = true;
        } else if (onGround && !wasOnGround) {
            targetSquish = -0.5F;
            event = LANDED;
        } else if (!onGround && wasOnGround) {
            targetSquish = 1.0F;
            event = JUMPED;
        }
        wasOnGround = onGround;
        targetSquish *= 0.6F; // Slime.decreaseSquish
        return event;
    }

    public float interpolated(float partialTick) {
        return oSquish + (squish - oSquish) * partialTick;
    }
}
