package spidermod.client;

import net.minecraft.client.render.entity.state.SlimeEntityRenderState;

public class SpiderSlimeRenderState extends SlimeEntityRenderState {
	/** Slime "size" (see SlimeScale.sizeFor). */
	public float slimeSize = 1.0F;
	/** Interpolated squish factor. */
	public float squishFactor;
}
