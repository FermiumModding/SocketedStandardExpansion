package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.passive.AbstractHorse;
import net.minecraft.entity.player.EntityPlayer;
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
	public boolean testCondition(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(!(effectTarget instanceof IEntityOwnable)) return false;
		return playerSource.getUniqueID().equals(((IEntityOwnable) effectTarget).getOwnerId());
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