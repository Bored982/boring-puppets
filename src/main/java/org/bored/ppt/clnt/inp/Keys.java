package org.bored.ppt.clnt.inp;

import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;
import java.util.Map;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class Keys {
    public static final Map<String, KeyMapping> km = new HashMap<>();
    public static void r(String t, String p, int k, String c) {km.put(t, new KeyMapping(p,k,c));}
    public static void init() {r("Menu", "key.ppt.menu", GLFW.GLFW_KEY_0, "key.categories.ppt");}
    @SubscribeEvent public static void k(RegisterKeyMappingsEvent e) {for(KeyMapping k : Keys.km.values()) {e.register(k);}}
}
