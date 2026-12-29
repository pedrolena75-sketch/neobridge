/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.conditions;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface IConditionBuilder {
   default ICondition and(ICondition... values) {
      return new NeoForgeConditions.AndCondition(List.of(values));
   }

   default ICondition FALSE() {
      return NeoForgeConditions.FalseCondition.INSTANCE;
   }

   default ICondition TRUE() {
      return NeoForgeConditions.TrueCondition.INSTANCE;
   }

   default ICondition not(ICondition value) {
      return new NotCondition(value);
   }

   default ICondition or(ICondition... values) {
      return new NeoForgeConditions.OrCondition(List.of(values));
   }

   default ICondition itemExists(String namespace, String path) {
      return new NeoForgeConditions.ItemExistsCondition(namespace, path);
   }

   default ICondition modLoaded(String modid) {
      return new ModLoadedCondition(modid);
   }

   default ICondition tagEmpty(TagKey<Item> tag) {
      return new TagEmptyCondition(tag);
   }

   default ICondition tagEmpty(ResourceLocation tag) {
      return new TagEmptyCondition<>(TagKey.create(net.minecraft.core.registries.Registries.ITEM, tag));
   }
}
