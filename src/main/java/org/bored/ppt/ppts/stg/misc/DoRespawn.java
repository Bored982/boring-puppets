package org.bored.ppt.ppts.stg.misc;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec2;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.ppts.stg.SSettings;
import org.bored.ppt.ppts.stg.PSettings;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class DoRespawn {
    private static final List<Pending> PENDING = new ArrayList<>();

    private record Pending(String n, PSettings s, int rt) {}
    /** Call once when a puppet is destroyed. It comes back after RESPAWNTIME server ticks. */
    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || PENDING.isEmpty()) return;

        MinecraftServer server = event.getServer();
        Iterator<Pending> it = PENDING.iterator();
        while (it.hasNext()) {
            Pending pg = it.next();
            if (server.getTickCount() < pg.rt()) continue;
            it.remove();

            ServerLevel overworld = server.overworld();
            if (Puppet.create(server, overworld, pg.n(), pg.s().RESPAWNPOS, new Vec2(0.0F, 0.0F), pg.s()) == null) PPTMod.Lgr.warn("Could not respawn puppet {} (name already in use?)", pg.n());
        }
    }

    @Deprecated(since = "v0.0.1-unstable")
    public static void perTick(Puppet p) {
        if(!p.s.RESPAWN) return;
        MinecraftServer serv = p.server;
        // i was whipping up pure shit in intellij
        if(Puppet.create(serv, serv.overworld(), p.n(), SSettings.owsp, new Vec2(0.0f, 0.0f), p.s) == null) {PPTMod.Lgr.info("this is not good i think this is the end");PPTMod.Lgr.info("yeah i think this is the end bro i think were dead");}
    }
    public static void schedule(Puppet p) {PENDING.add(new Pending(p.n(), new PSettings(p.s), p.server.getTickCount() + Math.max(1, p.s.RESPAWNTIME)));}
}
