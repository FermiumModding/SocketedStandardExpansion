package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class BiomeCondition extends GenericCondition {
	public static final String TYPE_NAME = "Biome";

	@SerializedName("Biome Id")
	protected final String biomeId;

	private transient ResourceKey<Biome> biome;

	public BiomeCondition(String biomeId) {
		super();
		this.biomeId = biomeId;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return effectTarget.level().getBiome(effectTarget.blockPosition()).is(this.biome);
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
	
	@Override
	public boolean validate() {
		if(this.biomeId == null || this.biomeId.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, biome id null or empty");
		else {
			//Biomes are loaded with the world after gems, so the biome can not be checked for existence here
			ResourceLocation id = ResourceLocation.tryParse(this.biomeId);
			this.biome = id == null ? null : ResourceKey.create(Registries.BIOME, id);
			if(this.biome == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, " + this.biomeId + " is not a valid biome id");
			else return true;
		}
		return false;
	}
}