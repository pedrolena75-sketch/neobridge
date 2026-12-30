/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.network;

import java.util.function.Consumer;
import net.minecraft.network.Connection;
import net.minecraft.server.network.ConfigurationTask;
import net.neoforged.bus.api.Event;

public class GatherLoginConfigurationTasksEvent extends Event {
   private final Connection connection;
   private final Consumer<ConfigurationTask> add;

   public GatherLoginConfigurationTasksEvent(Connection connection, Consumer<ConfigurationTask> add) {
      this.connection = connection;
      this.add = add;
   }

   public Connection getConnection() {
      return this.connection;
   }

   public void addTask(ConfigurationTask task) {
      this.add.accept(task);
   }
}
