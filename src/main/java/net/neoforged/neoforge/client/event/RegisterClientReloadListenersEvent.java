/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.event;

import dev.neobridge.bridge.CompositeReloadListener;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterClientReloadListenersEvent extends Event implements IModBusEvent {
   private static final AtomicInteger COUNTER = new AtomicInteger();

   public RegisterClientReloadListenersEvent() {
   }

   public RegisterClientReloadListenersEvent(ReloadableResourceManager resourceManager) {
   }

   public void registerReloadListener(PreparableReloadListener listener) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neobridge", "client_reload_" + COUNTER.incrementAndGet());
      ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new CompositeReloadListener(id, () -> List.of(listener)));
   }
}
