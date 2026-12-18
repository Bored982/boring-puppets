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

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();

    private record Session(Puppet ppt) {}

    private static boolean inRange(ServerPlayer sp, Puppet ppt) {
        double max = sp.server.getPlayerList().getViewDistance() * 16.0;
        return sp.serverLevel() == ppt.serverLevel() && sp.distanceToSqr(ppt) <= max * max;
    }

    public static boolean start(ServerPlayer sp, Puppet ppt) {
        if (SESSIONS.containsKey(sp.getUUID())) return false;
        for (Session s : SESSIONS.values()) {if (s.ppt == ppt) return false;}
        if (!inRange(sp, ppt)) return false;

        SESSIONS.put(sp.getUUID(), new Session(ppt));
        ppt.setPossessor(sp.getUUID());
        ppt.setPossessed(true);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> CPossess.start(ppt));
        return true;
    }

    public static boolean stop(ServerPlayer owner) {
        Session s = SESSIONS.remove(owner.getUUID());
        if (s == null) return false;
        end(s);
        return true;
    }

    private static void end(Session s) {
        s.ppt.setPossessed(false);
        s.ppt.setPossessor(null);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> CPossess::stop);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SESSIONS.isEmpty()) return;

        Iterator<Map.Entry<UUID, Session>> it = SESSIONS.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Session> entry = it.next();
            Session s = entry.getValue();
            ServerPlayer owner = event.getServer().getPlayerList().getPlayer(entry.getKey());
            Puppet ppt = s.ppt;

            boolean valid = owner != null && !owner.isRemoved()
                    && !ppt.isRemoved() && !ppt.isDeadOrDying()
                    && inRange(owner, ppt);

            if (!valid) {
                end(s);
                it.remove();
            }
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {if(e.getEntity() instanceof ServerPlayer sp) stop(sp);}
}