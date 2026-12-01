package socketedstandardexpansion.common.socket.gem.effect.activatable;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;

import javax.annotation.Nullable;
import java.util.List;

public class LoseTargetGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Lose Target";

	public LoseTargetGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
	}
	
	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.effect.removetarget");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(effectTarget != null && !effectTarget.world.isRemote && effectTarget instanceof EntityLiving) {
			((EntityLiving)effectTarget).setAttackTarget(null);
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}