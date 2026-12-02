package socketedstandardexpansion.common.socket.gem.effect.activatable.callback;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import socketed.api.socket.gem.effect.activatable.callback.ICancellableCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;

public class BlockBreakCallback implements IEffectCallback, ICancellableCallback {

    private final Player player;
    private final Level world;
    private final BlockPos pos;
    private final BlockState state;
    private boolean cancelled;

    public BlockBreakCallback(Player player, Level world, BlockPos pos, BlockState state, boolean cancelled) {
        this.player = player;
        this.world = world;
        this.pos = pos;
        this.state = state;
        this.cancelled = cancelled;
    }

    public Player getPlayer() {
        return this.player;
    }

    public Level getWorld() {
        return this.world;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public BlockState getState() {
        return this.state;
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
