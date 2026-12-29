/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import org.apache.commons.lang3.ArrayUtils;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterKeyMappingsEvent extends Event implements IModBusEvent {
   private final Options options;

   public RegisterKeyMappingsEvent(Options options) {
      this.options = options;
   }

   public void register(KeyMapping key) {
      if (!ArrayUtils.contains(this.options.keyMappings, key)) {
         this.options.keyMappings = ArrayUtils.add(this.options.keyMappings, key);
         // o ecra das teclas ordena por esta tabela e nao aceita categorias que la nao estejam
         KeyMapping.CATEGORY_SORT_ORDER.putIfAbsent(key.getCategory(), KeyMapping.CATEGORY_SORT_ORDER.size() + 1);
      }
   }
}
