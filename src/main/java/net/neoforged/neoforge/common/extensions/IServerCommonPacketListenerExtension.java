/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.jetbrains.annotations.Nullable;

/**
 * Extension interface for {@link ServerCommonPacketListener}
 */
public interface IServerCommonPacketListenerExtension extends ICommonPacketListener {
    /**
     * {@inheritDoc}
     */
    @Override
    default void send(CustomPacketPayload payload) {
        this.send(new ClientboundCustomPayloadPacket(payload));
    }

    /**
     * Sends a packet to the client of this listener.
     *
     * @param listener An optional callback for when the payload is sent
     */
    // no NeoForge estes sao abstratos e o jogo cumpre-os; aqui o jogo a serio tem outros nomes, por isso encaminham
    private net.minecraft.server.network.ServerCommonPacketListenerImpl impl() {
        return (net.minecraft.server.network.ServerCommonPacketListenerImpl) (Object) this;
    }

    @Override
    default void send(Packet<?> packet) {
        impl().send(packet);
    }

    default void send(Packet<?> packet, @Nullable PacketSendListener listener) {
        impl().send(packet, listener);
    }

    @Override
    default void disconnect(net.minecraft.network.chat.Component reason) {
        impl().disconnect(reason);
    }

    @Override
    default net.minecraft.network.Connection getConnection() {
        return impl().connection;
    }

    @Override
    default net.minecraft.util.thread.ReentrantBlockableEventLoop<?> getMainThreadEventLoop() {
        return impl().server;
    }

    @Override
    default net.neoforged.neoforge.network.connection.ConnectionType getConnectionType() {
        return net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE;
    }

    /**
     * Sends a payload to the client of this listener.
     *
     * @param listener An optional callback for when the payload is sent
     */
    default void send(CustomPacketPayload payload, @Nullable PacketSendListener listener) {
        this.send(new ClientboundCustomPayloadPacket(payload), listener);
    }
}
