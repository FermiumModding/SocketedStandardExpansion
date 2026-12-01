package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

import javax.annotation.Nullable;
import java.util.List;

public class ExplosionGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Explosion";

	@SerializedName("Strength")
	private final Float strength;
	@SerializedName("Causes Fire")
	private Boolean causesFire;
	@SerializedName("Damages Terrain")
	private Boolean damagesTerrain;

	private static boolean exploding = false;
	
	public ExplosionGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, float strength, boolean causesFire, boolean damagesTerrain, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
		this.strength = strength;
		this.causesFire = causesFire;
		this.damagesTerrain = damagesTerrain;
	}
	
	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.effect.explosion");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(playerSource != null && effectTarget != null && !playerSource.world.isRemote && !exploding) {
			exploding = true;
			try {
				effectTarget.world.newExplosion(playerSource, effectTarget.posX, effectTarget.posY, effectTarget.posZ, this.strength, this.causesFire, this.damagesTerrain);
			}
			finally {
				exploding = false;
			}
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Strength: Required, positive float
	 * Damages Terrain: Optional, default false
	 * Causes Fire: Optional, default false
	 */
	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.damagesTerrain == null) this.damagesTerrain = false;
			if(this.causesFire == null) this.causesFire = false;

			if(this.strength == null) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be defined");
			else if(this.strength <= 0) SocketedStandardExpansionCommon.LOGGER.warn("Invalid " + this.getTypeName() + " Effect, strength must be positive");
			else return true;
		}
		return false;
	}
}