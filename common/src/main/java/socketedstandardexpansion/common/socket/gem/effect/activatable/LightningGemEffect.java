package socketedstandardexpansion.common.socket.gem.effect.activatable;

import socketedstandardexpansion.platform.Services;
import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.server.level.ServerLevel;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class LightningGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Lightning";

	//recursion
	private static boolean striking = false;

	@SerializedName("Damage")
	private Float damage;

	@SerializedName("Sets Fire")
	private Boolean setsFire;

	@SerializedName("Natural Strike")
	private Boolean naturalStrike;

	public LightningGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float damage, boolean setsFire, boolean naturalStrike, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.damage = damage;
		this.setsFire = setsFire;
		this.naturalStrike = naturalStrike;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.lightning", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.damage));
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide() || striking) return;
		striking = true;
		try {
			LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(effectTarget.level());
			if(bolt == null) return;
			bolt.moveTo(effectTarget.getX(), effectTarget.getY(), effectTarget.getZ());
			bolt.setVisualOnly(true);
			effectTarget.level().addFreshEntity(bolt);
			if(this.damage > 0) {
				effectTarget.hurt(new DamageSource(effectTarget.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.LIGHTNING_BOLT), bolt, playerSource), this.damage);
			}
			if(this.setsFire) effectTarget.setSecondsOnFire(8);
			if(this.naturalStrike && !effectTarget.isRemoved() && effectTarget.getHealth() > 0.0F && !Services.PLATFORM.isLightningStrikeCancelled(effectTarget, bolt)) {
				effectTarget.thunderHit((ServerLevel)effectTarget.level(), bolt);
			}
		}
		finally {
			striking = false;
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Damage: Optional, default 5 (same as vanilla lightning)
	 * Sets Fire: Optional, default false, sets the target on fire for 8 seconds like vanilla lightning
	 * Natural Strike: Optional, default false
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.damage == null) this.damage = 5.0F;
			if(this.setsFire == null) this.setsFire = false;
			if(this.naturalStrike == null) this.naturalStrike = false;
			if(!Float.isFinite(this.damage) || this.damage < 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, damage can not be negative");
			else return true;
		}
		return false;
	}
}