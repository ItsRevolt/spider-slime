package spidermod.common;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.HashMap;
import java.util.Map;

/**
 * Late renderer swap for modern Minecraft (1.20+), where renderers are keyed by entity TYPE and
 * registered once at startup. The game's dispatcher keeps them in a private
 * {@code Map<EntityType, EntityRenderer>}; this finds that map by its generic signature
 * (so it works with any mapping: Mojang, Yarn, Intermediary, SRG) and replaces entries.
 * No Minecraft imports: the caller passes the dispatcher object and the entity-type class.
 */
public final class RendererMap {
    private final Object dispatcher;
    private final Field field;

    private RendererMap(Object dispatcher, Field field) {
        this.dispatcher = dispatcher;
        this.field = field;
    }

    /**
     * Finds the Map<keyType, ?> field with the most entries (the renderer map is by far the largest).
     * @return null if no matching field exists (callers should then just skip auto-detection).
     */
    public static RendererMap find(Object dispatcher, Class<?> keyType) {
        Field best = null;
        int bestSize = -1;
        for (Class<?> c = dispatcher.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!Map.class.isAssignableFrom(f.getType())) continue;
                Type g = f.getGenericType();
                if (!(g instanceof ParameterizedType)) continue;
                Type[] args = ((ParameterizedType) g).getActualTypeArguments();
                if (args.length != 2 || rawClass(args[0]) != keyType) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(dispatcher);
                    int size = v instanceof Map ? ((Map<?, ?>) v).size() : 0;
                    if (size > bestSize) {
                        best = f;
                        bestSize = size;
                    }
                } catch (RuntimeException | IllegalAccessException e) {
                    // skip unreadable field
                }
            }
        }
        return best == null ? null : new RendererMap(dispatcher, best);
    }

    private static Class<?> rawClass(Type t) {
        if (t instanceof Class) return (Class<?>) t;
        if (t instanceof ParameterizedType) return rawClass(((ParameterizedType) t).getRawType());
        return null;
    }

    @SuppressWarnings("unchecked")
    private Map<Object, Object> current() throws IllegalAccessException {
        return (Map<Object, Object>) field.get(dispatcher);
    }

    /** True if the renderer currently registered for this type satisfies the predicate-class. */
    public boolean isRenderedBy(Object type, Class<?> rendererClass) {
        try {
            Object r = current().get(type);
            return r != null && rendererClass.isInstance(r);
        } catch (IllegalAccessException e) {
            return true; // can't tell: don't retry forever
        }
    }

    /** Replaces the renderer for {@code type}. The game's map may be immutable, so copy if needed. */
    public boolean put(Object type, Object renderer) {
        try {
            Map<Object, Object> m = current();
            try {
                m.put(type, renderer);
            } catch (UnsupportedOperationException immutable) {
                m = new HashMap<Object, Object>(m);
                m.put(type, renderer);
                field.set(dispatcher, m);
            }
            return true;
        } catch (IllegalAccessException | RuntimeException e) {
            return false;
        }
    }
}
