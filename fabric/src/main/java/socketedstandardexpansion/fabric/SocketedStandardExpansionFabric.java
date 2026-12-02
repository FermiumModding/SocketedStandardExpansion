package socketedstandardexpansion.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import socketedstandardexpansion.common.SocketedStandardExpansionHooks;
import socketedstandardexpansion.common.socket.gem.effect.activatable.callback.BlockBreakCallback;

/**
 * Types and default gems are registered by Socketed through SocketedStandardExpansionAddon
 */
public class SocketedStandardExpansionFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, blockEntity) -> {
            BlockBreakCallback callback = new BlockBreakCallback(player, world, pos, state, false);
            SocketedStandardExpansionHooks.onBlockBreak(callback);
            return !callback.isCancelled();
        });
    }
}
