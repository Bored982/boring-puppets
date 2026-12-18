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
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.bored.ppt.PPTMod;
import org.bored.ppt.conn.Connections;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.UUID;

public class Puppet extends ServerPlayer {
    @Nullable
    private BlockPos miningPos = null;
    private volatile UUID possessor;
    private Vec3 pendingMotion;

    public boolean RESPAWN_ON_DEATH = true;
    public boolean ACCEPT_ITEMS = false;

    private boolean isMiningHeld = false;
    private float miningDamage = 0.0F;
    private int miningSwingTicks = 0;

    private volatile boolean possessed, rJump, rSneak, rSprint;
    private volatile float rStrafe, rForward, rYaw, rPitch;

    private static final double REMOTE_BLOCK_REACH = 4.5;
    private static final double REMOTE_ENTITY_REACH = 3.0;

    private Puppet(MinecraftServer server, ServerLevel level, GameProfile profile) {
        super(server, level, profile);
    }

    @Nullable
    public static Puppet spawn(MinecraftServer srv, ServerLevel lvl, String name, Vec3 pos, Vec2 hrot, float brot) {
        if(srv.getPlayerList().getPlayerByName(name) != null) {return null;}

        GameProfile profile = new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name);
        Puppet puppet = new Puppet(srv, lvl, profile);

        srv.getPlayerList().placeNewPlayer(new Connections(), puppet);
        puppet.setPos(pos);

        puppet.setYHeadRot(hrot.y);
        puppet.yHeadRotO = hrot.y;
        puppet.setXRot(hrot.x);
        puppet.xRotO = hrot.x;
        puppet.setYBodyRot(brot);
        puppet.yBodyRotO = brot;
        puppet.setHealth(20.0F);
        puppet.unsetRemoved();
        puppet.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);

        puppet.getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7f);
        return puppet;
    }

    @Override
    public void tick() {
        perTickPossessed();
        limInv();
        if(pendingMotion != null) {this.setDeltaMovement(pendingMotion);pendingMotion = null;}
        if(this.server.getTickCount() % 10 == 0) {this.connection.resetPosition();this.serverLevel().getChunkSource().move(this);}
        try {
            super.tick();
            this.doTick();
        } catch (NullPointerException ignored) {/*ignore this here*/}
    }

    @Override
    public void die(@NotNull DamageSource source) {
        super.die(source);

        this.setHealth(20.0F);
        this.deathTime = 0;
        this.getFoodData().setFoodLevel(20);

        String name = this.getGameProfile().getName();
        MinecraftServer s = this.server;
        s.tell(new TickTask(s.getTickCount() + 1, () -> {
            this.connection.onDisconnect(Component.literal("Puppet was destroyed"));
            if(RESPAWN_ON_DEATH) {
                ServerLevel overworld = s.overworld();
                Puppet.spawn(s, overworld, name, Vec3.atBottomCenterOf(overworld.getSharedSpawnPos()), new Vec2(0.0f, 0.0f), 0f);
            }
        }));
    }

    public void setPossessed(boolean possessed) {
        this.possessed = possessed;
        if(!possessed) {
            rStrafe = 0;
            rForward = 0;
            rJump = false;
            rSneak = false;
            rSprint = false;
            this.xxa = 0.0f;
            this.zza = 0.0f;
            this.setJumping(false);
            this.setShiftKeyDown(false);
            this.setSprinting(false);
        }
    }

    public void setInput(float strafe, float forward, boolean jump, boolean sneak, boolean sprint, float yaw, float pitch) {
        this.rStrafe = strafe;
        this.rForward = forward;
        this.rJump = jump;
        this.rSneak = sneak;
        this.rSprint = sprint;
        this.rYaw = yaw;
        this.rPitch = pitch;
    }

    private void perTickPossessed() {
        if (!possessed) return;
        this.xxa = rStrafe;
        this.zza = rForward;
        this.setJumping(rJump && ((!this.serverLevel().noCollision(this, this.getBoundingBox().move(0.0, -0.05, 0.0))) || this.isInWater() || this.isInLava()));
        this.setShiftKeyDown(rSneak);
        this.setSprinting(rSprint);
        this.setYRot(rYaw);
        this.setXRot(rPitch);
        this.setYHeadRot(rYaw);
        this.setYBodyRot(rYaw);

        perTickMining();
    }

    // Remote Raycast Old
    @Deprecated
    public HitResult rr0(float yaw, float pitch) {
        this.setYRot(yaw);
        this.yRotO = yaw;
        this.setXRot(pitch);
        this.xRotO = pitch;
        this.setYHeadRot(yaw);
        this.yHeadRotO = yaw;

        Vec3 eye = this.getEyePosition(1.0F);
        Vec3 look = this.getViewVector(1.0F);

        BlockHitResult blockHit = this.serverLevel().clip(new ClipContext(
                eye, eye.add(look.scale(REMOTE_BLOCK_REACH)),
                ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, this));

        double maxSqr = REMOTE_ENTITY_REACH * REMOTE_ENTITY_REACH;
        if (blockHit.getType() != HitResult.Type.MISS) {
            maxSqr = Math.min(maxSqr, blockHit.getLocation().distanceToSqr(eye));
        }

        Vec3 entityEnd = eye.add(look.scale(REMOTE_ENTITY_REACH));
        AABB box = this.getBoundingBox().expandTowards(look.scale(REMOTE_ENTITY_REACH)).inflate(1.0D);

        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(this, eye, entityEnd, box, e -> e != this && !e.isSpectator() && e.isPickable() && !e.getUUID().equals(possessor), maxSqr);

        return entityHit != null ? entityHit : blockHit;
    }

    // Remote Left Click Old
    @Deprecated
    public void rlc0(@Nullable Integer eid, @Nullable BlockHitResult blockHit, boolean initialClick) {
        this.server.execute(() -> {
            if (eid != null) {
                if (initialClick) {
                    swing(eid);
                }
                return;
            }

            if (blockHit != null) {
                BlockPos pos = blockHit.getBlockPos();
                BlockState state = this.serverLevel().getBlockState(pos);

                if (initialClick || !pos.equals(this.miningPos)) {
                    smi();
                    this.miningPos = pos;
                    this.miningSwingTicks = 0;
                    this.miningDamage = 0.0F;
                    this.swing(InteractionHand.MAIN_HAND, true);
                    this.resetAttackStrengthTicker();

                    float progressPerTick = state.getDestroyProgress(this, this.serverLevel(), pos);
                    if (progressPerTick >= 1.0F) {
                        this.gameMode.destroyBlock(pos);
                        this.miningPos = null;
                    } else {
                        this.serverLevel().destroyBlockProgress(this.getId(), pos, 0);
                    }
                } else {
                    if (++this.miningSwingTicks % 6 == 0) {
                        this.swing(InteractionHand.MAIN_HAND, true);
                    }

                    this.miningDamage += state.getDestroyProgress(this, this.serverLevel(), pos);
                    int crackStage = Math.min(9, (int) (this.miningDamage * 10.0F));
                    this.serverLevel().destroyBlockProgress(this.getId(), pos, crackStage);

                    if (this.miningDamage >= 1.0F) {
                        this.serverLevel().destroyBlockProgress(this.getId(), pos, -1);
                        this.gameMode.destroyBlock(pos);
                        this.miningPos = null;
                        this.miningDamage = 0.0F;
                    }
                }
                return;
            }

            if (initialClick) {
                smi();
                this.swing(InteractionHand.MAIN_HAND, true);
                this.resetAttackStrengthTicker();
            }
        });
    }

    private void swing(Integer eid) {
        smi();
        this.swing(InteractionHand.MAIN_HAND, true);
        Entity target = this.serverLevel().getEntity(eid);
        if (target != null && target != this && this.distanceToSqr(target) < 36.0D) {
            this.attack(target);
        }
        this.resetAttackStrengthTicker();
    }

    private int carried() {
        Inventory inv = this.getInventory();
        int n = 0;
        for (ItemStack s : inv.items) if (!s.isEmpty()) n++;
        for (ItemStack s : inv.offhand) if (!s.isEmpty()) n++;
        return n;
    }

    private void limInv() {
        Inventory inv = this.getInventory();
        if(!ACCEPT_ITEMS) {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (s.isEmpty()) continue;
                this.drop(s, true, false);
                inv.items.set(i, ItemStack.EMPTY);
            }
            ItemStack off = inv.offhand.get(0);
            if (!off.isEmpty()) {
                this.drop(off, true, false);
                inv.offhand.set(0, ItemStack.EMPTY);
            }
        } else {
            for (int i = 0; i < inv.items.size(); i++) {
                ItemStack s = inv.items.get(i);
                if (s.isEmpty() || i == inv.selected) continue;

                if (inv.items.get(inv.selected).isEmpty()) {
                    inv.items.set(inv.selected, s);
                } else if (inv.offhand.get(0).isEmpty()) {
                    inv.offhand.set(0, s);
                } else {
                    this.drop(s, true, false);
                }
                inv.items.set(i, ItemStack.EMPTY);
            }
        }
    }

    private void perTickMining() {
        if (!this.isMiningHeld || this.miningPos == null) return;

        BlockState state = this.serverLevel().getBlockState(this.miningPos);
        if (state.isAir()) {
            this.miningPos = null;
            this.miningDamage = 0.0F;
            return;
        }

        if (++this.miningSwingTicks % 6 == 0) {
            this.swing(InteractionHand.MAIN_HAND, true);
        }

        this.miningDamage += state.getDestroyProgress(this, this.serverLevel(), this.miningPos);
        int crackStage = Math.min(9, (int) (this.miningDamage * 10.0F));
        this.serverLevel().destroyBlockProgress(this.getId(), this.miningPos, crackStage);

        if (this.miningDamage >= 1.0F) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.miningPos, -1);
            this.gameMode.destroyBlock(this.miningPos);
            this.miningPos = null;
            this.miningDamage = 0.0F;
        }
    }

    //Update Mining Target
    public void umt(@Nullable BlockHitResult blockHit) {
        this.server.execute(() -> {
            if (!this.isMiningHeld) return;
            if (blockHit == null) {
                // Crosshair moved off the block into empty air
                if (this.miningPos != null) {
                    this.serverLevel().destroyBlockProgress(this.getId(), this.miningPos, -1);
                    this.miningPos = null;
                    this.miningDamage = 0.0F;
                }
                return;
            }
            BlockPos pos = blockHit.getBlockPos();
            if (!pos.equals(this.miningPos)) {
                bmb(pos);
            }
        });
    }

    // Begin Mining Block
    private void bmb(BlockPos pos) {
        if (this.miningPos != null && !this.miningPos.equals(pos)) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.miningPos, -1);
        }
        this.miningPos = pos;
        this.miningSwingTicks = 0;
        this.miningDamage = 0.0F;
        this.swing(InteractionHand.MAIN_HAND, true);
        this.resetAttackStrengthTicker();

        BlockState state = this.serverLevel().getBlockState(pos);
        if (state.getDestroyProgress(this, this.serverLevel(), pos) >= 1.0F) {
            this.gameMode.destroyBlock(pos);
            this.miningPos = null;
        } else {
            this.serverLevel().destroyBlockProgress(this.getId(), pos, 0);
        }
    }

    // Stop Mining Internal
    private void smi() {
        this.isMiningHeld = false;
        if (this.miningPos != null) {
            this.serverLevel().destroyBlockProgress(this.getId(), this.miningPos, -1);
            this.miningPos = null;
            this.miningDamage = 0.0F;
        }
    }

    // Remote Left Click
    public void rlc(@Nullable Integer eid, @Nullable BlockHitResult blockHit) {
        this.server.execute(() -> {
            if (eid != null) {
                swing(eid);
                return;
            }

            if (blockHit != null) {
                this.isMiningHeld = true;
                bmb(blockHit.getBlockPos());
                return;
            }

            smi();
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
                if (target != null && target != this && this.distanceToSqr(target) < 36.0D) {
                    if (this.interactOn(target, hand).consumesAction()) {
                        this.swing(hand, true);
                        return;
                    }
                }
            }

            if (blockHit != null) {
                InteractionResult result = this.gameMode.useItemOn(this, this.serverLevel(), stack, hand, blockHit);
                if (result.consumesAction()) {
                    this.swing(hand, true);
                    return;
                }
            }

            if (!stack.isEmpty()) {
                this.gameMode.useItem(this, this.serverLevel(), stack, hand);
            }
        });
    }

    public boolean maxItemsReached() {return carried() >= 2;}
    public void remove() {this.server.tell(new TickTask(this.server.getTickCount(), () -> this.connection.onDisconnect(Component.literal("Puppet destroyed"))));}
    public void sm() {this.server.execute(this::smi);}
    public void su() {this.server.execute(this::releaseUsingItem);}
    public void setPossessor(@Nullable UUID id) { this.possessor = id; }
    @Override public boolean isPushable() {return false;}
    @Override public void knockback(double strength, double x, double z) {super.knockback(strength, x, z);this.pendingMotion = this.getDeltaMovement();}
}