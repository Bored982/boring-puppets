package org.bored.ppt.ppts.func;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.util.Utils;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Punish {
    private static final Map<UUID, Target> t = new HashMap<>();

    private record Target(UUID attacker, int expireTick) {}

    public static boolean init(Puppet ppt) {
        if (ppt.p()) return false;
        ppt.s.PUNISHES = true;
        return true;
    }

    public static boolean stop(Puppet ppt) {
        boolean p = ppt.s.PUNISHES;
        ppt.s.PUNISHES = false;
        if (t.remove(ppt.getUUID()) != null) release(ppt);
        return p;
    }

    public static boolean isEngaged(Puppet ppt) {
        return t.containsKey(ppt.getUUID());
    }

    private static void release(Puppet ppt) {
        if (!ppt.s.FOLLOWING) ppt.ai(false);
    }

    @SubscribeEvent
    public static void h(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Puppet ppt) || !ppt.s.PUNISHES || ppt.p()) return;
        if (!(e.getSource().getEntity() instanceof LivingEntity a) || a == ppt) return;

        t.put(ppt.getUUID(), new Target(a.getUUID(), ppt.server.getTickCount() + 300));
    }

    private static void perTick(Puppet ppt, LivingEntity t) {
        ppt.ai(true);

        Utils.Look l = Utils.at(ppt, t.getEyePosition(), 45.0F);
        ppt.inp(0.0F, 0.0F, false, false, false, l.y(), l.p());

        if (Math.abs(l.yl()) < 20.0f && Math.abs(l.pl()) < 30.0f && ppt.distanceToSqr(t) <= 9 && ppt.getAttackStrengthScale(0.0f) >= 0.95f) ppt.rlc(t.getId(), null);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || t.isEmpty()) return;

        var p = e.getServer().getPlayerList();
        Iterator<Map.Entry<UUID, Target>> it = t.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Target> ey = it.next();
            if (!(p.getPlayer(ey.getKey()) instanceof Puppet ppt)) {it.remove();continue;}

            Entity ae = ppt.serverLevel().getEntity(ey.getValue().attacker());

            if (ppt.isRemoved() || ppt.isDeadOrDying() || !ppt.s.PUNISHES || ppt.p() || e.getServer().getTickCount() > ey.getValue().expireTick()|| !(ae instanceof LivingEntity le)|| !le.isAlive()|| ppt.distanceToSqr(le) > 576) {
                it.remove();
                release(ppt);
                continue;
            }

            perTick(ppt, le);
        }
    }
}