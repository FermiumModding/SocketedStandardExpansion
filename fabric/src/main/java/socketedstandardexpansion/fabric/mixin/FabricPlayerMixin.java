package socketedstandardexpansion.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
import socketedstandardexpansion.fabric.event.FabricHooks;

/**
 * Player overrides actuallyHurt without calling the LivingEntity implementation, and handles critical hits in attack
 */
@Mixin(Player.class)
public abstract class FabricPlayerMixin {

    @Unique
    private float socketedstandardexpansion$criticalModifier = 1.5F;

    @WrapMethod(method = "actuallyHurt")
    private void socketedstandardexpansion_fabricPlayer_actuallyHurt(DamageSource source, float amount, Operation<Void> original) {
        float modified = FabricHooks.onHurt((LivingEntity)(Object)this, source, amount);
        if(modified <= 0.0F) return;
        original.call(source, modified);
    }

    @ModifyVariable(
            method = "actuallyHurt",
            at = @At(value = "LOAD", ordinal = 6),
            argsOnly = true
    )
    private float socketedstandardexpansion_fabricPlayer_actuallyHurtDamage(float damage, DamageSource source, float amount) {
        return FabricHooks.onDamaged((LivingEntity)(Object)this, source, damage);
    }

    /**
     * Modifies the final critical hit check, flag2 = flag2 && !this.isSprinting()
     */
    @ModifyVariable(
            method = "attack",
            at = @At(value = "STORE", ordinal = 1),
            ordinal = 2
    )
    private boolean socketedstandardexpansion_fabricPlayer_attackCritical(boolean vanillaCritical, @Local(argsOnly = true) Entity target) {
        this.socketedstandardexpansion$criticalModifier = 1.5F;
        if(!(target instanceof LivingEntity) || ((Player)(Object)this).level().isClientSide()) return vanillaCritical;
        CriticalHitCallback callback = FabricHooks.onCriticalHit((Player)(Object)this, (LivingEntity)target, vanillaCritical);
        this.socketedstandardexpansion$criticalModifier = callback.getDamageModifier();
        return callback.isCritical();
    }

    @ModifyConstant(
            method = "attack",
            constant = @Constant(floatValue = 1.5F)
    )
    private float socketedstandardexpansion_fabricPlayer_attackCriticalModifier(float original) {
        return this.socketedstandardexpansion$criticalModifier;
    }
}
