package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class DimensionCondition extends GenericCondition {

	public static final String TYPE_NAME = "Dimension";

	@SerializedName("Dimension Id")
	protected final Integer dimensionId;

	@SerializedName("Dimension Name")
	protected final String dimensionName;

	public DimensionCondition(@Nullable Integer dimensionId, @Nullable String dimensionName) {
		super();
		this.dimensionId = dimensionId;
		this.dimensionName = dimensionName;
	}

	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		ResourceLocation dimension = effectTarget.level().dimension().location();
		if(this.dimensionId != null) return dimension.equals(getLegacyDimension(this.dimensionId));
		return dimension.toString().equals(this.dimensionName) || dimension.getPath().equals(this.dimensionName);
	}

	//Numeric ids from older versions, only the vanilla dimensions can be matched
	@Nullable
	private static ResourceLocation getLegacyDimension(int id) {
		switch(id) {
			case 0: return Level.OVERWORLD.location();
			case -1: return Level.NETHER.location();
			case 1: return Level.END.location();
			default: return null;
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Dimension Id or Dimension Name: Required, Id is used if both are defined
	 * Dimension Name can be namespaced such as minecraft:the_nether, prefer names as numeric ids do not exist in newer versions
	 */
	@Override
	public boolean validate() {
		if(this.dimensionId == null && (this.dimensionName == null || this.dimensionName.isEmpty())) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, must define a dimension id or dimension name");
		else return true;
		return false;
	}
}