package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class PetCondition extends GenericCondition {

	public static final String TYPE_NAME = "Pet";

	public PetCondition() {
		super();
	}

	//Pets are all entities owned by the player
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(!(effectTarget instanceof OwnableEntity)) return false;
		return playerSource.getUUID().equals(((OwnableEntity) effectTarget).getOwnerUUID());
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	@Override
	public boolean validate() {
		return true;
	}
}