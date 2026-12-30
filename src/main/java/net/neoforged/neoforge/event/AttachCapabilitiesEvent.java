/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;

/**
 * O evento do Forge para pendurar capabilities em objetos de outros (um ItemStack, um BlockEntity vanilla, ...). O
 * NeoBridge dispara-o a primeira vez que alguem pergunta por uma capability desse objeto, e guarda o que foi pendurado.
 */
public class AttachCapabilitiesEvent<T> extends net.neoforged.bus.api.GenericEvent<T> {
   private final Class<T> type;
   private final T object;
   private final Map<ResourceLocation, ICapabilityProvider> providers = new LinkedHashMap<>();

   public AttachCapabilitiesEvent(Class<T> type, T object) {
      super(type);
      this.type = type;
      this.object = object;
   }

   public Class<T> getType() {
      return this.type;
   }

   public T getObject() {
      return this.object;
   }

   public void addCapability(ResourceLocation key, ICapabilityProvider provider) {
      if (this.providers.putIfAbsent(key, provider) != null) {
         throw new IllegalStateException("Ja existe uma capability com a chave " + key);
      }
   }

   public Map<ResourceLocation, ICapabilityProvider> getCapabilities() {
      return Collections.unmodifiableMap(this.providers);
   }

   /** Usado pelo NeoBridge depois de disparar o evento. */
   public java.util.List<ICapabilityProvider> neobridge$providers() {
      return java.util.List.copyOf(this.providers.values());
   }
}
