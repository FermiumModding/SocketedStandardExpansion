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

public class KnockbackGemEffect extends ActivatableGemEffect {
	
	public static final String TYPE_NAME = "Knockback";
	
	@SerializedName("Strength")
	private final Float strength;
	
	@SerializedName("Inverted")
	private Boolean inverted;
	
	public KnockbackGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float strength, boolean inverted, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.strength = strength;
		this.inverted = inverted;
	}
	
	@Override
	public Component getTooltipComponent() {
		return this.inverted ? Component.translatable("socketed.tooltip.effect.knockback.inverted") : Component.translatable("socketed.tooltip.effect.knockback");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource != null && effectTarget != null && !playerSource.level().isClientSide() && effectTarget != playerSource) {
			if(this.inverted) knockBackIgnoreKBRes(effectTarget, 0.5F + this.strength, effectTarget.getX() - playerSource.getX(), effectTarget.getZ() - playerSource.getZ());
			else knockBackIgnoreKBRes(effectTarget, 0.5F + this.strength, playerSource.getX() - effectTarget.getX(), playerSource.getZ() - effectTarget.getZ());
		}
	}
	
	/**
	 * https://github.com/fonnymunkey/SoManyEnchantments/blob/master/src/main/java/com/shultrea/rin/util/EnchantUtil.java
	 */
	private static void knockBackIgnoreKBRes(LivingEntity entityIn, float strength, double xRatio, double zRatio) {
		entityIn.hasImpulse = true;
		double f = Math.sqrt(Math.max(0.1F, xRatio * xRatio + zRatio * zRatio));
		Vec3 motion = entityIn.getDeltaMovement();
		double motionX = motion.x / 2.0;
		double motionY = motion.y;
		double motionZ = motion.z / 2.0;
		motionX -= xRatio / f * (double)strength;
		motionZ -= zRatio / f * (double)strength;

		//Protection from non-finite XZ
		if(!Double.isFinite(motionX)) motionX = 0;
		if(!Double.isFinite(motionZ)) motionZ = 0;

		if(entityIn.onGround()) {
			motionY /= 2.0;
			motionY += strength;
			if(motionY > 0.4) {
				motionY = 0.4;
			}
		}

		//Protection from non-finite Y
		if(!Double.isFinite(motionY)) motionY = 0;

		entityIn.setDeltaMovement(motionX, motionY, motionZ);
		entityIn.hurtMarked = true;
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	/**
	 * Strength: Required
	 * Inverted: Optional, default false
	 */
	@Override
	public boolean validate() {
		if(this.inverted == null) this.inverted = false;
		
		if(super.validate()) {
			if(this.strength == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be defined");
			else if(this.strength <= 0.0F) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be greater than 0");
			else return true;
		}
		return false;
	}
}