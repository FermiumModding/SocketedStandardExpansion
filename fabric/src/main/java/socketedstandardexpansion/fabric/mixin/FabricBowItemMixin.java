package socketedstandardexpansion.fabric.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import socketedstandardexpansion.fabric.event.FabricHooks;

/**
 * Equivalent to Forge's ArrowLooseEvent, the power is only calculated once the player is known to have ammo
 */
@Mixin(BowItem.class)
public abstract class FabricBowItemMixin {

    @WrapOperation(
            method = "releaseUsing",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F")
    )
    private float socketedstandardexpansion_fabricBowItem_releaseUsing(int charge, Operation<Float> original, @Local(argsOnly = true) ItemStack bow, @Local(argsOnly = true) LivingEntity entity) {
        if(entity instanceof Player && FabricHooks.onArrowLoose((Player)entity, bow, charge)) return 0.0F;
        return original.call(charge);
    }
}
