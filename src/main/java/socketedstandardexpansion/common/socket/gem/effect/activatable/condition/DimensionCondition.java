package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.WorldProvider;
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
	public boolean testCondition(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		WorldProvider provider = effectTarget.world.provider;
		if(this.dimensionId != null) return provider.getDimension() == this.dimensionId;
		String name = provider.getDimensionType().getName();
		return name.equals(this.dimensionName) || name.equals(getPath(this.dimensionName));
	}

	//Accepts namespaced ids such as minecraft:the_nether, dimension type names here have no namespace
	private static String getPath(String name) {
		int separator = name.indexOf(':');
		return separator < 0 ? name : name.substring(separator + 1);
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