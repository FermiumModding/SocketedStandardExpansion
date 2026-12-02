package socketedstandardexpansion.mixin.vanilla;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import socketedstandardexpansion.common.socket.gem.effect.PlusEnchantmentGemEffect;

/**
 * Single enchantment level lookups are modified per loader, as Forge routes them through getTagEnchantmentLevel
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

	/**
	 * The visitor is called from a lambda in vanilla, so the visitor itself is wrapped to modify the level
	 */
	@ModifyVariable(
			method = "runIterationOnItem",
			at = @At("HEAD"),
			argsOnly = true
	)
	private static EnchantmentHelper.EnchantmentVisitor socketedstandardexpansion_vanillaEnchantmentHelper_runIterationOnItem(EnchantmentHelper.EnchantmentVisitor visitor, @Local(argsOnly = true) ItemStack stack) {
		return (enchantment, level) -> visitor.accept(enchantment, PlusEnchantmentGemEffect.getModifiedLevel(enchantment, level, stack));
	}
}
