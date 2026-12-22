package org.bored.ppt.ppts.func;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Aggressor {
    public static boolean init(ServerPlayer sp, Puppet ppt) {
        if (ppt.p()) return false;
        // TODO: insert init stuff here
        ppt.s.AGGRESSIVE = true;ppt.ai(true);return true;
    }

    private static void end(Puppet ppt) {/*disable stuff here*/}

    private static void perTick(ServerPlayer sp, Puppet ppt) {
        //TODO: perTick() stuff here
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        //TODO: tick() stuff here
    }
    public static boolean stop(Puppet ppt)  {/*cleanup stuff here*/return false;}
}
