package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.EntityPropertyCondition;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;

public class CreatureAttributeCondition extends EntityPropertyCondition {

	public static final String TYPE_NAME = "Creature Attribute";

	//Separate from the vanilla type so that the config format does not depend on it
	public enum CreatureAttribute {
		UNDEFINED(EnumCreatureAttribute.UNDEFINED),
		UNDEAD(EnumCreatureAttribute.UNDEAD),
		ARTHROPOD(EnumCreatureAttribute.ARTHROPOD),
		ILLAGER(EnumCreatureAttribute.ILLAGER);

		private final EnumCreatureAttribute vanilla;

		CreatureAttribute(EnumCreatureAttribute vanilla) {
			this.vanilla = vanilla;
		}

		public boolean matches(EntityLivingBase entity) {
			return entity.getCreatureAttribute() == this.vanilla;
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
	public boolean testCondition(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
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
