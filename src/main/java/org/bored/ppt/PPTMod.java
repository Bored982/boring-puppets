package org.bored.ppt;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PPTMod.MODID)
public class PPTMod {
    private static final String v = "v0.0.2-unstable";
    public static final String MODID = "ppt";
    public static final Logger Lgr = LogUtils.getLogger();

    public PPTMod() {
        IEventBus eb = FMLJavaModLoadingContext.get().getModEventBus();
        eb.addListener(this::initC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void initC(final FMLCommonSetupEvent e) {Lgr.info("Boring Puppets " + v + " Client: Hello World!");}
    //@SubscribeEvent public void initS(ServerStartingEvent e) {Lgr.info("Boring Puppets " + v + " Server: Hello World!");} asdfghjkl
}