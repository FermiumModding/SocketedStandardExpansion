package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class LaunchGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Launch";

	@SerializedName("Strength")
	private Float strength;

	public LaunchGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float strength, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.strength = strength;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.launch");
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;
		Vec3 motion = effectTarget.getDeltaMovement();
		effectTarget.setDeltaMovement(motion.x, Math.max(motion.y, 0.0D) + this.strength, motion.z);
		effectTarget.hasImpulse = true;
		effectTarget.hurtMarked = true;
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Strength: Required, above 0
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.strength == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be defined");
			else if(!Float.isFinite(this.strength) || this.strength <= 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be above 0");
			else return true;
		}
		return false;
	}
}