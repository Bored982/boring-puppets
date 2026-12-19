package org.bored.ppt.ppts.func;

import net.minecraft.server.level.ServerPlayer;
import org.bored.ppt.ppts.Puppet;

public class Walk {
    public boolean w = false;
    public static boolean init(ServerPlayer sp, Puppet ppt) {
        return true;
    }
    public static boolean tick(ServerPlayer sp, Puppet ppt) {
        return true;
    }
    public static boolean end(ServerPlayer sp, Puppet ppt) {
        return true;
    }
}
