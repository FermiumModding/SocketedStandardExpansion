package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.EntityPropertyCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.Arrays;

public class EntityStateCondition extends EntityPropertyCondition {

	public static final String TYPE_NAME = "Entity State";

	public enum EntityState {
		BURNING,
		MOUNTED,
		WET,
		SNEAKING,
		SPRINTING,
		ON_GROUND,
		AIRBORNE,
		IN_WATER,
		IN_LAVA,
		ON_LADDER,
		ELYTRA_FLYING,
		USING_ITEM,
		BLOCKING
	}

	@SerializedName("State")
	protected final EntityState state;

	public EntityStateCondition(EntityState state, boolean checkForPlayer) {
		super(checkForPlayer);
		this.state = state;
	}

	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		LivingEntity entity = determineAffectedEntity(playerSource, effectTarget);
		switch(this.state) {
			case BURNING: return entity.isOnFire();
			case MOUNTED: return entity.isPassenger();
			case WET: return entity.isInWaterRainOrBubble();
			case SNEAKING: return entity.isShiftKeyDown();
			case SPRINTING: return entity.isSprinting();
			case ON_GROUND: return entity.onGround();
			case AIRBORNE: return !entity.onGround() && !entity.isInWater() && !entity.isInLava() && !entity.onClimbable() && !entity.isPassenger();
			case IN_WATER: return entity.isInWater();
			case IN_LAVA: return entity.isInLava();
			case ON_LADDER: return entity.onClimbable();
			case ELYTRA_FLYING: return entity.isFallFlying();
			case USING_ITEM: return entity.isUsingItem();
			case BLOCKING: return entity.isBlocking();
			default: return false;
		}
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * State: Required
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.state == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, state must be one of " + Arrays.toString(EntityState.values()));
			else return true;
		}
		return false;
	}
}