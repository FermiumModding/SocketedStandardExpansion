package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.DamageCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.activator.AttackActivator;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class DamageModifierGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Damage Modifier";

	public enum Operation {
		ADD,
		MULTIPLY
	}

	@SerializedName("Amount")
	private final Float amount;

	@SerializedName("Operation")
	private Operation operation;

	public DamageModifierGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float amount, Operation operation, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.amount = amount;
		this.operation = operation;
	}

	@Override
	public Component getTooltipComponent() {
		if(this.operation == Operation.MULTIPLY) {
			return Component.translatable("socketed.tooltip.effect.damagemodifier.multiply", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.amount));
		}
		return Component.translatable("socketed.tooltip.effect.damagemodifier.add", (this.amount >= 0 ? "+" : "") + ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.amount));
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;
		if(!(callback instanceof DamageCallback)) return;
		DamageCallback damage = (DamageCallback)callback;
		//Only hurt and damage amounts can be modified, not attacks
		if(!damage.isAmountModifiable()) return;
		if(damage.getTarget() != effectTarget) return;
		damage.setAmount(this.modify(damage.getAmount()));
	}

	private float modify(float damage) {
		float result = this.operation == Operation.MULTIPLY ? damage * this.amount : damage + this.amount;
		return Math.max(0.0F, result);
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Amount: Required
	 * Operation: Optional, default ADD
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.operation == null) this.operation = Operation.ADD;

			if(this.amount == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, amount must be defined");
			else if(!Float.isFinite(this.amount)) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, amount must be finite");
			else if(this.operation == Operation.MULTIPLY && this.amount < 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, multiply amount can not be negative");
			else {
				if(this.getActivator() instanceof AttackActivator && ((AttackActivator)this.getActivator()).getEventType() == AttackActivator.EventType.ATTACK) {
					SocketedStandardExpansionCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, the ATTACK event type has no damage to modify, use HURT or DAMAGE");
				}
				return true;
			}
		}
		return false;
	}
}