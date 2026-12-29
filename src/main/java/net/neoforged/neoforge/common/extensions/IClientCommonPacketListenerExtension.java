/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.thread.ReentrantBlockableEventLoop;

/**
 * Extension interface for {@link ClientCommonPacketListener}
 */
public interface IClientCommonPacketListenerExtension extends ICommonPacketListener {
    // no NeoForge estes sao abstratos e o jogo cumpre-os; aqui o jogo a serio tem outros nomes, por isso encaminham
    private net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl impl() {
        return (net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl) (Object) this;
    }

    @Override
    default void send(net.minecraft.network.protocol.Packet<?> packet) {
        impl().send(packet);
    }

    @Override
    default net.minecraft.network.Connection getConnection() {
        return impl().connection;
    }

    @Override
    default net.neoforged.neoforge.network.connection.ConnectionType getConnectionType() {
        return net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    default void send(CustomPacketPayload payload) {
        this.send(new ServerboundCustomPayloadPacket(payload));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    default void disconnect(Component reason) {
        this.getConnection().disconnect(reason);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    default ReentrantBlockableEventLoop<?> getMainThreadEventLoop() {
        return Minecraft.getInstance();
    }
}
