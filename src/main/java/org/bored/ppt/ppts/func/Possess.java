package org.bored.ppt.ppts.func;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.clnt.CPossess;
import org.bored.ppt.ppts.Puppet;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Possess {
    private static final Map<UUID, Session> sMap = new HashMap<>();

    private record Session(Puppet ppt) {}

    private static boolean range(ServerPlayer sp, Puppet ppt) {
        double max = sp.server.getPlayerList().getViewDistance() * 16.0;
        return sp.serverLevel() == ppt.serverLevel() && sp.distanceToSqr(ppt) <= max * max;
    }

    public static boolean init(ServerPlayer sp, Puppet ppt) {
        if (sMap.containsKey(sp.getUUID())) return false;
        for (Session s : sMap.values()) {if (s.ppt == ppt) return false;}
        if (!range(sp, ppt)) return false;

        sMap.put(sp.getUUID(), new Session(ppt));
        //ppt.setPossessor(sp.getUUID());
        ppt.possessed(true);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CPossess.start(ppt));return true;
    }

    public static boolean stop(ServerPlayer o) {
        Session s = sMap.remove(o.getUUID());
        if (s == null) return false;
        end(s); return true;
    }

    private static void end(Session s) {
        s.ppt.possessed(false);
        //s.ppt.setPossessor(null);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> CPossess::stop);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || sMap.isEmpty()) return;

        Iterator<Map.Entry<UUID, Session>> it = sMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Session> e = it.next();
            Session s = e.getValue();
            ServerPlayer sp = event.getServer().getPlayerList().getPlayer(e.getKey());
            Puppet ppt = s.ppt;
            //boolean valid = sp != null && !sp.isRemoved() && !ppt.isRemoved() && !ppt.isDeadOrDying() && range(sp, ppt);
            if (!(sp != null && !sp.isRemoved() && !ppt.isRemoved() && !ppt.isDeadOrDying() && range(sp, ppt))) {end(s);it.remove();}
        }
    }

    @SubscribeEvent public static void leave(PlayerEvent.PlayerLoggedOutEvent e) {if(e.getEntity() instanceof ServerPlayer sp) stop(sp);}
}