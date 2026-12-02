package socketedstandardexpansion.common.socket.gem.effect.activatable;

import socketedstandardexpansion.platform.Services;
import net.minecraft.world.phys.Vec3;
import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class RandomTeleportGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Random Teleport";

	@SerializedName("Range")
	private Integer range;

	public RandomTeleportGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, int range, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.range = range;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.randomteleport", this.range);
	}

	//chorus fruit effect
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide()) return;
		Level world = effectTarget.level();
		double startX = effectTarget.getX();
		double startY = effectTarget.getY();
		double startZ = effectTarget.getZ();
		
		for(int i = 0; i < 16; i++) {
			double x = startX + (effectTarget.getRandom().nextDouble() - 0.5D) * 2.0D * this.range;
			double y = Mth.clamp(startY + (effectTarget.getRandom().nextInt(2 * this.range) - this.range), world.getMinBuildHeight(), world.getMinBuildHeight() + ((ServerLevel)world).getLogicalHeight() - 1);
			double z = startZ + (effectTarget.getRandom().nextDouble() - 0.5D) * 2.0D * this.range;

			Vec3 target = Services.PLATFORM.getEnderTeleportTarget(effectTarget, x, y, z);
			if(target == null) return;

			if(effectTarget.isPassenger()) effectTarget.stopRiding();
			if(effectTarget.randomTeleport(target.x, target.y, target.z, true)) {
				world.playSound(null, startX, startY, startZ, SoundEvents.CHORUS_FRUIT_TELEPORT, effectTarget.getSoundSource(), 1.0F, 1.0F);
				effectTarget.playSound(SoundEvents.CHORUS_FRUIT_TELEPORT, 1.0F, 1.0F);
				return;
			}
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Range: Optional, default 8 (same as chorus fruit), max distance in each direction
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.range == null) this.range = 8;
			if(this.range < 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, range can not be less than 1");
			else return true;
		}
		return false;
	}
}