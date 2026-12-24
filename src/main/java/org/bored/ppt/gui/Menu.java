package org.bored.ppt.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.bored.ppt.PPTMod;
import org.bored.ppt.ppts.Puppet;
import org.bored.ppt.ppts.func.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class Menu extends Screen {
    private static final Minecraft mc = Minecraft.getInstance();
    protected interface Setter {void set(Puppet p, boolean value);}

    private String s;

    public Menu() {super(Component.literal(""));}

    public static void open() {
        if (mc.player == null) return;
        if (mc.getSingleplayerServer() == null) {
            mc.player.displayClientMessage(Component.literal("The puppet menu only works in singleplayer."), true);
            return;
        }
        mc.setScreen(new Menu());
    }

    private void act(String name, BiConsumer<ServerPlayer, Puppet> action) {
        assert mc.player != null;
        UUID me = mc.player.getUUID();
        s().execute(() -> {
            ServerPlayer sp = s().getPlayerList().getPlayer(me);
            if (sp != null && s().getPlayerList().getPlayerByName(name) instanceof Puppet p) action.accept(sp, p);
            mc.execute(() -> {
                if (mc.screen == this) rebuildWidgets();
            });
        });
    }

    @Override
    protected void init() {
        List<String> pl = s().getPlayerList().getPlayers().stream().filter(p -> p instanceof Puppet).map(p -> p.getGameProfile().getName()).toList();
        if (s == null || !pl.contains(s)) s = pl.isEmpty() ? null : pl.get(0);

        PPTMod.Lgr.info("{}", this.width);
        int r1 = this.width*3/8;
        int r2 = r1 + this.width*225/854;

        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose()).bounds((this.width/2)-150/*pcx - 100*/, this.height - 28, 300, 20).build());

        if (s == null) return;
        Puppet p = ppt(s);
        if (p == null) return;

        int ly = 40;
        for (String n : pl) {addRenderableWidget(new Entries(16, ly, this.width*9/32, 24, n, n.equals(s), b -> {s = n;rebuildWidgets();}));ly += 28;}

        int y = 40;
        pstg(r1, y, this.width*90/427, "Respawn", p.s.RESPAWN, (pp, v) -> pp.s.RESPAWN = v);
        func(r2, y, this.width*90/427, "Aggressive", p.s.AGGRESSIVE, Aggress::init, Aggress::stop);
        y += 26;
        pstg(r1, y, this.width*90/427, "Accept items", p.s.ACCEPTSITEMS, (pp, v) -> pp.s.ACCEPTSITEMS = v);
        func(r2, y, this.width*90/427, "Wander", p.s.WANDERING, Wander::init, Wander::stop);
        y += 26;
        func(r2, y, this.width*90/427, "Punish", p.s.PUNISHES, Punish::init, Punish::stop);
        y += 26;
        func(r2, y, this.width*90/427, "Follow me", p.s.FOLLOWING, Follow::init, Follow::stop);
        y += 36;

        addRenderableWidget(Button.builder(Component.literal(p.s.POSSESSED ? "Relinquish" : "Possess"), b -> {act(s, p.s.POSSESSED ? (sp, pp) -> Possess.stop(sp) : Possess::init);}).bounds(r1, y, this.width*90/427, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Remove"), b -> act(s, (sp, pp) -> pp.remove())).bounds(r2, y, this.width*90/427, 20).build());
    }

    @Override
    public void render(@NotNull GuiGraphics gg, int mouseX, int mouseY, float partialTick) {
        renderBackground(gg);
        if (s == null) {
            gg.drawCenteredString(this.font, this.title, this.width / 2, 15, 0xFFFFFF);
            gg.drawCenteredString(this.font, "No puppets yet. Create one with /puppets create <name>", this.width / 2, this.height / 2 - 10, 0xAAAAAA);
        } else {
            gg.fill(8, 8, this.width*5/16, this.height - 8, 0x99000000);
            gg.fill(this.width*5/16, 30, this.width - 8, this.height - 8, 0x82000000);
            gg.fill(0, 0, 8, this.height, 0x55000000);
            gg.fill(this.width-8, 0, this.width, this.height, 0x55000000);
            gg.fill(8, 0, this.width-8, 8, 0x55000000);
            gg.fill(8, this.height-8, this.width-8, this.height, 0x55000000);
            gg.fill(8, 8, this.width-8, 8, 0xBF000000);
            gg.drawCenteredString(this.font, "Active Puppets", 4 + this.width * 5 / 32, 16, 0xFFFFFF);
            gg.drawCenteredString(this.font, "Settings", this.width * 21 / 32 - 4, 16, 0xFFFFFF);
        }
        super.render(gg, mouseX, mouseY, partialTick);
    }

    private void func(int x, int y, int w, String l, boolean value, BiConsumer<ServerPlayer, Puppet> t, Consumer<Puppet> f) {addRenderableWidget(CycleButton.onOffBuilder(value).create(x, y, w, 20, Component.literal(l), (b, v) -> act(s, (sp, p) -> { if (v) t.accept(sp, p); else f.accept(p); })));}
    private void func(int x, int y, int w, String label, boolean value, Consumer<Puppet> t, Consumer<Puppet> f) {addRenderableWidget(CycleButton.onOffBuilder(value).create(x, y, w, 20, Component.literal(label), (b, v) -> act(s, (sp, p) -> { if (v) t.accept(p); else f.accept(p); })));}
    private void pstg(int x, int y, int w, String label, boolean value, Setter setter) {addRenderableWidget(CycleButton.onOffBuilder(value).create(x, y, w, 20, Component.literal(label), (b, v) -> act(s, (sp, p) -> setter.set(p, v))));}
    private Puppet ppt(String name) {return s().getPlayerList().getPlayerByName(name) instanceof Puppet p ? p : null;}
    private MinecraftServer s() { return mc.getSingleplayerServer(); }
    @Override public boolean isPauseScreen() {return false;}
}
