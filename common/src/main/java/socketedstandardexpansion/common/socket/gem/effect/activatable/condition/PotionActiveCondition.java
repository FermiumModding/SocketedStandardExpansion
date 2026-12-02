package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.EntityPropertyCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class PotionActiveCondition extends EntityPropertyCondition {

	public static final String TYPE_NAME = "Potion Active";

	@SerializedName("Potion Name")
	private final String potionName;

	@SerializedName("Minimum Amplifier")
	protected Integer minAmplifier;

	@SerializedName("Minimum Duration")
	protected Integer minDuration;

	private transient MobEffect potion;

	public PotionActiveCondition(String potionName, Integer minAmplifier, Integer minDuration, boolean checkForPlayer) {
		super(checkForPlayer);
		this.potionName = potionName;
		this.minAmplifier = minAmplifier;
		this.minDuration = minDuration;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		MobEffectInstance effect = determineAffectedEntity(playerSource, effectTarget).getEffect(potion);
		if(effect == null) return false;
		if(this.minAmplifier != null && effect.getAmplifier() < this.minAmplifier) return false;
		if(this.minDuration != null && effect.getDuration() < this.minDuration) return false;
		return true;
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Potion Name: Required
	 * Min Amplifier: Default null (always pass)
	 * Min Duration: Default null (always pass)
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if (this.potionName == null || this.potionName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, potion name null or empty");
			else {
				ResourceLocation id = ResourceLocation.tryParse(this.potionName);
				this.potion = id == null ? null : BuiltInRegistries.MOB_EFFECT.get(id);
				if (this.potion == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, " + this.potionName + ", potion does not exist");
				else return true;
			}
		}
		return false;
	}
}