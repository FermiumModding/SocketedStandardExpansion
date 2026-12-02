package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.platform.Services;

import javax.annotation.Nullable;

public class BiomeTypeCondition extends GenericCondition {
	public static final String TYPE_NAME = "Biome Type";

	@SerializedName("Biome Type")
	protected final String biomeTypeName;

	private transient TagKey<Biome> biomeTag;

	public BiomeTypeCondition(String biomeTypeName) {
		super();
		this.biomeTypeName = biomeTypeName;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return effectTarget.level().getBiome(effectTarget.blockPosition()).is(this.biomeTag);
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	@Override
	public boolean validate() {
		if(this.biomeTypeName == null || this.biomeTypeName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, biome type name null or empty");
		else {
			//Tags are loaded with datapacks after gems, so the tag can not be checked for existence here
			this.biomeTag = Services.PLATFORM.getBiomeTypeTag(this.biomeTypeName);
			if(this.biomeTag == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, " + this.biomeTypeName + " is not a valid biome type or tag");
			else return true;
		}
		return false;
	}
}