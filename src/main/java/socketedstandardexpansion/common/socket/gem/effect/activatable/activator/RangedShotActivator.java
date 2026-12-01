package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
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
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class RangedShotActivator extends GenericActivator {

	public static final String TYPE_NAME = "Ranged Shot";

	@SerializedName("Directly Activated")
	protected Boolean directlyActivated;

	@SerializedName("Minimum Charge")
	protected Float minimumCharge;

	public RangedShotActivator(@Nullable GenericCondition condition, boolean directlyActivated, float minimumCharge) {
		super(condition);
		this.directlyActivated = directlyActivated;
		this.minimumCharge = minimumCharge;
	}

	/**
	 * Called when a player releases a bow
	 * @param effect the effect parent of this activator
	 * @param callback the cancellable callback, allows effects to cancel the shot
	 * @param player the player that is the source of the effect and that is shooting
	 * @param velocity the arrow velocity from the bow's charge, between 0 and 1
	 * @param directlyActivated if the source of the effect is the bow being shot rather than the player's effect cache
	 */
	protected void attemptRangedShotActivation(ActivatableGemEffect effect, CancelEventCallback callback, EntityPlayer player, float velocity, boolean directlyActivated) {
		if(directlyActivated != this.directlyActivated) return;
		if(velocity < this.minimumCharge) return;
		if(this.testCondition(callback, player, player)) {
			effect.affectTargets(callback, player, player);
		}
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.activator.rangedshot");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Directly Activated: Optional, default false
	 * Minimum Charge: Optional, default 0, between 0 and 1 (1 is a fully drawn bow)
	 */
	@Override
	public boolean validate() {
		if(this.directlyActivated == null) this.directlyActivated = false;
		if(this.minimumCharge == null) this.minimumCharge = 0.0F;

		if(this.minimumCharge < 0 || this.minimumCharge > 1) {
			SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Activator, minimum charge must be between 0.0 and 1.0");
			return false;
		}
		return super.validate();
	}

	/**
	 * Handling for RangedShotActivators, called when a player releases a bow
	 * @param charge the ticks the bow was drawn for
	 */
	public static void handleArrowLoose(EntityPlayer player, ItemStack bow, int charge, boolean hasAmmo, CancelEventCallback callback) {
		if(player == null || player.world.isRemote) return;
		if(!hasAmmo) return;
		if(charge < 0) return;
		float velocity = ItemBow.getArrowVelocity(charge);
		if(velocity < 0.1F) return;

		//Handle cached effects
		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects != null) {
			for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(RangedShotActivator.class)) {
				((RangedShotActivator)effect.getActivator()).attemptRangedShotActivation(effect, callback, player, velocity, false);
			}
		}

		if(callback.isCancelled()) return;

		//Handle direct activation effects from the bow being shot
		if(bow.isEmpty()) return;

		ISocketable sockets = SocketableHandler.get(bow);
		if(sockets == null) return;

		EnumHand hand = player.getActiveHand();
		for(GenericGemEffect effect : sockets.getAllActiveEffects(hand == EnumHand.OFF_HAND ? SocketedSlotTypes.OFFHAND : SocketedSlotTypes.MAINHAND)) {
			if(effect instanceof ActivatableGemEffect && ((ActivatableGemEffect)effect).getActivator() instanceof RangedShotActivator) {
				RangedShotActivator activator = (RangedShotActivator)((ActivatableGemEffect)effect).getActivator();
				activator.attemptRangedShotActivation((ActivatableGemEffect)effect, callback, player, velocity, true);
			}
		}
	}
}
