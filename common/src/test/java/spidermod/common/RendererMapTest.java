package spidermod.common;

import static org.junit.jupiter.api.Assertions.*;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import org.junit.jupiter.api.Test;

class RendererMapTest {
    static class Type {}
    static class Old {}
    static class Ours extends Old {}

    static class Dispatcher {
        private Map<Type, Old> players = new java.util.HashMap<>();
        private Map<Type, Old> renderers = ImmutableMap.of();
    }

    @Test
    void swapsEvenWhenMapIsImmutable() {
        Dispatcher d = new Dispatcher();
        Type t = new Type();
        d.renderers = ImmutableMap.of(t, new Old());
        d.players = new java.util.HashMap<>();
        RendererMap m = RendererMap.find(d, Type.class);
        assertNotNull(m);
        assertFalse(m.isRenderedBy(t, Ours.class));
        assertTrue(m.put(t, new Ours()));
        assertTrue(m.isRenderedBy(t, Ours.class));
        assertTrue(d.renderers.get(t) instanceof Ours);
    }

    @Test
    void missingFieldReturnsNull() {
        assertNull(RendererMap.find(new Object(), Type.class));
    }
}
