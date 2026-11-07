package socketedstandardexpansion;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import socketedstandardexpansion.common.config.DefaultJsonConfig;
import socketedstandardexpansion.common.init.ModRegistry;

@Mod(
        modid = SocketedStandardExpansion.MODID,
        name = SocketedStandardExpansion.MODNAME,
        version = SocketedStandardExpansion.VERSION,
        dependencies = "required-after:fermiumbooter;required-after:socketed"
)
public class SocketedStandardExpansion {
    public static final String MODID = "socketedstandardexpansion";
    public static final String MODNAME = "SocketedStandardExpansion";
    public static final String VERSION = "1.0.0";
    public static Logger LOGGER = LogManager.getLogger();

    @Mod.Instance(MODID)
    public static SocketedStandardExpansion instance;

    @Mod.EventHandler
    public static void preInit(FMLPreInitializationEvent event) {

    }

    @Mod.EventHandler
    public static void init(FMLInitializationEvent event) {
        ModRegistry.init();
        DefaultJsonConfig.initializeBuiltinEntries();
    }

    @Mod.EventHandler
    public static void postInit(FMLPostInitializationEvent event) {

    }
}