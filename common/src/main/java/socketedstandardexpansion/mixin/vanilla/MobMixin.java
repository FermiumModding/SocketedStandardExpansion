package socketedstandardexpansion.mixin.vanilla;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import socketedstandardexpansion.common.SocketedStandardExpansionHooks;

/**
 * Forge's LivingChangeTargetEvent fires before the target is set, which would overwrite effects that change the target,
 * so the Targeted activator is handled after the target is set on both loaders, matching 1.12's LivingSetAttackTargetEvent
 */
@Mixin(Mob.class)
public abstract class MobMixin {

	@Inject(
			method = "setTarget",
			at = @At("TAIL")
	)
	private void socketedstandardexpansion_vanillaMob_setTarget(LivingEntity target, CallbackInfo ci) {
		if(target instanceof Player) SocketedStandardExpansionHooks.onPlayerTargeted((Player)target, (Mob)(Object)this);
	}
}
