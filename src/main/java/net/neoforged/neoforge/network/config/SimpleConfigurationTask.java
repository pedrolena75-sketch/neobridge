/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.config;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.network.ConfigurationTask;
import net.minecraft.server.network.ConfigurationTask.Type;

public class SimpleConfigurationTask implements ConfigurationTask {
   private final Type type;
   private final Consumer<ConfigurationTaskContext> task;

   public SimpleConfigurationTask(Type type, Consumer<ConfigurationTaskContext> task) {
      this.type = type;
      this.task = task;
   }

   public SimpleConfigurationTask(Type type, Runnable task) {
      this(type, c -> task.run());
   }

   public void start(ConfigurationTaskContext ctx) {
      this.task.accept(ctx);
      ctx.finish(this.type());
   }

   @Override
   public void start(Consumer<Packet<?>> send) {
      throw new IllegalStateException("This should never be called");
   }

   @Override
   public Type type() {
      return this.type;
   }
}
