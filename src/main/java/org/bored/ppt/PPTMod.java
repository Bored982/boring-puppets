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
    public static final Logger LOGGER = LogUtils.getLogger();

    public PPTMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {LOGGER.info("Client: Hello World!");}
    @SubscribeEvent public void onServerStarting(ServerStartingEvent event) {LOGGER.info("Server: Hello World!");}
    @SubscribeEvent public void onItemPickup(EntityItemPickupEvent e) {if(e.getEntity() instanceof Puppet p && p.ACCEPT_ITEMS) {if(p.maxItemsReached()) e.setCanceled(true);} else if(e.getEntity() instanceof Puppet p && !p.ACCEPT_ITEMS) e.setCanceled(true);}
}