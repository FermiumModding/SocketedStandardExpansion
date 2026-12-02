package socketedstandardexpansion.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import socketedstandardexpansion.fabric.event.FabricHooks;

/**
 * Equivalents to the Forge living events used by the addon
 */
@Mixin(LivingEntity.class)
public abstract class FabricLivingEntityMixin {

    @Inject(
            method = "hurt",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketedstandardexpansion_fabricLivingEntity_hurt(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if(FabricHooks.onAttacked((LivingEntity)(Object)this, source, amount)) cir.setReturnValue(false);
    }

    @WrapMethod(method = "actuallyHurt")
    private void socketedstandardexpansion_fabricLivingEntity_actuallyHurt(DamageSource source, float amount, Operation<Void> original) {
        float modified = FabricHooks.onHurt((LivingEntity)(Object)this, source, amount);
        if(modified <= 0.0F) return;
        original.call(source, modified);
    }

    /**
     * Modifies the damage after armor, potion and absorption reductions, before it is applied
     */
    @ModifyVariable(
            method = "actuallyHurt",
            at = @At(value = "LOAD", ordinal = 6),
            argsOnly = true
    )
    private float socketedstandardexpansion_fabricLivingEntity_actuallyHurtDamage(float damage, DamageSource source, float amount) {
        return FabricHooks.onDamaged((LivingEntity)(Object)this, source, damage);
    }

    @Inject(
            method = "causeFallDamage",
            at = @At("HEAD"),
            cancellable = true
    )
    private void socketedstandardexpansion_fabricLivingEntity_causeFallDamage(float distance, float multiplier, DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if(FabricHooks.onFall((LivingEntity)(Object)this, distance)) cir.setReturnValue(false);
    }

    @Inject(
            method = "jumpFromGround",
            at = @At("TAIL")
    )
    private void socketedstandardexpansion_fabricLivingEntity_jumpFromGround(CallbackInfo ci) {
        FabricHooks.onJump((LivingEntity)(Object)this);
    }
}
