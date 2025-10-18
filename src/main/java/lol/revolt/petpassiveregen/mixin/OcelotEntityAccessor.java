package lol.revolt.petpassiveregen.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.entity.passive.OcelotEntity;

@Mixin(OcelotEntity.class)
public interface OcelotEntityAccessor {
	@Invoker("isTrusting")
	public boolean invokeIsTrusting();
}