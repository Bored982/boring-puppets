package org.bored.ppt.ppts.func;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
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
    private record Target(UUID attacker, int expireTick) {}

    private static final Map<UUID, Target> t = new HashMap<>();

    public static boolean init(Puppet ppt) {
        if (ppt.s.POSSESSED) return false;
        ppt.s.PUNISHES = true;
        return true;
    }

    public static boolean stop(Puppet ppt) {
        //boolean p = ppt.s.PUNISHES;
        ppt.s.PUNISHES = false;
        if (t.remove(ppt.getUUID()) != null) end(ppt);
        return false;
    }

    private static void perTick(Puppet ppt, LivingEntity t) {
        ppt.ai(true); Utils.Look l = Utils.at(ppt, t.getEyePosition(), 45.0F);
        ppt.inp(0.0F, 0.0F, false, false, false, l.y(), l.p());
        if (Math.abs(l.yl()) < 20.0f && Math.abs(l.pl()) < 30.0f && ppt.distanceToSqr(t) <= 9 && ppt.getAttackStrengthScale(0.0f) >= 0.95f) ppt.rlc(t.getId(), null);
    }

    @SubscribeEvent
    public static void h(LivingHurtEvent e) {
        if (!(e.getEntity() instanceof Puppet ppt) || !ppt.s.PUNISHES || ppt.s.POSSESSED) return;
        if (!(e.getSource().getEntity() instanceof LivingEntity le) || le == ppt) return;

        t.put(ppt.getUUID(), new Target(le.getUUID(), ppt.server.getTickCount() + 300));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || t.isEmpty()) return;

        //var p = e.getServer().getPlayerList();
        Iterator<Map.Entry<UUID, Target>> it = t.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Target> ey = it.next();
            if (!(e.getServer().getPlayerList().getPlayer(ey.getKey()) instanceof Puppet ppt)) {it.remove();continue;}

            Entity ae = ppt.serverLevel().getEntity(ey.getValue().attacker());
            if (ppt.isRemoved() || ppt.isDeadOrDying() || !ppt.s.PUNISHES || ppt.s.POSSESSED || e.getServer().getTickCount() > ey.getValue().expireTick()|| !(ae instanceof LivingEntity le)|| !le.isAlive()|| ppt.distanceToSqr(le) > 576) {it.remove();end(ppt);continue;}
            perTick(ppt, le);
        }
    }
    public static boolean busy(Puppet ppt) {return t.containsKey(ppt.getUUID());}
    private static void end(Puppet ppt) {if(!ppt.s.FOLLOWING && !Aggress.busy(ppt)) ppt.ai(false);}
}