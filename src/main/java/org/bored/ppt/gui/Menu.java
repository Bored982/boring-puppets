package org.bored.ppt.gui;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.ppts.stg.PSettings;

import java.util.HashMap;
import java.util.Map;

public class Menu {
    // TODO: make an early test version for v0.0.2-unstable and then finish it for v0.0.3-unstable
    private static final Map<Puppet, PSettings> m = new HashMap<>();
    private static boolean on = false;
    public static boolean init() {return false;}

    public static boolean register() {return false;}

    private static void perTick() {
        //TODO: perTick() stuff here
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        //TODO: tick() stuff here
    }
    private static boolean end() {/*disable stuff here*/return false;}
    public static void stop() {/*cleanup stuff here*/}
    public static void on(boolean on) {Menu.on = on;}
    public static boolean on() {return on;}
}
