/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.handling;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.ClientCommonPacketListener;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.ConfigurationTask.Type;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.ApiStatus;

/**
 * Aparado para o 1.21.4. O original encaminha o payload e a tarefa pelo listener, usando
 * getMainThreadEventLoop e finishCurrentTask -- membros que o NeoForge remenda no
 * ClientCommonPacketListener e que no Fabric nao existem.
 *
 * A ponte nao constroi esta classe: usa a sua, em dev.neobridge.client.ClientPayloadContext.
 * Esta fica so para os mods que refiram o tipo. O enqueueWork corre a tarefa na hora, no fio
 * de quem chama, em vez de a por na fila do fio principal -- se algum dia alguem a construir,
 * e essa a diferenca de comportamento que conta.
 */
@ApiStatus.Internal
public record ClientPayloadContext(net.neoforged.neoforge.common.extensions.ICommonPacketListener listener, ResourceLocation payloadId) implements IPayloadContext {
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
        return PacketFlow.CLIENTBOUND;
    }

    @Override
    public Player player() {
        return Minecraft.getInstance().player;
    }
   
   // Gerado para o 1.21.4: o ClientPayloadContext so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public void disconnect(net.minecraft.network.chat.Component razao) {
   }
   
   // Gerado para o 1.21.4, pelo mesmo motivo do metodo acima.
   public void reply(net.minecraft.network.protocol.common.custom.CustomPacketPayload payload) {
   }
}
