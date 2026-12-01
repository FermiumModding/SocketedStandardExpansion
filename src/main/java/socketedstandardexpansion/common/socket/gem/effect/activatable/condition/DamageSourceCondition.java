package socketedstandardexpansion.common.socket.gem.effect.activatable.condition;

import com.google.gson.annotations.SerializedName;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.socket.gem.effect.activatable.callback.IDamageSourceCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.util.SocketedUtil;

import javax.annotation.Nullable;

public class DamageSourceCondition extends GenericCondition {
	public static final String TYPE_NAME = "Damage Source";

	@SerializedName("Require Melee")
	protected Boolean requireMelee;
	@SerializedName("Require Ranged")
	protected Boolean requireRanged;
	@SerializedName("Required Damage Type")
	protected String requiredDamageType;

	public DamageSourceCondition(boolean allowsMelee, boolean allowsRanged, String allowedDamageType) {
		super();
		this.requireMelee = allowsMelee;
		this.requireRanged = allowsRanged;
		this.requiredDamageType = allowedDamageType;
	}
	
	@Override
	public boolean testCondition(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		try {
			DamageSource source;
			if(callback instanceof IDamageSourceCallback) source = ((IDamageSourceCallback)callback).getSource();
			else return false;
			if(source == null) return false;
			
			if(this.requireMelee && (!SocketedUtil.isDamageSourceMelee(source) || source.isExplosion())) return false;
			else if(this.requireRanged && !SocketedUtil.isDamageSourceRanged(source)) return false;
			else return this.requiredDamageType.isEmpty() || source.getDamageType().equals(requiredDamageType);
		}
		catch(Exception exception) {
			return false;
		}
    }
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Require Melee: optional, default false
	 * Require Ranged: optional, default false
	 * Required Damage Type: optional, default empty
	 */
	@Override
	public boolean validate() {
		if(this.requireMelee == null) this.requireMelee = false;
		if(this.requireRanged == null) this.requireRanged = false;
		if(this.requiredDamageType == null) this.requiredDamageType = "";

		return true;
	}

}