package spidermod;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import spidermod.common.ModInfo;

@Mod(modid = ModInfo.MOD_ID, name = ModInfo.MOD_NAME, version = ModInfo.MOD_VERSION, clientSideOnly = true)
public class SpiderSlimeMod {
    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        if (event.getSide().isClient()) {
            spidermod.client.SpiderSlimeClient.preInit(event.getModConfigurationDirectory().toPath());
        }
    }
}
