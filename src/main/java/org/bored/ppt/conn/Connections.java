package org.bored.ppt.conn;

import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class Connections extends Connection {
    public Connections() {
        super(PacketFlow.SERVERBOUND);
        try {ObfuscationReflectionHelper.setPrivateValue(Connection.class, this, new EmbeddedChannel(), "f_129468_");}
        catch (Exception e) {throw new RuntimeException("Could not set channel on Connections", e);}
    }

    @Override public void send(@NotNull Packet<?> packet) {}

    @Override public void send(@NotNull Packet<?> packet, @Nullable PacketSendListener listener) {}

    @Override public void setReadOnly() {}

    @Override public void handleDisconnection() {}
}