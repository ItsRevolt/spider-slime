package lol.revolt.petpassiveregen.mixin;

import java.util.stream.Stream;
import net.minecraft.entity.LazyEntityReference;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.entity.passive.FoxEntity;

@Mixin(FoxEntity.class)
public interface FoxEntityInvoker {
	@Invoker("getTrustedEntities")
    Stream<LazyEntityReference<LivingEntity>> invokeGetTrustedEntities();
}