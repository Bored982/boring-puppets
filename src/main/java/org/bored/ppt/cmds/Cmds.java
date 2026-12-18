package org.bored.ppt.cmds;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.func.Possess;

@Mod.EventBusSubscriber(modid = PPTMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class Cmds {
    private static final SuggestionProvider<CommandSourceStack> PUPPETS = (ctx, b) -> SharedSuggestionProvider.suggest(ctx.getSource().getServer().getPlayerList().getPlayers().stream().filter(p -> p instanceof Puppet).map(p -> p.getGameProfile().getName()), b);
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("puppets").requires(src -> src.hasPermission(2))
                .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word()).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    String n = StringArgumentType.getString(ctx, "name");
                    Puppet p = Puppet.spawn(src.getServer(), src.getLevel(), n, src.getPosition(), src.getRotation(), src.getPlayerOrException().yBodyRot);
                    if (p == null) {src.sendFailure(Component.literal("A player or an existing puppet with that name is already online."));return 0;}
                    src.sendSuccess(() -> Component.literal("Created puppet " + n + " at current position."), true);return 1;
                })))
                .then(Commands.literal("create").then(Commands.argument("name", StringArgumentType.word()).then(Commands.argument("pos", Vec3Argument.vec3(false)).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    String n = StringArgumentType.getString(ctx, "name");
                    Vec3 pos = Vec3Argument.getVec3(ctx, "pos");
                    if (!src.getLevel().isLoaded(BlockPos.containing(pos))) {src.sendFailure(Component.literal("Position is not loaded."));return 0;}
                    Puppet p = Puppet.spawn(src.getServer(), src.getLevel(), n, pos, src.getRotation(), src.getPlayerOrException().yBodyRot);
                    if (p == null) {src.sendFailure(Component.literal("A player or an existing puppet with that name is already online."));return 0;}
                    src.sendSuccess(() -> Component.literal("Created puppet " + n + " at " + pos.x + ", " + pos.y + ", " + pos.z), true);return 1;
                }))))
                .then(Commands.literal("remove").then(Commands.argument("name", StringArgumentType.word()).suggests(PUPPETS).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    ServerPlayer sp = src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name"));
                    if (sp instanceof Puppet p) {p.remove();return 1;}
                    src.sendFailure(Component.literal("No puppet found."));return 0;
                })))
                .then(Commands.literal("settings").then(Commands.argument("name", StringArgumentType.word()).suggests(PUPPETS).then(Commands.literal("doRespawn").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    ServerPlayer sp = src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name"));
                    if(sp instanceof Puppet p) {p.RESPAWN_ON_DEATH = BoolArgumentType.getBool(ctx, "value");return 1;}
                    src.sendFailure(Component.literal("No puppet with that name."));return 0;
                })))))
                .then(Commands.literal("settings").then(Commands.argument("name", StringArgumentType.word()).suggests(PUPPETS).then(Commands.literal("acceptsItems").then(Commands.argument("value", BoolArgumentType.bool()).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    ServerPlayer sp = src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name"));
                    if(sp instanceof Puppet p) {p.ACCEPT_ITEMS = BoolArgumentType.getBool(ctx, "value");return 1;}
                    src.sendFailure(Component.literal("No puppet with that name."));return 0;
                })))))
                .then(Commands.literal("possess").then(Commands.argument("name", StringArgumentType.word()).suggests(PUPPETS).executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    if(!(src.getServer().getPlayerList().getPlayerByName(StringArgumentType.getString(ctx, "name")) instanceof Puppet puppet)) {src.sendFailure(Component.literal("No puppet with that name."));return 0;}
                    if(!Possess.start(src.getPlayerOrException(), puppet)) {src.sendFailure(Component.literal("Cant control that puppet (your already controlling one, or it is taken)."));return 0;}
                    src.sendSuccess(() -> Component.literal("Controlling " + puppet.getGameProfile().getName()), false);return 1;
                })))
                .then(Commands.literal("release").executes(ctx -> {
                    CommandSourceStack src = ctx.getSource();
                    if (!Possess.stop(src.getPlayerOrException())) {src.sendFailure(Component.literal("You arent controlling a puppet."));return 0;}
                    return 1;
                }))
        );
    }
}