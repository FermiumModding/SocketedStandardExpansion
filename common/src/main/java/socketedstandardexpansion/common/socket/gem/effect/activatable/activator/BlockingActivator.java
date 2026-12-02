package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.InteractionHand;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.common.socketable.SocketableHandler;
import socketed.api.common.socketable.ISocketable;
import socketed.api.socket.gem.effect.GenericGemEffect;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.socket.gem.effect.slot.SocketedSlotTypes;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nullable;

public class BlockingActivator extends GenericActivator {

	public static final String TYPE_NAME = "Blocking";

	@SerializedName("Directly Activated")
	protected Boolean directlyActivated;

	public BlockingActivator(@Nullable GenericCondition condition, boolean directlyActivated) {
		super(condition);
		this.directlyActivated = directlyActivated;
	}

	/**
	 * @param effect the effect parent of this activator
	 * @param callback the CancelEventCallback with the blocked DamageSource, allows effects to prevent the block
	 * @param player the player that is the source of the effect and that is blocking
	 * @param attacker the entity whose attack was blocked
	 * @param directlyActivated if the source of the effect is the shield being used rather than the player's effect cache
	 */
	protected void attemptBlockingActivation(ActivatableGemEffect effect, CancelEventCallback callback, Player player, LivingEntity attacker, boolean directlyActivated) {
		if(directlyActivated != this.directlyActivated) return;
		if(this.testCondition(callback, player, attacker)) {
			effect.affectTargets(callback, player, attacker);
		}
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.activator.blocking");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Directly Activated: Optional, default false
	 */
	@Override
	public boolean validate() {
		if(this.directlyActivated == null) this.directlyActivated = false;
		return super.validate();
	}

	/**
	 * Called when vanilla has determined the player is blocking the attack with their shield
	 * @return true if the block should still happen, false if an effect canceled it
	 */
	public static boolean onShieldBlock(Player player, DamageSource source) {
		if(player.level().isClientSide()) return true;

		boolean isMelee = SocketedUtil.isDamageSourceMelee(source);
		boolean isRanged = !isMelee && SocketedUtil.isDamageSourceRanged(source);
		LivingEntity attacker;
		if(isMelee) attacker = (LivingEntity)source.getDirectEntity();
		else if(isRanged) attacker = (LivingEntity)source.getEntity();
		else return true;
		if(attacker == player) return true;

		CancelEventCallback callback = new CancelEventCallback(false, source);

		//Handle cached effects
		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects != null) {
			for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(BlockingActivator.class)) {
				((BlockingActivator)effect.getActivator()).attemptBlockingActivation(effect, callback, player, attacker, false);
			}
		}
		if(callback.isCancelled()) return false;

		//Handle direct activation effects from the shield being used
		ItemStack shield = player.getUseItem();
		if(shield.isEmpty()) return true;
		ISocketable sockets = SocketableHandler.get(shield);
		if(sockets == null) return true;

		for(GenericGemEffect effect : sockets.getAllActiveEffects(player.getUsedItemHand() == InteractionHand.OFF_HAND ? SocketedSlotTypes.OFFHAND : SocketedSlotTypes.MAINHAND)) {
			if(effect instanceof ActivatableGemEffect && ((ActivatableGemEffect)effect).getActivator() instanceof BlockingActivator) {
				BlockingActivator activator = (BlockingActivator)((ActivatableGemEffect)effect).getActivator();
				activator.attemptBlockingActivation((ActivatableGemEffect)effect, callback, player, attacker, true);
			}
		}
		return !callback.isCancelled();
	}
}