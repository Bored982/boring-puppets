package org.bored.ppt.ppts.stg.misc;

import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class AcceptsItems {
    public static void perTick(Puppet p) {
        NonNullList<ItemStack> oh = p.getInventory().offhand;
        NonNullList<ItemStack> is = p.getInventory().items;
        int s = p.getInventory().selected;
        if(!p.s.ACCEPTSITEMS) {
            for(int i = 0; i < is.size(); i++) {
                ItemStack st = is.get(i);
                if (st.isEmpty()) continue;
                p.drop(st, true, false);
                is.set(i, ItemStack.EMPTY);
            }
            if(!oh.get(0).isEmpty()) {p.drop(oh.get(0), true, false);oh.set(0, ItemStack.EMPTY);}}
        else {
            for(int i = 0; i < is.size(); i++) {
                ItemStack im = is.get(i);
                if(im.isEmpty() || i == s) continue;
                if(is.get(s).isEmpty()) is.set(s, im);
                else if (oh.get(0).isEmpty()) oh.set(0, im);
                else p.drop(im, true, false);
                is.set(i, ItemStack.EMPTY);
            }
        }
    }
    public static int carrying(Puppet p) {
        Inventory inv = p.getInventory();int n = 0;
        for(ItemStack s : inv.items) if (!s.isEmpty()) n++;
        for(ItemStack s : inv.offhand) if (!s.isEmpty()) n++;
        return n;
    }
    @SubscribeEvent public static void onPickup(EntityItemPickupEvent e) {if(e.getEntity() instanceof Puppet p && (!p.s.ACCEPTSITEMS || carrying(p) >= 2)) {e.setCanceled(true);}}
}