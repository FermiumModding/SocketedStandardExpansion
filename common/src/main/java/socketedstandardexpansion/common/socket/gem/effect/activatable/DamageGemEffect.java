package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import socketedstandardexpansion.common.util.SocketedDamageSource;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.mixin.vanilla.ILivingEntityMixin;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Optional;

public class DamageGemEffect extends ActivatableGemEffect {
	public static final String TYPE_NAME = "Damage";

	//recursion
	private static boolean damaging = false;

	@SerializedName("Amount")
	private Float amount;

	@SerializedName("Damage Type")
	private String damageType;

	@SerializedName("Bypass Armor")
	private Boolean bypassArmor;

	@SerializedName("Bypass IFrames")
	private Boolean bypassIFrames;

	public DamageGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float amount, String damageType, boolean bypassArmor, boolean bypassIFrames, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.amount = amount;
		this.damageType = damageType;
		this.bypassArmor = bypassArmor;
		this.bypassIFrames = bypassIFrames;
	}

	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.damage", ItemStack.ATTRIBUTE_MODIFIER_FORMAT.format(this.amount));
	}

	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource == null || effectTarget == null || playerSource.level().isClientSide() || damaging) return;
		if(!effectTarget.isAlive() || effectTarget.getHealth() <= 0.0F) return;

		SocketedDamageSource source = new SocketedDamageSource(this.getDamageType(playerSource), playerSource, this.bypassArmor);

		int prevHurtResistantTime = effectTarget.invulnerableTime;
		float prevLastDamage = ((ILivingEntityMixin)effectTarget).socketedstandardexpansion$getLastHurt();
		damaging = true;
		try {
			if(this.bypassIFrames) effectTarget.invulnerableTime = 0;
			effectTarget.hurt(source, this.amount);
		}
		finally {
			damaging = false;
			if(this.bypassIFrames) {
				effectTarget.invulnerableTime = prevHurtResistantTime;
				((ILivingEntityMixin)effectTarget).socketedstandardexpansion$setLastHurt(prevLastDamage);
			}
		}
	}

	/**
	 * Damage types are registry based, "player" is kept as an alias of the player attack type for configs from older versions
	 */
	private Holder<DamageType> getDamageType(Player player) {
		ResourceKey<DamageType> key = DamageTypes.PLAYER_ATTACK;
		if(!"player".equals(this.damageType)) {
			ResourceLocation id = ResourceLocation.tryParse(this.damageType);
			if(id != null) key = ResourceKey.create(Registries.DAMAGE_TYPE, id);
		}
		Optional<? extends Holder<DamageType>> holder = player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolder(key);
		return holder.isPresent() ? holder.get() : player.level().damageSources().playerAttack(player).typeHolder();
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Amount: Required, greater than 0
	 * Damage Type: Optional, default "player", "thorns" will not trigger attack activators
	 * Bypass Armor: Optional, default false
	 * Bypass IFrames: Optional, default false, allows the damage to apply to targets that were just hit
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.damageType == null || this.damageType.isEmpty()) this.damageType = "player";
			if(this.bypassArmor == null) this.bypassArmor = false;
			if(this.bypassIFrames == null) this.bypassIFrames = false;
			if(this.amount == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, amount must be defined");
			else if(!Float.isFinite(this.amount) || this.amount <= 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, amount must be greater than 0");
			else return true;
		}
		return false;
	}
}