package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.platform.Services;

import javax.annotation.Nullable;
import java.util.List;

public class DisableShieldGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Disable Shield";

	@SerializedName("Duration")
	private Integer duration;

	public DisableShieldGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, int duration, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.duration = duration;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.disableshield", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.duration / 20.0F));
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;
		if(!effectTarget.isUsingItem()) return;
		ItemStack active = effectTarget.getUseItem();
		if(active.isEmpty() || !Services.PLATFORM.isShield(active, effectTarget)) return;

		if(effectTarget instanceof Player) {
			((Player)effectTarget).getCooldowns().addCooldown(active.getItem(), this.duration);
		}
		effectTarget.stopUsingItem();
		effectTarget.level().broadcastEntityEvent(effectTarget, (byte)30);
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Duration: Optional, default 100 (same as axes)
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.duration == null) this.duration = 100;
			if(this.duration < 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, duration can not be less than 1");
			else return true;
		}
		return false;
	}
}