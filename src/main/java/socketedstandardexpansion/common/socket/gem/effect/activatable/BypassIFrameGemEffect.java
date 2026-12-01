package socketedstandardexpansion.common.socket.gem.effect.activatable;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;

import javax.annotation.Nullable;
import java.util.List;

public class BypassIFrameGemEffect extends ActivatableGemEffect {

	public static final String TYPE_NAME = "Bypass IFrame";

	public BypassIFrameGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
	}
	
	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.effect.bypassiframe");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, EntityPlayer playerSource, EntityLivingBase effectTarget) {
		if(playerSource != null && effectTarget != null && !playerSource.world.isRemote) {
			effectTarget.hurtResistantTime = 0;
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}