package socketedstandardexpansion.common.socket.gem.effect.activatable;

import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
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
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.removetarget");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(effectTarget != null && !effectTarget.level().isClientSide() && effectTarget instanceof Mob) {
			((Mob)effectTarget).setTarget(null);
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}
}