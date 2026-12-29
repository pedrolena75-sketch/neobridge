/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;

/**
 * O contexto da API antiga do Forge, a do {@link NetworkRegistry#newSimpleChannel}. O Forge 1.21.1 ainda a traz, e a
 * documentacao dele ainda e esta, por isso ha mods a usa-la. Por dentro e o mesmo contexto do {@link CustomPayloadEvent}.
 */
public class NetworkEvent {
   protected NetworkEvent() {
   }

   public static class Context {
      private final CustomPayloadEvent.Context delegate;

      public Context(CustomPayloadEvent.Context delegate) {
         this.delegate = delegate;
      }

      public ServerPlayer getSender() {
         return this.delegate.getSender();
      }

      public boolean isServerSide() {
         return this.delegate.isServerSide();
      }

      public boolean isClientSide() {
         return this.delegate.isClientSide();
      }

      public NetworkDirection getDirection() {
         return this.delegate.getDirection();
      }

      public Connection getNetworkManager() {
         return this.delegate.getConnection();
      }

      public Connection getConnection() {
         return this.delegate.getConnection();
      }

      public void setPacketHandled(boolean handled) {
         this.delegate.setPacketHandled(handled);
      }

      public boolean getPacketHandled() {
         return this.delegate.getPacketHandled();
      }

      public CompletableFuture<Void> enqueueWork(Runnable task) {
         return this.delegate.enqueueWork(task);
      }

      public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
         return this.delegate.enqueueWork(task);
      }

      public CustomPayloadEvent.Context neobridge$delegate() {
         return this.delegate;
      }
   }
}
