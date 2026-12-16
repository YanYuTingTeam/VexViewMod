package lk.vexview;

import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = "vexview", name = "VexView", useMetadata = true, clientSideOnly = true,
        acceptedMinecraftVersions = "[1.8.9],[1.12.2]", acceptableRemoteVersions = "*")
public final class UniversalMod {
    private boolean mc189;

    @Mod.EventHandler
    public void preload(FMLPreInitializationEvent event) {
        String version = Loader.instance().getMinecraftModContainer().getVersion();
        event.getModLog().info("VexView {}: Minecraft {}", event.getModMetadata().version, version);
        mc189 = "1.8.9".equals(version);
        if (mc189) {
            VexView.s11 = new VexView();
            VexView.s11.preload(event);
        } else if ("1.12.2".equals(version)) {
            lk.vexview.mc1122.VexView.s11 = new lk.vexview.mc1122.VexView();
            lk.vexview.mc1122.VexView.s11.preload(event);
        } else {
            throw new IllegalStateException("Unsupported Minecraft version: " + version);
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        if (mc189) VexView.s11.init(event);
        else lk.vexview.mc1122.VexView.s11.init(event);
    }
}
