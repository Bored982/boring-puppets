package org.bored.ppt;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.bored.ppt.ppts.Puppet;
import org.slf4j.Logger;

@Mod(PPTMod.MODID)
public class PPTMod {
    public static final String MODID = "ppt";
    public static final Logger Lgr = LogUtils.getLogger();


    public PPTMod() {
        IEventBus eb = FMLJavaModLoadingContext.get().getModEventBus();
        eb.addListener(this::initC);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void initC(final FMLCommonSetupEvent e) {Lgr.info("Client: Hello World!");}
    @SubscribeEvent public void initS(ServerStartingEvent e) {Lgr.info("Server: Hello World!");}
    @SubscribeEvent public void pickupItems(EntityItemPickupEvent e) {if(e.getEntity() instanceof Puppet p && p.s.ACCEPTSITEMS) {if(p.maxItemsReached()) e.setCanceled(true);} else if(e.getEntity() instanceof Puppet p && !p.s.ACCEPTSITEMS) e.setCanceled(true);}
}