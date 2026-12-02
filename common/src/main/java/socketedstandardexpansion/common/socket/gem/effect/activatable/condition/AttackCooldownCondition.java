package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.util.SocketedUtil;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class AttackCooldownCondition extends GenericCondition {
	public static final String TYPE_NAME = "Attack Cooldown";

	@SerializedName("Attack Cooldown")
	protected final Float cooldown;

	public AttackCooldownCondition(float cooldown) {
		super();
		this.cooldown = cooldown;
	}

	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return SocketedUtil.getAttackStrength(playerSource) >= this.cooldown;
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	@Override
	public boolean validate() {
		if(this.cooldown == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, cooldown null");
		else if(this.cooldown < 0 || this.cooldown > 1) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, cooldown must be between zero and one");
		else return true;
		return false;
	}
}
