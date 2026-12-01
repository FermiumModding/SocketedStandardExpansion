package socketedstandardexpansion.forge;

import net.minecraftforge.fml.common.Mod;
import socketedstandardexpansion.SocketedStandardExpansionCommon;

@Mod(
        modid = SocketedStandardExpansionCommon.MODID,
        name = SocketedStandardExpansionCommon.MODNAME,
        version = SocketedStandardExpansionCommon.VERSION,
        dependencies = "required-after:fermiumbooter;required-after:socketed"
)
public class SocketedStandardExpansionForge {

    @Mod.Instance(SocketedStandardExpansionCommon.MODID)
    public static SocketedStandardExpansionForge instance;
}
