package socketedstandardexpansion.common.socket.gem.effect.activatable.activator;

import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.entity.player.EntityPlayer;
import socketed.api.common.effectscache.EffectsCacheHandler;
import socketed.api.common.effectscache.IEffectsCache;
import socketed.api.socket.gem.effect.activatable.ActivatableGemEffect;
import socketed.api.socket.gem.effect.activatable.activator.GenericActivator;
import socketed.api.socket.gem.effect.activatable.callback.CancelEventCallback;
import socketed.api.socket.gem.effect.activatable.condition.GenericCondition;

import javax.annotation.Nullable;

public class JumpActivator extends GenericActivator {

	public static final String TYPE_NAME = "Jump";

	public JumpActivator(@Nullable GenericCondition condition) {
		super(condition);
	}

	protected void attemptJumpActivation(ActivatableGemEffect effect, CancelEventCallback callback, EntityPlayer player) {
		if(this.testCondition(callback, player, player)) {
			effect.affectTargets(callback, player, player);
		}
	}

	@Override
	public ITextComponent getTooltipComponent() {
		return new TextComponentTranslation("socketed.tooltip.activator.jump");
	}

	@Override
	public String getTypeName() {
		return TYPE_NAME;
	}

	/**
	 * Handling for JumpActivators, called when a player jumps
	 * Jumping can not be cancelled, the callback is only for effects that expect one
	 */
	public static void handleJump(EntityPlayer player) {
		if(player.world.isRemote) return;

		IEffectsCache cachedEffects = EffectsCacheHandler.get(player);
		if(cachedEffects == null) return;

		CancelEventCallback callback = new CancelEventCallback(false);
		for(ActivatableGemEffect effect : cachedEffects.getEffectsForActivator(JumpActivator.class)) {
			((JumpActivator)effect.getActivator()).attemptJumpActivation(effect, callback, player);
		}
	}
}
