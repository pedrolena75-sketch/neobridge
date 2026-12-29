/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.configuration;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.payload.FeatureFlagAcknowledgePayload;
import net.neoforged.neoforge.network.payload.FeatureFlagDataPayload;

/**
 * Aparado para o 1.21.4, pela mesma razao que o CheckExtensibleEnums ao lado: a tarefa original compara
 * as feature flags dos mods dos dois lados e desliga a ligacao quando faltam, usando membros que o
 * NeoForge remenda no listener e que no Fabric nao existem.
 *
 * Fica a forma publica para os mods a encontrarem. Os corpos nao fazem nada.
 */
public record CheckFeatureFlags(ServerConfigurationPacketListener listener) implements ConfigurationTask {
    public static final Type TYPE = new Type("neoforge:check_feature_flags");

    @Override
    public void start(Consumer<Packet<?>> packetSender) {}

    public static void handleClientboundPayload(FeatureFlagDataPayload payload, IPayloadContext context) {}

    public static void handleServerboundPayload(@SuppressWarnings("unused") FeatureFlagAcknowledgePayload payload, IPayloadContext context) {}

    public static boolean handleVanillaServerConnection(ClientConfigurationPacketListener listener) {
        return true;
    }

    @Override
    public Type type() {
        return TYPE;
    }
}
