package org.bored.ppt.ppts.func;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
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
public class Follow {
    private static final Map<UUID, UUID> sMap = new HashMap<>();

    public static boolean init(ServerPlayer sp, Puppet ppt) {
        if (ppt.p()) return false;
        sMap.put(ppt.getUUID(), sp.getUUID());
        ppt.s.FOLLOWING = true;ppt.ai(true);return true;
    }

    private static void end(Puppet ppt) {ppt.s.FOLLOWING = false;ppt.ai(false);}

    private static void perTick(ServerPlayer sp, Puppet ppt) {
        Utils.Look l = Utils.at(ppt, sp.getEyePosition(), 30.0F);

        if (sp.serverLevel() != ppt.serverLevel() || l.h() > 64.0) {ppt.inp(0.0F, 0.0F, false, false, false, ppt.getYRot(), ppt.getXRot());return;}

        float f = (l.h() > 3.0 && Math.abs(l.yl()) < 45.0F) ? 1.0F : 0.0F;
        ppt.inp(0.0F, f, f > 0.0F && (ppt.horizontalCollision || ppt.isInWater() || ppt.isInLava()), false, f > 0.0F && l.h() > 10.0, l.y(), l.p());
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || sMap.isEmpty()) return;

        var p = e.getServer().getPlayerList();
        Iterator<Map.Entry<UUID, UUID>> it = sMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, UUID> me = it.next();
            ServerPlayer sp = p.getPlayer(me.getKey());
            ServerPlayer o = p.getPlayer(me.getValue());

            if (!(sp instanceof Puppet ppt)) {it.remove();continue;}
            if (ppt.isRemoved() || ppt.isDeadOrDying() || o == null || o.isRemoved()) {end(ppt);it.remove();continue;}
            if (ppt.p() || Punish.isEngaged(ppt)) continue;
            perTick(o, ppt);
        }
    }
    public static boolean stop(Puppet ppt) {if (sMap.remove(ppt.getUUID()) != null) {end(ppt);return true;}return false;}
}