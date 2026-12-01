package socketedstandardexpansion.common.socket.gem.effect.activatable.callback;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;
import socketed.api.socket.gem.effect.activatable.callback.ICancellableCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;

public class FishingCallback implements IEffectCallback, ICancellableCallback {

    private final EntityPlayer angler;
    private final EntityFishHook hook;
    private boolean cancelled;

    public FishingCallback(EntityPlayer angler, EntityFishHook hook, boolean cancelled) {
        this.angler = angler;
        this.hook = hook;
        this.cancelled = cancelled;
    }

    public EntityPlayer getAngler() {
        return this.angler;
    }

    public EntityFishHook getHook() {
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
