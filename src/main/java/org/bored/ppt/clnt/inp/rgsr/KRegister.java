package org.bored.ppt.clnt.inp.rgsr;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.clnt.inp.Keys;
import org.bored.ppt.gui.Menu;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class KRegister {
    private static final Minecraft mc = Minecraft.getInstance();
    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null) return;
        while(Keys.km.get("Menu").consumeClick() && mc.screen == null) Menu.init1();
    }
}
