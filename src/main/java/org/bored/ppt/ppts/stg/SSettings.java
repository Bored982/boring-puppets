package org.bored.ppt.ppts.stg;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.server.ServerStartingEvent;

public class SSettings {
    public static ServerLevel ow = null;
    public static Vec3 owsp = null;
    public static boolean pvp = false;
    public static boolean hc = false;
    public static boolean fa = false;
    public static int mp = -1;

    public static void init(ServerStartingEvent e) {
        ow = e.getServer().overworld();
        owsp = Vec3.atBottomCenterOf(ow.getSharedSpawnPos());
        pvp = e.getServer().isPvpAllowed();
        hc = e.getServer().isHardcore();
        mp = e.getServer().getMaxPlayers();
        fa = e.getServer().isFlightAllowed();
    }
}
