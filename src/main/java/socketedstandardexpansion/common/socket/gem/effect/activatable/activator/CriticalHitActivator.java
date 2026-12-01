package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.CriticalHitCallback;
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

	protected void attemptCriticalHitActivation(ActivatableGemEffect effect, CriticalHitCallback callback, EntityPlayer player, EntityLivingBase target) {
		if(this.requireCritical && !callback.isCritical()) return;
		if(this.testCondition(callback, player, target))
			effect.affectTargets(callback, player, target);
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation(this.requireCritical ? "socketed.tooltip.activator.criticalhit" : "socketed.tooltip.activator.criticalhit.any");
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

	/**
	 * Handling for CriticalHitActivators, called when a melee hit by a player checks for a critical hit, also receives RLCombat critical hits
	 */
	public static void handleCriticalHit(CriticalHitCallback callback) {
		EntityPlayer player = callback.getPlayer();
		if(player.world.isRemote) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(CriticalHitActivator.class)) {
			((CriticalHitActivator) effect.getActivator()).attemptCriticalHitActivation(effect, callback, player, callback.getTarget());
		}
	}
}
