package socketedstandardexpansion.mixin.vanilla;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface ILivingEntityMixin {
	@Invoker("shouldDropLoot")
	boolean socketedstandardexpansion$invokeShouldDropLoot();
	@Accessor("lastHurt")
	float socketedstandardexpansion$getLastHurt();
	@Accessor("lastHurt")
	void socketedstandardexpansion$setLastHurt(float lastHurt);
}
