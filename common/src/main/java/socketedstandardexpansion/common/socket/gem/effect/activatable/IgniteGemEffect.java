package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class IgniteGemEffect extends ActivatableGemEffect {
	
	public static final String TYPE_NAME = "Ignite";
	
	@SerializedName("Duration")
	private final Integer duration;
	
	public IgniteGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, int duration, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.duration = duration;
	}
	
	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.ignite", this.duration);
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource != null && effectTarget != null && !playerSource.level().isClientSide()) {
			effectTarget.setSecondsOnFire(this.duration);
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	/**
	 * Duration: Required
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.duration == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, duration must be defined");
			else if(this.duration < 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, duration can not be less than 1");
			else return true;
		}
		return false;
	}
}