package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class DeathTotemCheckActivator extends GenericActivator {
	
	public static final String TYPE_NAME = "Death Totem Check";
	
	public DeathTotemCheckActivator(@Nullable GenericCondition condition) {
		super(condition);
	}
	
	/**
	 * Called from LivingEntity::checkTotemDeathProtection for players if the player is not already saved by a totem
	 * If the death is prevented from callback, only sets the player health to 1.0, see UndyingTotemGemEffect for performing the rest of the normal totem effects
	 * @param effect the effect parent of this activator
	 * @param callback the Cancellable callback to allow for the effect cancelling the death
	 * @param player the player that is the source of the effect
	 */
	public void attemptDeathTotemCheckActivation(ActivatableGemEffect effect, CancelEventCallback callback, Player player) {
		if(this.testCondition(callback, player, player)) {
			effect.affectTargets(callback, player, player);
		}
	}
	
	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.deathtotemcheck");
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}