package org.bored.ppt.ppts;

import com.mojang.authlib.GameProfile;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.bored.ppt.PPTMod;
import org.bored.ppt.conn.Connections;
import org.bored.ppt.ppts.stg.Settings;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class Puppet extends ServerPlayer {
    @Nullable // Ill probably forget what any of these variables mean but thats ok
    private BlockPos mP = null;
    private Vec3 kb;

    public Settings s;

    @Deprecated(forRemoval = true)
    public boolean r = true, aI = false;

    private boolean m = false;
    private float mDMG = 0.0F;
    private int mT = 0;

    private volatile boolean ai, p, rJ, rSk, rSt;
    private volatile float rSe, rF, rY, rP;

    private Puppet(MinecraftServer server, ServerLevel level, GameProfile profile, Settings s) {super(server, level, profile); this.s = new Settings(s);}
    //private Puppet(MinecraftServer server, ServerLevel level, GameProfile profile) {super(server, level, profile); s = new Settings();}

    @Deprecated(forRemoval = true) @Nullable
    public static Puppet create(MinecraftServer srv, ServerLevel lvl, String n, Vec3 pos, Vec2 hrot, float brot) {
        if(srv.getPlayerList().getPlayerByName(n) != null) {return null;}

        GameProfile pro = new GameProfile(UUIDUtil.createOfflinePlayerUUID(n), n);
        Puppet ppt = new Puppet(srv, lvl, pro, new Settings());

        srv.getPlayerList().placeNewPlayer(new Connections(), ppt);
        if (ppt.serverLevel() != lvl) ppt.teleportTo(lvl, pos.x, pos.y, pos.z, hrot.y, hrot.x);
        else ppt.setPos(pos);

        ppt.setYHeadRot(hrot.y);
        ppt.yHeadRotO = hrot.y;
        ppt.setYRot(hrot.y);
        ppt.yRotO = hrot.y;
        ppt.setXRot(hrot.x);
        ppt.xRotO = hrot.x;
        //ppt.setYBodyRot(brot);
        //ppt.yBodyRotO = brot;
        ppt.setHealth(20.0F);
        ppt.unsetRemoved();
        ppt.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);

        ppt.getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7f);
        return ppt;
    }
    @Nullable
    public static Puppet create(MinecraftServer srv, ServerLevel lvl, String n, Vec3 pos, Vec2 hrot, Settings s) {
        if(srv.getPlayerList().getPlayerByName(n) != null) {return null;}

        GameProfile pro = new GameProfile(UUIDUtil.createOfflinePlayerUUID(n), n);
        Puppet ppt = new Puppet(srv, lvl, pro, s);

        srv.getPlayerList().placeNewPlayer(new Connections(), ppt);
        if (ppt.serverLevel() != lvl) ppt.teleportTo(lvl, pos.x, pos.y, pos.z, hrot.y, hrot.x);
        else ppt.setPos(pos);

        ppt.setYHeadRot(hrot.y);
        ppt.yHeadRotO = hrot.y;
        ppt.setXRot(hrot.x);
        ppt.xRotO = hrot.x;
        // i think this does nothing
        //ppt.setYBodyRot(brot);
        //ppt.yBodyRotO = brot;
        ppt.setHealth(20.0F);
        ppt.unsetRemoved();
        ppt.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);

        ppt.getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7f);
        return ppt;
    }

    @Override
    public void tick() {
        perTick();Inventory inv = this.getInventory();
        if(!s.ACCEPTSITEMS) {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack mh = inv.items.get(i);
                if (mh.isEmpty()) continue;
                this.drop(mh, true, false);
                inv.items.set(i, ItemStack.EMPTY);
            }
            ItemStack oh = inv.offhand.get(0);
            if (!oh.isEmpty()) {this.drop(oh, true, false);inv.offhand.set(0, ItemStack.EMPTY);}
        } else {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (s.isEmpty() || i == inv.selected) continue;
                if (inv.items.get(inv.selected).isEmpty()) inv.items.set(inv.selected, s);
                else if (inv.offhand.get(0).isEmpty()) inv.offhand.set(0, s);
                else this.drop(s, true, false);
                inv.items.set(i, ItemStack.EMPTY);
            }
        }
        if(kb != null) {this.setDeltaMovement(kb);kb = null;}
        if(this.server.getTickCount() % 10 == 0) {this.connection.resetPosition();this.serverLevel().getChunkSource().move(this);}
        try {
            super.tick();
            this.doTick();
        } catch (NullPointerException ignored) {/*ignore this here*/}
    }

    @Override
    public void die(@NotNull DamageSource ds) {
        super.die(ds);

        this.setHealth(20.0F);
        this.deathTime = 0;
        this.getFoodData().setFoodLevel(20);

        String name = this.getGameProfile().getName();
        MinecraftServer s = this.server;
        s.tell(new TickTask(s.getTickCount() + 1, () -> {
            this.connection.onDisconnect(Component.literal("Puppet was destroyed"));
            // i was whipping up pure shit in intellij
            if(this.s.RESPAWN) {ServerLevel overworld = s.overworld();if(Puppet.create(s, overworld, name, Vec3.atBottomCenterOf(overworld.getSharedSpawnPos()), new Vec2(0.0f, 0.0f), this.s) == null) {PPTMod.Lgr.info("this is not good i think this is the end");PPTMod.Lgr.info("yeah i think this is the end bro i think were dead");}}
        }));
    }

    @Deprecated(forRemoval = true)
    public void possessButPastParticiple(boolean p) {
        this.p = p;
        if(p) return;
        rSe = 0;
        rF = 0;
        rJ = false;
        rSk = false;
        rSt = false;
        this.xxa = 0.0f;
        this.zza = 0.0f;
        this.setJumping(false);
        this.setShiftKeyDown(false);
        this.setSprinting(false);
    }

    public void inp(float strafe, float forward, boolean jump, boolean sneak, boolean sprint, float yaw, float pitch) {
        this.rSe = strafe;
        this.rF = forward;
        this.rJ = jump;
        this.rSk = sneak;
        this.rSt = sprint;
        this.rY = yaw;
        this.rP = pitch;
    }

    private void stop() {
        rSe = 0;
        rF = 0;
        rJ = false;
        rSk = false;
        rSt = false;
        this.xxa = 0.0f;
        this.zza = 0.0f;
        this.setJumping(false);
        this.setShiftKeyDown(false);
        this.setSprinting(false);
    }

    private void perTick() {
        if (!p && !ai) return;
        this.xxa = rSe;
        this.zza = rF;
        this.setJumping(rJ && ((!this.serverLevel().noCollision(this, this.getBoundingBox().move(0.0, -0.05, 0.0))) || this.isInWater() || this.isInLava()));
        this.setShiftKeyDown(rSk);
        this.setSprinting(rSt);
        this.setYRot(rY);
        this.setXRot(rP);
        this.setYHeadRot(rY);
        //this.setYBodyRot(rY);

        if (!this.m || this.mP == null) return;

        BlockState state = this.serverLevel().getBlockState(this.mP);
        if (state.isAir()) {
            this.mP = null;
            this.mDMG = 0.0F;
            return;
        }

        if (++this.mT % 6 == 0) this.swing(InteractionHand.MAIN_HAND, true);

        this.mDMG += state.getDestroyProgress(this, this.serverLevel(), this.mP);
        int crack = Math.min(9, (int) (this.mDMG * 10.0F));
        this.serverLevel().destroyBlockProgress(this.getId(), this.mP, crack);
        if (this.mDMG >= 1.0F) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.mP, -1);
            this.gameMode.destroyBlock(this.mP);
            this.mP = null;
            this.mDMG = 0.0F;
        }
    }

    private void swing(Integer eid) {
        smi();
        this.swing(InteractionHand.MAIN_HAND, true);
        Entity target = this.serverLevel().getEntity(eid);
        if (target != null && target != this && this.distanceToSqr(target) < 36.0D) this.attack(target);
        this.resetAttackStrengthTicker();
    }

    private int carrying() {
        Inventory inv = this.getInventory();
        int n = 0;
        for (ItemStack s : inv.items) if (!s.isEmpty()) n++;
        for (ItemStack s : inv.offhand) if (!s.isEmpty()) n++;
        return n;
    }

    @Deprecated(forRemoval = true)
    private void limInv0() {
        Inventory inv = this.getInventory();
        if(!aI) {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (s.isEmpty()) continue;
                this.drop(s, true, false);
                inv.items.set(i, ItemStack.EMPTY);
            }
            ItemStack off = inv.offhand.get(0);
            if (!off.isEmpty()) {this.drop(off, true, false);inv.offhand.set(0, ItemStack.EMPTY);}
        } else {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (s.isEmpty() || i == inv.selected) continue;
                if (inv.items.get(inv.selected).isEmpty()) inv.items.set(inv.selected, s);
                else if (inv.offhand.get(0).isEmpty()) inv.offhand.set(0, s);
                else this.drop(s, true, false);
                inv.items.set(i, ItemStack.EMPTY);
            }
        }
    }

    @Deprecated(forRemoval = true)
    private void perMiningTick0() {
        if (!this.m || this.mP == null) return;

        BlockState state = this.serverLevel().getBlockState(this.mP);
        if (state.isAir()) {
            this.mP = null;
            this.mDMG = 0.0F;
            return;
        }

        if (++this.mT % 6 == 0) this.swing(InteractionHand.MAIN_HAND, true);

        this.mDMG += state.getDestroyProgress(this, this.serverLevel(), this.mP);
        int crackStage = Math.min(9, (int) (this.mDMG * 10.0F));
        this.serverLevel().destroyBlockProgress(this.getId(), this.mP, crackStage);
        if (this.mDMG >= 1.0F) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.mP, -1);
            this.gameMode.destroyBlock(this.mP);
            this.mP = null;
            this.mDMG = 0.0F;
        }
    }

    //Update Mining Target
    public void umt(@Nullable BlockHitResult blockHit) {
        this.server.execute(() -> {
            if (!this.m) return;
            if (blockHit == null) {
                if (this.mP != null) {
                    this.serverLevel().destroyBlockProgress(this.getId(), this.mP, -1);
                    this.mP = null;
                    this.mDMG = 0.0F;
                }return;
            }
            BlockPos pos = blockHit.getBlockPos();
            if (!pos.equals(this.mP)) bmb(pos);
        });
    }

    // Begin Mining Block
    private void bmb(BlockPos pos) {
        if (this.mP != null && !this.mP.equals(pos)) this.serverLevel().destroyBlockProgress(this.getId(), this.mP, -1);
        this.mP = pos;
        this.mT = 0;
        this.mDMG = 0.0F;
        this.swing(InteractionHand.MAIN_HAND, true);
        this.resetAttackStrengthTicker();
        BlockState state = this.serverLevel().getBlockState(pos);
        if (state.getDestroyProgress(this, this.serverLevel(), pos) >= 1.0F) {this.gameMode.destroyBlock(pos);this.mP = null;}
        else this.serverLevel().destroyBlockProgress(this.getId(), pos, 0);
    }

    // Stop Mining Internal
    private void smi() {
        this.m = false;
        if (this.mP != null) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.mP, -1);
            this.mP = null;
            this.mDMG = 0.0F;
        }
    }

    // Remote Left Click
    public void rlc(@Nullable Integer eid, @Nullable BlockHitResult blockHit) {
        this.server.execute(() -> {
            if (eid != null) {swing(eid);return;}
            if (blockHit != null) {this.m = true;bmb(blockHit.getBlockPos());return;}smi();
            this.swing(InteractionHand.MAIN_HAND, true);
            this.resetAttackStrengthTicker();
        });
    }

    // Remote Right Click
    public void rrc(@Nullable Integer entityId, @Nullable BlockHitResult blockHit) {
        this.server.execute(() -> {
            InteractionHand hand = InteractionHand.MAIN_HAND;
            ItemStack stack = this.getItemInHand(hand);
            if (entityId != null) {
                Entity target = this.serverLevel().getEntity(entityId);
                if (target != null && target != this && this.distanceToSqr(target) < 36.0D && this.interactOn(target, hand).consumesAction()) {this.swing(hand, true);return;}
            }

            if (blockHit != null) {
                InteractionResult result = this.gameMode.useItemOn(this, this.serverLevel(), stack, hand, blockHit);
                if (result.consumesAction()) {this.swing(hand, true);return;}
            }

            if (!stack.isEmpty()) this.gameMode.useItem(this, this.serverLevel(), stack, hand);
        });
    }

    public boolean maxItemsReached() {return carrying() >= 2;}
    public void possessed(boolean p) {this.p = p;if (p || ai) return;stop();}
    public void remove() {this.server.tell(new TickTask(this.server.getTickCount(), () -> this.connection.onDisconnect(Component.literal("Puppet destroyed"))));}
    public void ai(boolean on) {this.ai = on;if (!on && !p) stop();}
    public void sm() {this.server.execute(this::smi);}
    public void su() {this.server.execute(this::releaseUsingItem);}
    public boolean p() {return p;}
    @Override public boolean isPushable() {return false;}
    @Override public void knockback(double strength, double x, double z) {super.knockback(strength, x, z);this.kb = this.getDeltaMovement();}
}