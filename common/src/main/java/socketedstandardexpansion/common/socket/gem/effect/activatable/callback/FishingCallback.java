package socketedstandardexpansion.common.socket.gem.effect.activatable.callback;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import socketed.api.socket.gem.effect.activatable.callback.ICancellableCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;

public class FishingCallback implements IEffectCallback, ICancellableCallback {

    private final Player angler;
    private final FishingHook hook;
    private boolean cancelled;

    public FishingCallback(Player angler, FishingHook hook, boolean cancelled) {
        this.angler = angler;
        this.hook = hook;
        this.cancelled = cancelled;
    }

    public Player getAngler() {
        return this.angler;
    }

    public FishingHook getHook() {
        return this.hook;
    }

    @Override
    public void setCancelled(boolean val) {
        this.cancelled = val;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
}
