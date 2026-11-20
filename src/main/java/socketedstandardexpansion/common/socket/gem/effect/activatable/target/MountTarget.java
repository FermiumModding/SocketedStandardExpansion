package socketedstandardexpansion.common.socket.gem.effect.activatable.target;

import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;

import javax.annotation.Nullable;

public class MountTarget extends GenericTarget {

	public static final String TYPE_NAME = "Mount";

	public MountTarget(@Nullable GenericCondition condition) {
		super(condition);
	}

	//Non-living mounts like boats and minecarts are ignored
	@Override
	public void affectTarget(ActivatableGemEffect effect, @Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		Entity mount = playerSource.getRidingEntity();
		if(!(mount instanceof EntityLivingBase)) return;
		EntityLivingBase livingMount = (EntityLivingBase) mount;
		if(this.testCondition(callback, playerSource, livingMount)) {
			effect.performEffect(callback, playerSource, livingMount);
		}
	}

	@SideOnly(Side.CLIENT)
	@Override
	public String getTooltipString() {
		return I18n.format("socketed.tooltip.target.mount");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}