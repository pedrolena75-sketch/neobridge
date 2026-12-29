/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** Componentes por omissao dos itens, pelo evento equivalente da Fabric API. O Mekanism poe assim a energia e os tanques. */
public final class ModifyDefaultComponentsEvent extends Event implements IModBusEvent {
   private final DefaultItemComponentEvents.ModifyContext context;

   public ModifyDefaultComponentsEvent(DefaultItemComponentEvents.ModifyContext context) {
      this.context = context;
   }

   public void modify(ItemLike item, Consumer<DataComponentPatch.Builder> patch) {
      DataComponentPatch.Builder builder = DataComponentPatch.builder();
      patch.accept(builder);
      DataComponentPatch built = builder.build();
      if (!built.isEmpty()) {
         this.context.modify(item.asItem(), components -> built.entrySet().forEach(e -> set(components, e.getKey(), e.getValue().orElse(null))));
      }
   }

   @SuppressWarnings("unchecked")
   private static <T> void set(net.minecraft.core.component.DataComponentMap.Builder components, DataComponentType<T> type, Object value) {
      components.set(type, (T)value);
   }

   public void modifyMatching(Predicate<? super Item> predicate, Consumer<DataComponentPatch.Builder> patch) {
      this.getAllItems().filter(predicate).forEach(item -> this.modify(item, patch));
   }

   public Stream<Item> getAllItems() {
      return BuiltInRegistries.ITEM.stream();
   }
}
