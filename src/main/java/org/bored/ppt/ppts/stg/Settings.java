package org.bored.ppt.ppts.stg;

public class Settings {
    public boolean RESPAWN = true;
    public boolean ACCEPTSITEMS = false;
    public boolean AGGRESSIVE = false;
    public boolean FOLLOWING = false;
    public boolean POSSESSED = false;
    public boolean WANDERING = false;
    public boolean PUNISHES = false;
    public boolean DESTRUCTIVE = false;

    @Deprecated(forRemoval = false, since = "v0.0.2-unstable")
    public Settings(boolean RESPAWN, boolean ACCEPTSITEMS, boolean AGGRESSIVE, boolean FOLLOWING, boolean POSSESSED, boolean WANDERING, boolean PUNISHES, boolean DESTRUCTIVE) {
        this.RESPAWN = RESPAWN;
        this.ACCEPTSITEMS = ACCEPTSITEMS;
        this.AGGRESSIVE = AGGRESSIVE;
        this.FOLLOWING = FOLLOWING;
        this.POSSESSED = POSSESSED;
        this.WANDERING = WANDERING;
        this.PUNISHES = PUNISHES;
        this.DESTRUCTIVE = DESTRUCTIVE;
    }
    public Settings(Settings s) {
        RESPAWN = s.RESPAWN;
        ACCEPTSITEMS = s.ACCEPTSITEMS;
        AGGRESSIVE = s.AGGRESSIVE;
        FOLLOWING = s.FOLLOWING;
        POSSESSED = s.POSSESSED;
        WANDERING = s.WANDERING;
        PUNISHES = s.PUNISHES;
        DESTRUCTIVE = s.DESTRUCTIVE;
    }

    public Settings() {}
    public String stg() {return " - Accepts items: " + ACCEPTSITEMS + "\n - Respawns: " + RESPAWN + "\n - Aggressive: " + AGGRESSIVE + "\n - Following: " + FOLLOWING + "\n - Possessed: " + POSSESSED + "\n - Wandering: " + WANDERING + "\n - Punishes: " + PUNISHES + "\n - Destructive: " + DESTRUCTIVE;}
}
