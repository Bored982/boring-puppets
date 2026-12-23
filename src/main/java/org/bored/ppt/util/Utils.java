package org.bored.ppt.util;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.ppts.func.Aggress;
import org.bored.ppt.ppts.func.Punish;

public class Utils {
    public record Look(float y, float p, float yl, float pl, double h) {}

    public static Look at(Puppet ppt, Vec3 point, float maxTurn) {
        Vec3 d = point.subtract(ppt.getEyePosition());
        double h = Math.sqrt(d.x * d.x + d.z * d.z);

        float ty = (float) Math.toDegrees(Math.atan2(-d.x, d.z));
        float tp = Mth.clamp((float) -Math.toDegrees(Math.atan2(d.y, Math.max(h, 0.01))), -90.0F, 90.0F);

        float y = ppt.getYRot() + Mth.clamp(Mth.wrapDegrees(ty - ppt.getYRot()), -maxTurn, maxTurn);
        float p = ppt.getXRot() + Mth.clamp(tp - ppt.getXRot(), -maxTurn, maxTurn);

        return new Look(y, p, Mth.wrapDegrees(ty - y), tp - p, h);
    }
    public static boolean funcs(Puppet p) {
        return p.p() || Punish.busy(p) || Aggress.busy(p);
    }
}
