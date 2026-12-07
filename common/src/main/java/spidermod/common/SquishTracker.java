package spidermod.common;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Holds a {@link SquishState} per entity id. Client thread only. */
public final class SquishTracker {
    private final Map<Integer, SquishState> states = new HashMap<Integer, SquishState>();
    private long tickCounter;

    /** Call once per client tick, before updating entities. */
    public void beginTick() {
        tickCounter++;
    }

    public SquishState get(int entityId) {
        SquishState s = states.get(entityId);
        if (s == null) {
            s = new SquishState();
            states.put(entityId, s);
        }
        s.lastSeenTick = tickCounter;
        return s;
    }

    /** Returns the existing state or null (render path: never allocate). */
    public SquishState peek(int entityId) {
        return states.get(entityId);
    }

    /** Drops state for entities not updated recently. Call after updating all entities. */
    public void endTick() {
        if ((tickCounter & 0xFF) != 0) return;
        for (Iterator<SquishState> it = states.values().iterator(); it.hasNext();) {
            if (tickCounter - it.next().lastSeenTick > 40) it.remove();
        }
    }

    public void clear() {
        states.clear();
    }
}
