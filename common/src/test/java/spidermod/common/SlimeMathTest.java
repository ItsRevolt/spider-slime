package spidermod.common;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class SlimeMathTest {
    @Test
    void sizeIsClamped() {
        assertEquals(1.2F, SlimeScale.sizeFor(0.1F));
        assertEquals(2.5F, SlimeScale.sizeFor(9F));
        assertEquals(1.4F / 0.6F, SlimeScale.sizeFor(1.4F), 1e-6);
    }

    @Test
    void restingSlimeIsUnsquished() {
        float[] s = SlimeScale.squishScale(0F, 1.5F);
        assertEquals(1.5F, s[0], 1e-6);
        assertEquals(1.5F, s[1], 1e-6);
    }

    @Test
    void landingSquashesThenRecovers() {
        SquishState st = new SquishState();
        assertEquals(SquishState.NONE, st.tick(true)); // spawn: no landing
        assertEquals(SquishState.JUMPED, st.tick(false));
        assertEquals(SquishState.LANDED, st.tick(true));
        assertEquals(-0.5F * 0.6F, st.targetSquish, 1e-6); // decayed once after being set
        for (int i = 0; i < 40; i++) st.tick(true);
        assertEquals(0F, st.squish, 1e-3);
    }

    @Test
    void jumpStretches() {
        SquishState st = new SquishState();
        st.tick(true);
        st.tick(false);
        st.tick(false);
        assertTrue(st.squish > 0F);
    }
}
