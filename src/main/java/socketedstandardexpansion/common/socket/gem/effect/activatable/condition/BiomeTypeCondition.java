package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.biome.Biome;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.platform.Services;

import javax.annotation.Nullable;

public class BiomeTypeCondition extends GenericCondition {
	public static final String TYPE_NAME = "Biome Type";

	@SerializedName("Biome Type")
	protected final String biomeTypeName;

	public BiomeTypeCondition(String biomeTypeName) {
		super();
		this.biomeTypeName = biomeTypeName;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		Biome biome = effectTarget.world.getBiome(effectTarget.getPosition());
		return Services.PLATFORM.biomeHasType(biome, this.biomeTypeName);
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	@Override
	public boolean validate() {
		if(this.biomeTypeName == null || this.biomeTypeName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, biome type name null or empty");
		else {
			if(!Services.PLATFORM.isBiomeTypeValid(this.biomeTypeName))
				SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, biome type does not exist");
			else return true;
		}
		return false;
	}
}