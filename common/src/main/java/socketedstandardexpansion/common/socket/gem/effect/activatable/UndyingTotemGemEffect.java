package socketedstandardexpansion.common.socket.gem.effect.activatable;

import net.minecraft.network.chat.Component;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;
import socketed.api.socket.gem.effect.activatable.target.GenericTarget;
import socketed.api.socket.gem.effect.slot.ISlotType;
import socketed.common.socket.gem.effect.activatable.CancelEventGemEffect;
import socketed.common.socket.gem.effect.activatable.MultiEffectGemEffect;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.common.socket.gem.effect.activatable.activator.DeathTotemCheckActivator;

import javax.annotation.Nullable;
import java.util.List;

public class UndyingTotemGemEffect extends ActivatableGemEffect {
	
	public static final String TYPE_NAME = "Undying Totem";
	
	public UndyingTotemGemEffect(ISlotType slotType, GenericActivator activator, List<GenericTarget> targets, String tooltipKey) {
		super(slotType, activator, targets, tooltipKey);
	}
	
	@Override
	public Component getTooltipComponent() {
		return Component.translatable("socketed.tooltip.effect.undyingtotem");
	}
	
	@Override
	public void performEffect(@Nullable IEffectCallback callback, Player playerSource, LivingEntity effectTarget) {
		if(effectTarget != null && !effectTarget.level().isClientSide()) {
			effectTarget.setHealth(1.0F);
			effectTarget.removeAllEffects();
			effectTarget.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 900, 1));
			effectTarget.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 100, 1));
			if(effectTarget instanceof Player) effectTarget.level().broadcastEntityEvent(effectTarget, (byte)35);
		}
	}
	
	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	@Override
	public boolean validate() {
		if(super.validate()) {
			if(this.getActivator() instanceof DeathTotemCheckActivator) {
				SocketedStandardExpansionCommon.LOGGER.warn("Possible invalid " + this.getTypeName() + " Effect, does not prevent death on its own, combine it with a " + CancelEventGemEffect.TYPE_NAME + " Effect in a " + MultiEffectGemEffect.TYPE_NAME + " Effect");
			}
			return true;
		}
		return false;
	}
}