package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.common.socket.gem.effect.activatable.activator.AttackActivator.EventType;

import javax.annotation.Nullable;

public class EnvironmentalDamageActivator extends GenericActivator {

	public static final String TYPE_NAME = "Environmental Damage";

	@SerializedName("Event Type")
	protected EventType eventType;

	public EnvironmentalDamageActivator(@Nullable GenericCondition condition, EventType eventType) {
		super(condition);
		this.eventType = eventType;
	}

	public EventType getEventType() {
		return this.eventType;
	}

	/**
	 * Target is always the player taking damage
	 * If the callback is canceled, cancels the damage event
	 * @param effect the effect parent of this activator
	 * @param callback the damage callback to allow for the effect to cancel the event and conditions such as Damage Source to check the DamageSource
	 * @param player the player that is the source of the effect and that is taking damage
	 * @param type the event type that is being handled
	 */
	protected void attemptEnvironmentalDamageActivation(ActivatableGemEffect effect, DamageCallback callback, Player player, EventType type) {
		if(type != this.eventType) return;
		if(this.testCondition(callback, player, player)) {
			effect.affectTargets(callback, player, player);
		}
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.environmentaldamage");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Event Type: Optional, default HURT
	 * ATTACK can be used to fully prevent the damage when canceled, but fires even while the player is invulnerable
	 */
	@Override
	public boolean validate() {
		if(this.eventType == null) this.eventType = EventType.HURT;
		return super.validate();
	}

	/**
	 * Handling for EnvironmentalDamageActivators, called when a player is attacked, hurt or damaged
	 * Attacks and hurts with no damage should not be passed
	 */
	public static void handleDamage(DamageCallback callback, EventType type) {
		if(!(callback.getTarget() instanceof Player)) return;
		Player player = (Player)callback.getTarget();
		if(player.level().isClientSide()) return;
		DamageSource source = callback.getSource();
		if(source == null) return;
		if(source.getEntity() instanceof LivingEntity || source.getDirectEntity() instanceof LivingEntity) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(EnvironmentalDamageActivator.class)) {
			((EnvironmentalDamageActivator)effect.getActivator()).attemptEnvironmentalDamageActivation(effect, callback, player, type);
			if(callback.isCancelled()) return;
		}
	}
}
