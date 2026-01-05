package lol.revolt.spidermod.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.entity.state.SlimeEntityRenderState;

@Environment(EnvType.CLIENT)
public class SpiderSlimeRenderState extends SlimeEntityRenderState {
	public float scale = 1.0F;
	public boolean hasOutline;
	public int outlineColor = -1; // Default white/unset
}
