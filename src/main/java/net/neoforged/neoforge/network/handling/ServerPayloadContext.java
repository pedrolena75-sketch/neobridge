/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ServerCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ConfigurationTask.Type;
import net.minecraft.server.network.ServerPlayerConnection;
import org.jetbrains.annotations.ApiStatus;

/**
 * Aparado para o 1.21.4, pela mesma razao que o ClientPayloadContext ao lado.
 *
 * A ponte nao constroi esta classe: usa a sua, em dev.neobridge.network.ServerPayloadContext.
 * O player() aqui nao precisa de remendo nenhum -- o ServerPlayerConnection.getPlayer() e do
 * vanilla. O enqueueWork e que corre a tarefa na hora em vez de a por na fila do fio principal.
 */
@ApiStatus.Internal
public record ServerPayloadContext(net.neoforged.neoforge.common.extensions.ICommonPacketListener listener, ResourceLocation payloadId) implements IPayloadContext {
    @Override
    public void handle(CustomPacketPayload payload) {}

    @Override
    public CompletableFuture<Void> enqueueWork(Runnable task) {
        task.run();
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
        return CompletableFuture.completedFuture(task.get());
    }

    @Override
    public void finishCurrentTask(Type type) {}

    @Override
    public PacketFlow flow() {
        return PacketFlow.SERVERBOUND;
    }

    @Override
    public ServerPlayer player() {
        return listener instanceof ServerPlayerConnection conn ? conn.getPlayer() : null;
    }
   
   // Gerado para o 1.21.4: o ServerPayloadContext so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public void disconnect(net.minecraft.network.chat.Component razao) {
   }
   
   // Gerado para o 1.21.4, pelo mesmo motivo do metodo acima.
   public void reply(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
   }
}
