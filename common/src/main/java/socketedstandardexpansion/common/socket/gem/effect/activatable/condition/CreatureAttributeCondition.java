package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.EntityPropertyCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class CreatureAttributeCondition extends EntityPropertyCondition {

	public static final String TYPE_NAME = "Creature Attribute";

	//Separate from the vanilla type so that the config format does not depend on it
	public enum CreatureAttribute {
		UNDEFINED(MobType.UNDEFINED),
		UNDEAD(MobType.UNDEAD),
		ARTHROPOD(MobType.ARTHROPOD),
		ILLAGER(MobType.ILLAGER);

		private final MobType vanilla;

		CreatureAttribute(MobType vanilla) {
			this.vanilla = vanilla;
		}

		public boolean matches(LivingEntity entity) {
			return entity.getMobType() == this.vanilla;
		}
	}

	/**
	 * UNDEFINED, UNDEAD, ARTHROPOD, ILLAGER
	 */
	@SerializedName("Creature Attribute")
	protected final CreatureAttribute creatureAttribute;

	public CreatureAttributeCondition(CreatureAttribute creatureAttribute, boolean checkForPlayer) {
		super(checkForPlayer);
		this.creatureAttribute = creatureAttribute;
	}

	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		return this.creatureAttribute.matches(determineAffectedEntity(playerSource, effectTarget));
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Creature Attribute: Required, one of UNDEFINED, UNDEAD, ARTHROPOD, ILLAGER
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.creatureAttribute == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Condition, creature attribute must be one of UNDEFINED, UNDEAD, ARTHROPOD, ILLAGER");
			else return true;
		}
		return false;
	}
}
