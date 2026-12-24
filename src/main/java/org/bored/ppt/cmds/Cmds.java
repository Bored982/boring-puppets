package org.bored.ppt.cmds;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.func.*;
import org.bored.ppt.ppts.stg.PSettings;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Cmds {
    private static final SuggestionProvider<CommandSourceStack> list = (ctx, b) -> SharedSuggestionProvider.suggest(ctx.getSource().getServer().getPlayerList().getPlayers().stream().filter(p -> p instanceof Puppet).map(p -> p.getGameProfile().getName()), b);
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("puppets").requires(src -> src.hasPermission(2))
            .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                String n = StringArgumentType.getString(ctx, "name");
                Puppet p = Puppet.create(src.getServer(), src.getLevel(), n, src.getPosition(), src.getRotation(), new PSettings());
                if(p == null) {src.sendFailure(Component.literal("A player or an existing puppet with that name is already online."));return 0;}
                src.sendSuccess(() -> Component.literal("Created puppet " + n + " at current position."), false);return 1;
            })))
            .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word()).then(Commands.argument("pos", Vec3Argument.vec3(false)).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                String n = StringArgumentType.getString(ctx, "name");
                Vec3 pos = Vec3Argument.getVec3(ctx, "pos");
                if (!src.getLevel().isLoaded(BlockPos.containing(pos))) {src.sendFailure(Component.literal("Position is not loaded."));return 0;}
                Puppet p = Puppet.create(src.getServer(), src.getLevel(), n, pos, src.getRotation(), new PSettings());
                if(p == null) {src.sendFailure(Component.literal("A player or an existing puppet with that name is already online."));return 0;}
                src.sendSuccess(() -> Component.literal("Created puppet " + n + " at " + pos.x + ", " + pos.y + ", " + pos.z), false);return 1;
            }))))
            .then(Commands.literal("remove").then(Commands.argument("name", StringArgumentType.word()).suggests(list).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.remove();return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))
            .then(Commands.literal("configs").then(Commands.argument("name", StringArgumentType.word()).suggests(list).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {src.sendSuccess(() -> Component.literal("   Status of " + p.n() + ":\n" + p.s.stg()), false); return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))
            .then(Commands.literal("configs").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("gui").executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                return 1;
                //if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {src.sendSuccess(() -> Component.literal("   Status of " + p.n() + ":\n" + p.s.stg()), false); return 1;}
                //src.sendFailure(Component.literal("No gui has been made yet."));return 0;
            }))))
            .then(Commands.literal("configure").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("doRespawn").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.s.RESPAWN = BoolArgumentType.getBool(ctx, "value");src.sendSuccess(() -> Component.literal("Respawns Enabled"), false);return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))))
            .then(Commands.literal("configure").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("acceptsItems").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.s.ACCEPTSITEMS = BoolArgumentType.getBool(ctx, "value");src.sendSuccess(() -> Component.literal("Accepts Items Enabled"), false);return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))))
            .then(Commands.literal("configure").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("respawnTime").then(Commands.argument("value", IntegerArgumentType.integer(1, 1200)).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.s.RESPAWNTIME = IntegerArgumentType.getInteger(ctx, "value");src.sendSuccess(() -> Component.literal("Respawn Time set to " + IntegerArgumentType.getInteger(ctx, "value")), false);return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))))
            .then(Commands.literal("configure").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("respawnPos").then(Commands.argument("value", Vec3Argument.vec3(false)).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.s.RESPAWNPOS = Vec3Argument.getVec3(ctx, "value");src.sendSuccess(() -> Component.literal("Respawn Pos set to " + Math.round(p.s.RESPAWNPOS.x*100)/100 + ", " + Math.round(p.s.RESPAWNPOS.y*100)/100 + ", " + Math.round(p.s.RESPAWNPOS.z*100)/100), false);return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))))
            .then(Commands.literal("configure").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("wanderRadius").then(Commands.argument("value", DoubleArgumentType.doubleArg(0)).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet p) {p.s.WANDERRADIUS = DoubleArgumentType.getDouble(ctx, "value");src.sendSuccess(() -> Component.literal("Wandering radius set to " + p.s.WANDERRADIUS), false);return 1;}
                src.sendFailure(Component.literal("No puppet found."));return 0;
            })))))
            .then(Commands.literal("instruct").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("follow").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet ppt) {
                    if(BoolArgumentType.getBool(ctx, "value")) {
                        if(!Follow.init(src.getPlayerOrException(), ppt)) {src.sendFailure(Component.literal(ppt.getGameProfile().getName() + " is already following someone."));return 0;}
                        else{src.sendSuccess(() -> Component.literal(ppt.getGameProfile().getName() + " is now following you."), false);return 1;}}
                    else {
                        if(!Follow.stop(ppt)) {src.sendFailure(Component.literal("That puppet isnt following anyone.")); return 0;}
                        else src.sendSuccess(() -> Component.literal("Stopped following."), false);return 1;
                    }}
                else{src.sendFailure(Component.literal("No puppet found."));return 0;}
            })))))
            .then(Commands.literal("instruct").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("punish").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet ppt) {
                    if(BoolArgumentType.getBool(ctx, "value")) {
                        if(!Punish.init(ppt)) {src.sendFailure(Component.literal(ppt.getGameProfile().getName() + " is already punishing attackers."));return 0;}
                        else{src.sendSuccess(() -> Component.literal(ppt.getGameProfile().getName() + " is now punishing attackers."), false);return 1;}}
                    else {
                        if(!Punish.stop(ppt)) {src.sendFailure(Component.literal("That puppet isnt punishing attackers.")); return 0; }
                        else src.sendSuccess(() -> Component.literal("Stopped punishing."), false); return 1;
                    }}
                else{src.sendFailure(Component.literal("No puppet found."));return 0;}
            })))))
            .then(Commands.literal("instruct").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("aggress").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet ppt) {
                    if(BoolArgumentType.getBool(ctx, "value")) {
                        if(!Aggress.init(ppt)) {src.sendFailure(Component.literal(ppt.getGameProfile().getName() + " is already aggressive."));return 0;}
                        else{src.sendSuccess(() -> Component.literal(ppt.getGameProfile().getName() + " is now aggressive."), false);return 1;}}
                    else {
                        if(!Aggress.stop(ppt)) {src.sendFailure(Component.literal("That puppet isnt punishing attackers."));return 0;}
                        else src.sendSuccess(() -> Component.literal("Stopped being aggressive."), false);return 1;
                    }}
                else{src.sendFailure(Component.literal("No puppet found."));return 0;}
            })))))
            .then(Commands.literal("instruct").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.literal("wander").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet ppt) {
                    if(BoolArgumentType.getBool(ctx, "value")) {
                        if(!Wander.init(ppt)) {src.sendFailure(Component.literal(ppt.getGameProfile().getName() + " is already aggressive."));return 0;}
                        else{src.sendSuccess(() -> Component.literal(ppt.getGameProfile().getName() + " is now aggressive."), false);return 1;}}
                    else {
                        if(!Wander.stop(ppt)) {src.sendFailure(Component.literal("That puppet isnt punishing attackers."));return 0;}
                        else src.sendSuccess(() -> Component.literal("Stopped being aggressive."), false);return 1;
                    }}
                else{src.sendFailure(Component.literal("No puppet found."));return 0;}
            })))))
            .then(Commands.literal("control").then(Commands.argument("name", StringArgumentType.word()).suggests(list).then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                CommandSourceStack src = ctx.getSource();
                if(!(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet ppt)) {src.sendFailure(Component.literal("No puppet with that name."));return 0;}
                if(!BoolArgumentType.getBool(ctx, "value")) {
                    if(!Possess.stop(src.getPlayerOrException())) {src.sendFailure(Component.literal("You arent controlling a puppet."));return 0;}
                    else {PPTMod.Lgr.info("{} is released from {}", src.getPlayerOrException(), ppt.getGameProfile().getName());return 1;}}
                else {
                    if(!Possess.init(src.getPlayerOrException(), ppt)) {src.sendFailure(Component.literal("Cant control that puppet(either your already controlling one or it is taken)."));return 0;}
                    else {PPTMod.Lgr.info("{} is controlling {}", src.getPlayerOrException(), ppt.getGameProfile().getName());/*src.sendSuccess(() -> Component.literal("Controlling " + puppet.getGameProfile().getName()), false);*/return 1;}
                }
            }))))
        );
    }
}