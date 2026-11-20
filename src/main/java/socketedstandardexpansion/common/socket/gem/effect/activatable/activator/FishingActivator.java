package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.ItemFishedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.api.common.capabilities.effectscache.CapabilityEffectsCacheHandler;
import socketed.api.common.capabilities.effectscache.ICapabilityEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.GenericEventCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class FishingActivator extends GenericActivator {

	public static final String TYPE_NAME = "Fishing";

	public FishingActivator(@Nullable GenericCondition condition) {
		super(condition);
	}

	protected void attemptFishingActivation(ActivatableGemEffect effect, GenericEventCallback<ItemFishedEvent> callback, EntityPlayer player) {
		if(this.testCondition(callback, player, player))
			effect.affectTargets(callback, player, player);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public String getTooltipString() {
		return I18n.format("socketed.tooltip.activator.fishing");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	@Mod.EventBusSubscriber
	public static class EventHandler {

		/**
		 * Event handling for FishingActivators, only fires when fishing up loot, not when pulling in entities
		 */
		@SubscribeEvent(priority = EventPriority.LOW)
		public static void onItemFished(ItemFishedEvent event) {
			if(event.isCanceled()) return;
			EntityPlayer player = event.getEntityPlayer();
			if(player == null || player.world.isRemote) return;

			ICapabilityEffectsCache cachedEffects = player.getCapability(CapabilityEffectsCacheHandler.CAP_EFFECTS_CACHE, null);
			if(cachedEffects == null) return;

			GenericEventCallback<ItemFishedEvent> callback = new GenericEventCallback<>(event);
			for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(FishingActivator.class)) {
				((FishingActivator) effect.getActivator()).attemptFishingActivation(effect, callback, player);
			}
		}
	}
}