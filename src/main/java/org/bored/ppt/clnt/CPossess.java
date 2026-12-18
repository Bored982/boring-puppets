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
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class CPossess {
    private static boolean wasAttackDown = false;
    private static boolean wasUseDown = false;
    private static float[] bl;
    private static float[] bs;

    private static volatile Puppet puppet;

    public static void start(Puppet p) {
        Minecraft mc = Minecraft.getInstance();
        mc.execute(() -> {
            LocalPlayer me = mc.player;
            if (me != null) bl = new float[]{me.getYRot(), me.getXRot(), me.yHeadRot, me.yBodyRot};
            puppet = p;
        });
    }
    public static void stop() {Minecraft mc = Minecraft.getInstance();mc.execute(() -> {puppet = null;if (mc.player != null) mc.setCameraEntity(mc.player);});}

    private static void syncCam(float partial) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        Entity cam = mc.getCameraEntity();
        if (puppet == null || player == null || cam == null || cam == player) return;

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

    private static void ensureCamera() {
        Minecraft mc = Minecraft.getInstance();
        Puppet p = puppet;
        if (p == null || mc.level == null) return;
        Entity target = mc.level.getEntity(p.getId());
        if (target != null && mc.getCameraEntity() != target) mc.setCameraEntity(target);
    }

    private static void pop() {
        Minecraft mc = Minecraft.getInstance();
        if (puppet == null || !(mc.getCameraEntity() instanceof Player pl) || pl == mc.player) return;
        for (ItemStack s : pl.getInventory().items) s.setPopTime(0);
        for (ItemStack s : pl.getInventory().offhand) s.setPopTime(0);
    }

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent e) {
        Puppet ppt = puppet;
        LocalPlayer p = Minecraft.getInstance().player;
        if (ppt == null || p == null) return;

        Input in = e.getInput();

        ppt.setInput(in.leftImpulse, in.forwardImpulse, in.jumping, in.shiftKeyDown, (Minecraft.getInstance().options.keySprint.isDown() && in.forwardImpulse > 0.8F), p.getYRot(), p.getXRot());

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
    public static void onInteract(InputEvent.InteractionKeyMappingTriggered e) {
        Puppet p = puppet;
        Minecraft mc = Minecraft.getInstance();
        if (p == null || mc.player == null) return;

        e.setCanceled(true);
        e.setSwingHand(false);

        HitResult h = mc.hitResult;
        Integer entityId = (h instanceof EntityHitResult eh) ? eh.getEntity().getId() : null;
        BlockHitResult blockHit = (h instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK) ? bh : null;

        if (e.isAttack()) {
            if (!wasAttackDown) {
                wasAttackDown = true;
                p.rlc(entityId, blockHit);
            }
        } else if (e.isUseItem()) {
            if (!wasUseDown) {
                wasUseDown = true;
                p.rrc(entityId, blockHit);
            }
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.START) return;
        pop();
        ensureCamera();
        syncCam(1.0F);

        Puppet p = puppet;
        Minecraft mc = Minecraft.getInstance();
        if (p == null || mc.player == null) return;

        boolean isAttackDown = mc.options.keyAttack.isDown() && mc.screen == null;
        if (isAttackDown) {
            HitResult h = mc.hitResult;
            BlockHitResult blockHit = (h instanceof BlockHitResult bh && bh.getType() == HitResult.Type.BLOCK) ? bh : null;
            p.umt(blockHit);
        } else if (wasAttackDown) {
            wasAttackDown = false;
            p.sm();
        }

        boolean isUseDown = mc.options.keyUse.isDown() && mc.screen == null;
        if (!isUseDown && wasUseDown) {
            wasUseDown = false;
            p.su();
        }
    }

    @SubscribeEvent
    public static void onBodyRenderPre(RenderPlayerEvent.Pre e) {
        LocalPlayer p = Minecraft.getInstance().player;
        float[] l = bl;
        if (puppet == null || l == null || p == null || e.getEntity() != p) return;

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
    public static void onBodyRenderPost(RenderPlayerEvent.Post e) {
        LocalPlayer p = Minecraft.getInstance().player;
        float[] s = bs;
        if (s == null || p == null || e.getEntity() != p) return;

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

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {if (event.phase == TickEvent.Phase.START) {pop();syncCam(event.renderTickTime);}}
    @SubscribeEvent
    public static void onRenderHand(net.minecraftforge.client.event.RenderHandEvent event) {if (puppet != null) {event.setCanceled(true);}}
}