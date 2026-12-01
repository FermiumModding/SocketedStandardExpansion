package socketedstandardexpansion.common.socket.gem.effect.activatable.callback;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import socketed.api.socket.gem.effect.activatable.callback.ICancellableCallback;
import socketed.api.socket.gem.effect.activatable.callback.IEffectCallback;

public class BlockBreakCallback implements IEffectCallback, ICancellableCallback {

    private final EntityPlayer player;
    private final World world;
    private final BlockPos pos;
    private final IBlockState state;
    private boolean cancelled;

    public BlockBreakCallback(EntityPlayer player, World world, BlockPos pos, IBlockState state, boolean cancelled) {
        this.player = player;
        this.world = world;
        this.pos = pos;
        this.state = state;
        this.cancelled = cancelled;
    }

    public EntityPlayer getPlayer() {
        return this.player;
    }

    public World getWorld() {
        return this.world;
    }

    public BlockPos getPos() {
        return this.pos;
    }

    public IBlockState getState() {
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
