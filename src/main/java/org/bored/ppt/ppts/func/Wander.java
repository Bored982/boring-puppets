package org.bored.ppt.ppts.func;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.util.UMath;
import org.bored.ppt.util.Utils;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Wander {
    private static class State {
        final Puppet ppt;
        final Vec3 o;
        Vec3 o0;
        Vec3 d;
        int i;
        int wt;
        int sc;

        State(Puppet ppt, int now) {this.ppt = ppt;this.o = ppt.position();this.i = now + i(ppt);}
    }

    private static final Map<UUID, State> sm = new HashMap<>();

    public static boolean init(Puppet ppt) {
        if (ppt.s.POSSESSED) return false;
        ppt.s.WANDERING = true;
        return true;
    }

    public static boolean stop(Puppet ppt) {
        boolean was = ppt.s.WANDERING;
        ppt.s.WANDERING = false;
        if (sm.remove(ppt.getUUID()) != null) end(ppt);
        return was;
    }

    private static void loc(Puppet ppt, State st, int n) {
        RandomSource r = ppt.getRandom();
        double angle = r.nextDouble() * UMath.pi2;
        double d = 2.0 + r.nextDouble() * (ppt.s.WANDERRADIUS - 2.0);
        st.d = new Vec3(st.o.x + Math.cos(angle)*d, ppt.getY(), st.o.z + Math.sin(angle)*d);
        st.o0 = ppt.position();
        st.wt = n + 100;
        st.sc = n + 20;
    }

    private static void wdone(Puppet ppt, State st, int n) {
        st.d = null;st.i = n + i(ppt);
        ppt.inp(0.0F, 0.0F, false, false, false, ppt.getYRot(), ppt.getXRot());
    }

    private static boolean g(Puppet ppt, float yawDeg) {
        double r = Math.toRadians(yawDeg);
        ServerLevel l = ppt.serverLevel();
        BlockPos t = BlockPos.containing(ppt.getX() - Math.sin(r), ppt.getY(), ppt.getZ() + Math.cos(r));
        for (int i = 0; i <= 3; i++) {BlockPos p = t.below(i);if (!l.getBlockState(p).getCollisionShape(l, p).isEmpty()) return true;}
        return false;
    }

    private static void perTick(Puppet ppt, State st, int n) {
        ppt.ai(true);
        if (st.d == null) {
            ppt.inp(0.0F, 0.0F, false, false, false, ppt.getYRot(), ppt.getXRot());
            if (n >= st.i) loc(ppt, st, n);return;
        }

        boolean s = false;
        if(n >= st.sc) {
            s = ppt.position().distanceToSqr(st.o0) < 0.09;
            st.o0 = ppt.position();st.sc = n + 20;
        }

        if(UMath.dt(st.d.x - ppt.getX(), st.d.z - ppt.getZ()) < 1.0 || n > st.wt || s) {wdone(ppt, st, n);return;}

        Utils.Look l = Utils.at(ppt, new Vec3(st.d.x, ppt.getEyeY(), st.d.z), 20.0f);
        float fwd = Math.abs(l.yl()) < 30.0F ? 1.0F : 0.0F;

        if(fwd > 0.0F && !g(ppt, l.y())) {wdone(ppt, st, n);return;}
        ppt.inp(0.0F, fwd, fwd > 0.0F && (ppt.horizontalCollision || ppt.isInWater() || ppt.isInLava()), false, false, l.y(), l.p());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;

        int n = e.getServer().getTickCount();
        for(ServerPlayer pl : e.getServer().getPlayerList().getPlayers()) {
            if(!(pl instanceof Puppet ppt)) continue;

            if(!ppt.s.WANDERING) {if (!sm.isEmpty() && sm.remove(ppt.getUUID()) != null) continue; end(ppt);}
            if(ppt.isRemoved() || ppt.isDeadOrDying() || ppt.s.POSSESSED || ppt.s.FOLLOWING || Punish.busy(ppt) || Aggress.busy(ppt)) continue;

            State st = sm.get(ppt.getUUID());
            if(st == null || st.ppt != ppt) {st = new State(ppt, n);sm.put(ppt.getUUID(), st);}
            perTick(ppt, st, n);
        }
    }
    private static void end(Puppet ppt) {if (!ppt.s.FOLLOWING && !Punish.busy(ppt) && !Aggress.busy(ppt)) ppt.ai(false);}
    private static int i(Puppet ppt) {return 40 + ppt.getRandom().nextInt(81);}
}