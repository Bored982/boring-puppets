package org.bored.ppt.clnt;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CPossess {
    private static final Minecraft mc = Minecraft.getInstance();
    private static boolean lcd = false;
    private static boolean rcd = false;
    private static float[] bl;
    private static float[] bs;

    private static volatile Puppet ppt;

    public static void start(Puppet p) {
        mc.execute(() -> {
            LocalPlayer me = mc.player;
            if (me != null) bl = new float[]{me.getYRot(), me.getXRot(), me.yHeadRot, me.yBodyRot};
            ppt = p;
        });
    }

    private static void sync(float partial) {
        LocalPlayer player = mc.player;
        Entity cam = mc.getCameraEntity();
        if (ppt == null || player == null || cam == null || cam == player) return;

        float yaw = player.getViewYRot(partial);
        float pitch = player.getViewXRot(partial);

        cam.setYRot(yaw);
        cam.yRotO = yaw;
        cam.setXRot(pitch);
        cam.xRotO = pitch;
        if (cam instanceof LivingEntity living) {
            living.setYHeadRot(yaw);
            living.yHeadRotO = yaw;
        }
    }

    private static void cam() {
        if(ppt == null || mc.level == null) return;
        Entity target = mc.level.getEntity(ppt.getId());
        if(target != null && mc.getCameraEntity() != target) mc.setCameraEntity(target);
    }

    private static void pop() {
        if(ppt == null || !(mc.getCameraEntity() instanceof Player pl) || pl == mc.player) return;
        for(ItemStack s : pl.getInventory().items) s.setPopTime(0);
        for(ItemStack s : pl.getInventory().offhand) s.setPopTime(0);
    }

    @SubscribeEvent
    public static void move(MovementInputUpdateEvent e) {
        LocalPlayer p = mc.player;
        if(CPossess.ppt == null || p == null) return;

        Input in = e.getInput();

        CPossess.ppt.inp(in.leftImpulse, in.forwardImpulse, in.jumping, in.shiftKeyDown, (mc.options.keySprint.isDown() && in.forwardImpulse > 0.8F), p.getYRot(), p.getXRot());

        in.leftImpulse = 0;
        in.forwardImpulse = 0;
        in.up = false;
        in.down = false;
        in.left = false;
        in.right = false;
        in.jumping = false;
        in.shiftKeyDown = false;
    }

    @SubscribeEvent
    public static void interact(InputEvent.InteractionKeyMappingTriggered e) {
        if (ppt == null || mc.player == null) return;

        e.setCanceled(true);
        e.setSwingHand(false);

        HitResult h = mc.hitResult;
        Integer eid = (h instanceof EntityHitResult eh) ? eh.getEntity().getId() : null;
        BlockHitResult bh = (h instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) ? bhr : null;

        if (e.isAttack()) {
            if (!lcd) {
                lcd = true;
                ppt.rlc(eid, bh);
            }
        } else if (e.isUseItem()) {
            if (!rcd) {
                rcd = true;
                ppt.rrc(eid, bh);
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if(e.phase != TickEvent.Phase.START) return;
        pop();
        cam();
        sync(1.0F);

        if(ppt == null || mc.player == null) return;

        if(mc.options.keyAttack.isDown() && mc.screen == null) {
            HitResult h = mc.hitResult;
            BlockHitResult blockHit = (h instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK) ? bh : null;
            ppt.umt(blockHit);}
        else if(lcd) {lcd = false;ppt.sm();}

        if(!(mc.options.keyUse.isDown() && mc.screen == null) && rcd) {rcd = false;ppt.su();}
    }

    @SubscribeEvent
    public static void rpreb(RenderPlayerEvent.Pre e) {
        LocalPlayer p = mc.player;
        float[] l = bl;if (ppt == null || l == null || p == null || e.getEntity() != p) return;
        bs = new float[]{p.getYRot(), p.yRotO, p.getXRot(), p.xRotO, p.yHeadRot, p.yHeadRotO, p.yBodyRot, p.yBodyRotO};

        p.setYRot(l[0]);
        p.yRotO = l[0];
        p.setXRot(l[1]);
        p.xRotO = l[1];
        p.yHeadRot = l[2];
        p.yHeadRotO = l[2];
        p.yBodyRot = l[3];
        p.yBodyRotO = l[3];
    }

    @SubscribeEvent
    public static void rpostb(RenderPlayerEvent.Post e) {
        LocalPlayer p = mc.player;
        float[] s = bs; if (s == null || p == null || e.getEntity() != p) return;

        p.setYRot(s[0]);
        p.yRotO = s[1];
        p.setXRot(s[2]);
        p.xRotO = s[3];
        p.yHeadRot = s[4];
        p.yHeadRotO = s[5];
        p.yBodyRot = s[6];
        p.yBodyRotO = s[7];
        bs = null;
    }
    public static void stop() {mc.execute(() -> {ppt = null;if(mc.player != null) mc.setCameraEntity(mc.player);});}
    @SubscribeEvent public static void perTick(TickEvent.RenderTickEvent e) {if(e.phase == TickEvent.Phase.START) {pop();sync(e.renderTickTime);}}
    @SubscribeEvent public static void rHands(RenderHandEvent e) {if(ppt != null) e.setCanceled(true);}
}