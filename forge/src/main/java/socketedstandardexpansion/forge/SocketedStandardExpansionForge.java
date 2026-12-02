package socketedstandardexpansion.forge;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import socketedstandardexpansion.SocketedStandardExpansionCommon;
import socketedstandardexpansion.forge.event.SocketedStandardExpansionForgeEvents;

/**
 * Types and default gems are registered by Socketed through SocketedStandardExpansionAddon
 */
@Mod(SocketedStandardExpansionCommon.MODID)
public class SocketedStandardExpansionForge {

    public SocketedStandardExpansionForge() {
        MinecraftForge.EVENT_BUS.register(SocketedStandardExpansionForgeEvents.class);
    }
}
