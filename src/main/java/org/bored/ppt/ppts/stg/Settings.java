package org.bored.ppt.ppts.stg;

public class Settings {
    public boolean RESPAWN = true;
    public boolean ACCEPTSITEMS = false;
    public boolean AGGRESSIVE = false;
    public boolean WALKING = false;
    public boolean POSSESSED = false;
    public boolean WANDERING = false;
    public boolean PUNISHES = false;
    public boolean DESTRUCTIVE = false;

    public Settings(boolean RESPAWN, boolean ACCEPTSITEMS, boolean AGGRESSIVE, boolean WALKING, boolean POSSESSED, boolean WANDERING, boolean PUNISHES, boolean DESTRUCTIVE) {
        this.RESPAWN = RESPAWN;
        this.ACCEPTSITEMS = ACCEPTSITEMS;
        this.AGGRESSIVE = AGGRESSIVE;
        this.WALKING = WALKING;
        this.POSSESSED = POSSESSED;
        this.WANDERING = WANDERING;
        this.PUNISHES = PUNISHES;
        this.DESTRUCTIVE = DESTRUCTIVE;
    }
    public Settings(Settings s) {
        RESPAWN = s.RESPAWN;
        ACCEPTSITEMS = s.ACCEPTSITEMS;
        AGGRESSIVE = s.AGGRESSIVE;
        WALKING = s.WALKING;
        POSSESSED = s.POSSESSED;
        WANDERING = s.WANDERING;
        PUNISHES = s.PUNISHES;
        DESTRUCTIVE = s.DESTRUCTIVE;
    }

    public Settings() {}
    public String stg() {return " - Accepts items: " + ACCEPTSITEMS + "\n - Respawns: " + RESPAWN + "\n - Aggressive: " + AGGRESSIVE + "\n - Walking: " + WALKING + "\n - Possessed: " + POSSESSED + "\n - Wandering: " + WANDERING + "\n - Punishes: " + PUNISHES + "\n - Destructive: " + DESTRUCTIVE;}
}
