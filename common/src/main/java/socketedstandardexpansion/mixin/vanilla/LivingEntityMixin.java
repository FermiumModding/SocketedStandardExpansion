package socketedstandardexpansion.mixin.vanilla;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.BlockingActivator;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.DeathTotemCheckActivator;
import socketedstandardexpansion.common.util.SocketedDamageSource;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {
	
	@Shadow public abstract void setHealth(float health);
	
	@Shadow public abstract float getHealth();
	
	public LivingEntityMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}
	
	@ModifyExpressionValue(
			method = "hurt",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isDamageSourceBlocked(Lnet/minecraft/world/damagesource/DamageSource;)Z")
	)
	private boolean socketedstandardexpansion_vanillaLivingEntity_hurt_isDamageSourceBlocked(boolean original, @Local(argsOnly = true) DamageSource source) {
		if(original && ((LivingEntity)(Object)this) instanceof Player) {
			return BlockingActivator.onShieldBlock((Player)(Object)this, source);
		}
		return original;
	}

	@ModifyExpressionValue(
			method = "getDamageAfterArmorAbsorb",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/damagesource/DamageSource;is(Lnet/minecraft/tags/TagKey;)Z")
	)
	private boolean socketedstandardexpansion_vanillaLivingEntity_getDamageAfterArmorAbsorb_bypassesArmor(boolean original, @Local(argsOnly = true) DamageSource source) {
		return original || (source instanceof SocketedDamageSource && ((SocketedDamageSource)source).bypassesArmor());
	}

	@ModifyReturnValue(
			method = "checkTotemDeathProtection",
			at = @At("RETURN")
	)
	private boolean socketedstandardexpansion_vanillaLivingEntity_checkTotemDeathProtection(boolean original, DamageSource source) {
		if(!original && !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && ((LivingEntity)(Object)this) instanceof Player && this.getHealth() <= 0.0F) {
			IEffectsCache cachedEffects = EffectsCacheHandler.get((Player)(Object)this);
			if(cachedEffects == null) return original;
			
			for(GenericGemEffect effect : cachedEffects.getActiveEffects()) {
				if(effect instanceof ActivatableGemEffect) {
					ActivatableGemEffect activatableGemEffect = (ActivatableGemEffect)effect;
					if(activatableGemEffect.getActivator() instanceof DeathTotemCheckActivator) {
						DeathTotemCheckActivator activator = (DeathTotemCheckActivator)activatableGemEffect.getActivator();
						CancelEventCallback callable = new CancelEventCallback(false, source);
						activator.attemptDeathTotemCheckActivation(activatableGemEffect, callable, ((Player)(Object)this));
						
						if(callable.isCancelled()) {
							//If cancelled from an effect other than UndyingTotem, atleast set health to minimum 1.0
							if(this.getHealth() <= 0.0F) this.setHealth(1.0F);
							return true;
						}
					}
				}
			}
		}
		return original;
	}
}
