package socketedstandardexpansion.fabric.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import socketedstandardexpansion.fabric.event.FabricHooks;

/**
 * Equivalent to Forge's ItemFishedEvent, fired after the fishing loot is rolled
 */
@Mixin(FishingHook.class)
public abstract class FabricFishingHookMixin {

    @Inject(
            method = "retrieve",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/storage/loot/LootTable;getRandomItems(Lnet/minecraft/world/level/storage/loot/LootParams;)Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", shift = At.Shift.AFTER),
            cancellable = true
    )
    private void socketedstandardexpansion_fabricFishingHook_retrieve(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        FishingHook hook = (FishingHook)(Object)this;
        Player angler = hook.getPlayerOwner();
        if(angler == null) return;
        if(FabricHooks.onItemFished(angler, hook)) {
            hook.discard();
            cir.setReturnValue(hook.onGround() ? 2 : 1);
        }
    }
}
