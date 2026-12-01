package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.FishingCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class FishingActivator extends GenericActivator {

	public static final String TYPE_NAME = "Fishing";

	public FishingActivator(@Nullable GenericCondition condition) {
		super(condition);
	}

	protected void attemptFishingActivation(ActivatableGemEffect effect, FishingCallback callback, EntityPlayer player) {
		if(this.testCondition(callback, player, player))
			effect.affectTargets(callback, player, player);
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.activator.fishing");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Handling for FishingActivators, called when fishing up loot, not when pulling in entities
	 */
	public static void handleItemFished(FishingCallback callback) {
		if(callback.isCancelled()) return;
		EntityPlayer player = callback.getAngler();
		if(player == null || player.world.isRemote) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(FishingActivator.class)) {
			((FishingActivator) effect.getActivator()).attemptFishingActivation(effect, callback, player);
		}
	}
}
