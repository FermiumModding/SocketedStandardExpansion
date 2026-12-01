package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.CriticalHitEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.GenericEventCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.activator.MultiEffectActivator;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.CriticalHitActivator;

import javax.annotation.Nullable;
import java.util.List;

public class CriticalModifierGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Critical Modifier";
	private static final float VANILLA_CRIT_MULTIPLIER = 1.5F;

	public enum Operation {
		ADD,
		MULTIPLY
	}

	@SerializedName("Amount")
	protected Float amount;

	@SerializedName("Operation")
	protected Operation operation;

	@SerializedName("Force Critical")
	protected Boolean forceCritical;

	public CriticalModifierGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, @Nullable Float amount, @Nullable Operation operation, @Nullable Boolean forceCritical, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.amount = amount;
		this.operation = operation;
		this.forceCritical = forceCritical;
	}

	@Override
	public ITextComponent getTooltipComponent() {
		ITextComponent tooltip = new TextComponentString("");
		if(this.forceCritical != null) tooltip.appendSibling(new TextComponentTranslation(this.forceCritical ? "socketed.tooltip.effect.criticalmodifier.force" : "socketed.tooltip.effect.criticalmodifier.deny"));
		if(this.amount != null) {
			if(this.forceCritical != null) tooltip.appendText(", ");
			if(this.operation == Operation.MULTIPLY) tooltip.appendSibling(new TextComponentTranslation("socketed.tooltip.effect.criticalmodifier.multiply", ItemStack.DECIMALFORMAT.format(this.amount)));
			else tooltip.appendSibling(new TextComponentTranslation("socketed.tooltip.effect.criticalmodifier.add", (this.amount >= 0 ? "+" : "") + ItemStack.DECIMALFORMAT.format(this.amount)));
		}
		return tooltip;
	}

	//Only modifies the critical hit of the attacking player, so the effect needs to target Self
	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(!(callback instanceof GenericEventCallback)) return;
		Event genericEvent = ((GenericEventCallback<?>) callback).getEvent();
		if(!(genericEvent instanceof CriticalHitEvent)) return;
		CriticalHitEvent event = (CriticalHitEvent) genericEvent;
		if(event.getEntityPlayer() != effectTarget) return;

		if(this.forceCritical != null) {
			event.setResult(this.forceCritical ? Event.Result.ALLOW : Event.Result.DENY);
			//Non-critical hits start with a multiplier of 1
			if(this.forceCritical && !event.isVanillaCritical() && event.getDamageModifier() == event.getOldDamageModifier())
				event.setDamageModifier(VANILLA_CRIT_MULTIPLIER);
		}
		if(this.amount != null) {
			float modifier = this.operation == Operation.MULTIPLY ? event.getDamageModifier() * this.amount : event.getDamageModifier() + this.amount;
			event.setDamageModifier(Math.max(0, modifier));
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Amount: Optional, changes the damage multiplier of critical hits (vanilla 1.5)
	 * Operation: Optional, default ADD
	 * Force Critical: Optional, true makes the hit critical, false prevents it
	 * Requires at least one of Amount or Force Critical
	 */
	@Override
	public boolean validate() {
		if(!super.validate()) return false;
		if(this.operation == null) this.operation = Operation.ADD;

		if(this.amount == null && this.forceCritical == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, must define amount or force critical");
		else if(this.amount != null && !Float.isFinite(this.amount)) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, amount must be finite");
		else if(this.amount != null && this.operation == Operation.MULTIPLY && this.amount < 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, multiply amount can not be negative");
		else {
			if(!(this.getActivator() instanceof CriticalHitActivator) && !(this.getActivator() instanceof MultiEffectActivator))
				SocketedStandardExpansionCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, requires the Critical Hit activator to have any effect");
			return true;
		}
		return false;
	}
}