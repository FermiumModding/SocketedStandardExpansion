package socketedstandardexpansion;

import socketed.api.ISocketedAddon;
import socketedstandardexpansion.common.config.DefaultJsonConfig;
import socketedstandardexpansion.common.init.ModRegistry;

public class SocketedStandardExpansionAddon implements ISocketedAddon {

    @Override
    public String getModId() {
        return SocketedStandardExpansionCommon.MODID;
    }

    @Override
    public void registerTypes() {
        ModRegistry.init();
    }

    @Override
    public void registerDefaults() {
        DefaultJsonConfig.initializeBuiltinEntries();
    }
}
