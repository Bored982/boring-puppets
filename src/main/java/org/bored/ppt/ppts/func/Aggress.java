package org.bored.ppt.ppts.func;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.util.Utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Aggress {

    private static class State { UUID t;int ns;int us;boolean e;}

    private static final Map<UUID, State> s = new HashMap<>();

    public static boolean init(Puppet ppt) {
        if (ppt.p()) return false;
        ppt.s.AGGRESSIVE = true;
        return true;
    }

    public static boolean stop(Puppet ppt) {
        //boolean a = ppt.s.AGGRESSIVE;
        ppt.s.AGGRESSIVE = false;
        State st = s.remove(ppt.getUUID());
        if (st != null && st.e) free(ppt);
        return false;
    }

    private static LivingEntity find(Puppet ppt) {
        AABB box = ppt.getBoundingBox().inflate(20);
        LivingEntity b = null;
        double bd = 400;
        for (LivingEntity e : ppt.serverLevel().getEntitiesOfClass(LivingEntity.class, box, e -> t(ppt, e))) {
            double d = ppt.distanceToSqr(e);
            if (d <= bd && see(ppt, e)) {
                b = e;
                bd = d;
            }
        }
        return b;
    }

    private static LivingEntity c(Puppet ppt, State st) {
        if (st.t == null) return null;
        if (ppt.serverLevel().getEntity(st.t) instanceof LivingEntity t && t.isAlive()
                && ppt.distanceToSqr(t) <= 1024.0) {
            st.us = see(ppt, t) ? 0 : st.us + 1;
            if (st.us <= 60) return t;
        }
        st.t = null;
        return null;
    }

    private static void perTick(Puppet ppt, State st, int n) {
        LivingEntity t = c(ppt, st);
        if (t == null && n >= st.ns) {
            st.ns = n + 10;
            t = find(ppt);
            st.t = (t == null) ? null : t.getUUID();
            st.us = 0;
        }
        if (t == null) {
            if (st.e) {
                st.e = false;
                free(ppt);
            }
            return;
        }
        st.e = true;
        ppt.ai(true);
        Utils.Look l = Utils.at(ppt, t.getEyePosition(), 30.0f);
        double d = ppt.distanceToSqr(t);
        float fwd = (d > 6.25 && Math.abs(l.yl()) < 45.0F) ? 1.0F : 0.0F;
        ppt.inp(0.0F, fwd, fwd > 0.0F && (ppt.horizontalCollision || ppt.isInWater() || ppt.isInLava()), false, fwd > 0.0F && d > 36, l.y(), l.p());
        if(Math.abs(l.yl()) < 20.0F && Math.abs(l.pl()) < 30.0F && d <= 9.0 && ppt.getAttackStrengthScale(0.0F) >= 0.95F) ppt.rlc(t.getId(), null);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if(e.phase != TickEvent.Phase.END) return;
        MinecraftServer s = e.getServer();
        int n = s.getTickCount();
        for(ServerPlayer pl : s.getPlayerList().getPlayers()) {
            if(!(pl instanceof Puppet ppt)) continue;
            if(!ppt.s.AGGRESSIVE) {
                State old = Aggress.s.remove(ppt.getUUID());
                if (old != null && old.e) free(ppt);
                continue;
            }
            if(ppt.isRemoved() || ppt.isDeadOrDying() || ppt.p() || Punish.busy(ppt)) continue;
            perTick(ppt, Aggress.s.computeIfAbsent(ppt.getUUID(), k -> new State()), n);
        }
    }
    public static boolean busy(Puppet ppt) {State st = s.get(ppt.getUUID());return st != null && st.e;}
    private static void free(Puppet ppt) {if(!ppt.s.FOLLOWING && !Punish.busy(ppt)) ppt.ai(false);}
    private static boolean t(Puppet ppt, LivingEntity e) {return e != ppt && e.isAlive() && !e.isSpectator() && !(e instanceof Player pl && pl.isCreative());}
    private static boolean see(Puppet ppt, LivingEntity t) {
        if(!ppt.hasLineOfSight(t)) return false;
        return ppt.getViewVector(1.0F).normalize().dot(t.getEyePosition().subtract(ppt.getEyePosition()).normalize()) >= Math.cos(Math.toRadians(70 / 2.0));
    }
}
