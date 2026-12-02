package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceLocation;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class IsSpecificEntityCondition extends GenericCondition {

	public static final String TYPE_NAME = "Entity";
	@SerializedName("Entity")
	private final String entityName;

	public IsSpecificEntityCondition(String entityName) {
		super();
		this.entityName = entityName;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		ResourceLocation loc = BuiltInRegistries.ENTITY_TYPE.getKey(effectTarget.getType());
		return loc != null && loc.toString().equals(entityName);
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	@Override
	public boolean validate() {
		if(entityName == null || entityName.isEmpty()) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, must define entity mob id");
		else return true;
		return false;
	}
}