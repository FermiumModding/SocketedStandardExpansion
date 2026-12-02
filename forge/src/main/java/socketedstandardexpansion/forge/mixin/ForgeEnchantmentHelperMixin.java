package socketedstandardexpansion.forge.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import socketedstandardexpansion.common.socket.gem.effect.PlusEnchantmentGemEffect;

/**
 * Forge redirects getItemEnchantmentLevel and most vanilla lookups through ItemStack::getEnchantmentLevel, which defaults to getTagEnchantmentLevel
 */
@Mixin(EnchantmentHelper.class)
public abstract class ForgeEnchantmentHelperMixin {

	@ModifyReturnValue(
			method = "getTagEnchantmentLevel",
			remap = false,
			at = @At("RETURN")
	)
	private static int socketedstandardexpansion_forgeEnchantmentHelper_getTagEnchantmentLevel(int original, Enchantment enchantment, ItemStack stack) {
		return PlusEnchantmentGemEffect.getModifiedLevel(enchantment, original, stack);
	}
}
