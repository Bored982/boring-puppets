package org.bored.ppt.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class Entries extends Button {
    private final Minecraft mc = Minecraft.getInstance();
    private final String n;
    private final boolean v;

    public Entries(int x, int y, int w, int h, String n, boolean v, OnPress o) {
        super(x, y, w, h, Component.literal(n), o, DEFAULT_NARRATION);
        this.n = n;
        this.v = v;
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics gg, int mx, int my, float pt) {
        super.renderWidget(gg, mx, my, pt);
        if(v) gg.renderOutline(getX(), getY(), getWidth(), getHeight(), 0xFFFFFF55);
        ResourceLocation s = DefaultPlayerSkin.getDefaultSkin();
        if(mc.getConnection() != null) {PlayerInfo i = mc.getConnection().getPlayerInfo(n);if (i != null) s = i.getSkinLocation();}
        PlayerFaceRenderer.draw(gg, s, getX() + 4, getY() + (getHeight() - 12) / 2, 12);
    }

    @Override public void renderString(@NotNull GuiGraphics gg, @NotNull Font f, int c) {gg.drawString(f, getMessage(), getX() + 20, getY() + (getHeight() - 8) / 2, v ? 0xFFFF55 : c);}
}