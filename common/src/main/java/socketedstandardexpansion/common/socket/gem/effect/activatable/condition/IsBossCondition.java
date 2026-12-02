package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketedstandardexpansion.platform.Services;

import javax.annotation.Nullable;

public class IsBossCondition extends GenericCondition {

	public static final String TYPE_NAME = "Is Boss";

	public IsBossCondition() {
		super();
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return Services.PLATFORM.isBoss(effectTarget);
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