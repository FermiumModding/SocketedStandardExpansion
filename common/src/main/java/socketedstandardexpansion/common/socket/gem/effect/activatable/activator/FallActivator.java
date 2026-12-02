package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class FallActivator extends GenericActivator {

	public static final String TYPE_NAME = "Fall";

	@SerializedName("Minimum Distance")
	protected Float minimumDistance;

	public FallActivator(@Nullable GenericCondition condition, float minimumDistance) {
		super(condition);
		this.minimumDistance = minimumDistance;
	}

	protected void attemptFallActivation(ActivatableGemEffect effect, CancelEventCallback callback, Player player, float distance) {
		if(distance < this.minimumDistance) return;
		if(this.testCondition(callback, player, player)) {
			effect.affectTargets(callback, player, player);
		}
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.fall", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.minimumDistance));
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Minimum Distance: Optional, default 3.0 (vanilla fall damage starts above 3 blocks)
	 */
	@Override
	public boolean validate() {
		if(this.minimumDistance == null) this.minimumDistance = 3.0F;
		if(this.minimumDistance < 0) {
			SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Activator, minimum distance can not be negative");
			return false;
		}
		return super.validate();
	}

	/**
	 * Handling for FallActivators, called when a player lands from a fall
	 */
	public static void handleFall(Player player, float distance, CancelEventCallback callback) {
		if(player.level().isClientSide()) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(FallActivator.class)) {
			((FallActivator)effect.getActivator()).attemptFallActivation(effect, callback, player, distance);
		}
	}
}
