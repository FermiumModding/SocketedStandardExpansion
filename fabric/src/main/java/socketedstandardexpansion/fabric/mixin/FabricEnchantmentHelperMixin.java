package socketedstandardexpansion.fabric.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import socketedstandardexpansion.common.socket.gem.effect.PlusEnchantmentGemEffect;

@Mixin(EnchantmentHelper.class)
public abstract class FabricEnchantmentHelperMixin {

	@ModifyReturnValue(
			method = "getItemEnchantmentLevel",
			at = @At("RETURN")
	)
	private static int socketedstandardexpansion_fabricEnchantmentHelper_getItemEnchantmentLevel(int original, Enchantment enchantment, ItemStack stack) {
		return PlusEnchantmentGemEffect.getModifiedLevel(enchantment, original, stack);
	}
}
