/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.Cancelable;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus.Internal;

public class SystemMessageReceivedEvent extends Event implements net.neoforged.bus.api.ICancellableEvent {
   private Component message;
   private final boolean overlay;

   @Internal
   public SystemMessageReceivedEvent(Component message, boolean overlay) {
      this.message = message;
      this.overlay = overlay;
   }

   public boolean isOverlay() {
      return this.overlay;
   }

   public Component getMessage() {
      return this.message;
   }

   public void setMessage(Component message) {
      this.message = message;
   }
}
