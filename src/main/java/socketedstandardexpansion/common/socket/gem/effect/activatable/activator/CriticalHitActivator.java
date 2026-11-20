package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.Event;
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

public class CriticalHitActivator extends GenericActivator {

	public static final String TYPE_NAME = "Critical Hit";

	@SerializedName("Require Critical")
	protected Boolean requireCritical;

	public CriticalHitActivator(@Nullable GenericCondition condition, boolean requireCritical) {
		super(condition);
		this.requireCritical = requireCritical;
	}

	public static boolean isCritical(CriticalHitEvent event) {
		return event.getResult() == Event.Result.ALLOW || event.isVanillaCritical() && event.getResult() == Event.Result.DEFAULT;
	}

	protected void attemptCriticalHitActivation(ActivatableGemEffect effect, GenericEventCallback<CriticalHitEvent> callback, EntityPlayer player, EntityLivingBase target) {
		if(this.requireCritical && !isCritical(callback.getEvent())) return;
		if(this.testCondition(callback, player, target))
			effect.affectTargets(callback, player, target);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public String getTooltipString() {
		return I18n.format(this.requireCritical ? "socketed.tooltip.activator.criticalhit" : "socketed.tooltip.activator.criticalhit.any");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Require Critical: Optional, default true. If false, activates for every melee attack, which allows effects to force critical hits
	 */
	@Override
	public boolean validate() {
		if(this.requireCritical == null) this.requireCritical = true;
		return super.validate();
	}

	@Mod.EventBusSubscriber
	public static class EventHandler {

		/**
		 * Event handling for CriticalHitActivators, also receives RLCombat critical hits
		 */
		@SubscribeEvent(priority = EventPriority.LOW)
		public static void onCriticalHit(CriticalHitEvent event) {
			EntityPlayer player = event.getEntityPlayer();
			if(player.world.isRemote) return;
			if(!(event.getTarget() instanceof EntityLivingBase)) return;
			EntityLivingBase target = (EntityLivingBase) event.getTarget();

			ICapabilityEffectsCache cachedEffects = player.getCapability(CapabilityEffectsCacheHandler.CAP_EFFECTS_CACHE, null);
			if(cachedEffects == null) return;

			GenericEventCallback<CriticalHitEvent> callback = new GenericEventCallback<>(event);
			for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(CriticalHitActivator.class)) {
				((CriticalHitActivator) effect.getActivator()).attemptCriticalHitActivation(effect, callback, player, target);
			}
		}
	}
}