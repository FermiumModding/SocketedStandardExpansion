package socketedstandardexpansion.common.socket.gem.effect.activatable;

import com.google.gson.annotations.SerializedName;
import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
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
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.explosion");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(playerSource != null && effectTarget != null && !playerSource.level().isClientSide() && !exploding) {
			exploding = true;
			try {
				effectTarget.level().explode(playerSource, effectTarget.getX(), effectTarget.getY(), effectTarget.getZ(), this.strength, this.causesFire, this.damagesTerrain ? Level.ExplosionInteraction.TNT : Level.ExplosionInteraction.NONE);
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