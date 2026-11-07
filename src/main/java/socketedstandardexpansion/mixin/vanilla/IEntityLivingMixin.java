package socketedstandardexpansion.mixin.vanilla;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(EntityLiving.class)
public interface IEntityLivingMixin {
	@Invoker("getLootTable")
	ResourceLocation socketedstandardexpansion$invokeGetLootTable();
	@Accessor("deathLootTable")
	ResourceLocation socketedstandardexpansion$getDeathLootTable();
}