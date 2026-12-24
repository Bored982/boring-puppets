package org.bored.ppt.ppts.stg;

import net.minecraft.world.phys.Vec3;

public class PSettings {
    public Vec3 RESPAWNPOS = SSettings.owsp;
    public boolean RESPAWN = true;
    public boolean ACCEPTSITEMS = false;
    public boolean AGGRESSIVE = false;
    public boolean FOLLOWING = false;
    public boolean POSSESSED = false;
    public boolean WANDERING = false;
    public boolean PUNISHES = false;
    public boolean DESTRUCTIVE = false;
    public double WANDERRADIUS = 8.0;
    public int RESPAWNTIME = 20;

    @Deprecated(since = "v0.0.2-unstable")
    public PSettings(boolean RESPAWN, boolean ACCEPTSITEMS, boolean AGGRESSIVE, boolean FOLLOWING, boolean POSSESSED, boolean WANDERING, boolean PUNISHES, boolean DESTRUCTIVE, double WANDERRADIUS, int RESPAWNTIME, Vec3 RESPAWNPOS) {
        this.RESPAWN = RESPAWN;
        this.ACCEPTSITEMS = ACCEPTSITEMS;
        this.AGGRESSIVE = AGGRESSIVE;
        this.FOLLOWING = FOLLOWING;
        this.POSSESSED = POSSESSED;
        this.WANDERING = WANDERING;
        this.PUNISHES = PUNISHES;
        this.DESTRUCTIVE = DESTRUCTIVE;
        this.WANDERRADIUS = WANDERRADIUS;
        this.RESPAWNTIME = RESPAWNTIME;
        this.RESPAWNPOS = RESPAWNPOS;
    }

    public PSettings(PSettings s) {
        RESPAWN = s.RESPAWN;
        ACCEPTSITEMS = s.ACCEPTSITEMS;
        AGGRESSIVE = s.AGGRESSIVE;
        FOLLOWING = s.FOLLOWING;
        POSSESSED = s.POSSESSED;
        WANDERING = s.WANDERING;
        PUNISHES = s.PUNISHES;
        DESTRUCTIVE = s.DESTRUCTIVE;
        WANDERRADIUS = s.WANDERRADIUS;
        RESPAWNTIME = s.RESPAWNTIME;
        RESPAWNPOS = s.RESPAWNPOS;
    }

    public PSettings() {}
    public String stg() {return " - Accepts items: " + ACCEPTSITEMS + "\n - Respawns: " + RESPAWN + "\n - Aggressive: " + AGGRESSIVE + "\n - Following: " + FOLLOWING + "\n - Possessed: " + POSSESSED + "\n - Wandering: " + WANDERING + "\n - Punishes: " + PUNISHES + "\n - Destructive: " + DESTRUCTIVE + "\n\n - Respawn Time: " + RESPAWNTIME + "\n\n - Respawn Position: " + Math.round(RESPAWNPOS.x()*100)/100 + ", " + Math.round(RESPAWNPOS.y()*100)/100 + ", " + Math.round(RESPAWNPOS.z()*100)/100 + "\n -Wander Radius: " + WANDERRADIUS;}
}
