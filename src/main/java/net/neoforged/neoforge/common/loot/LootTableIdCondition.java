/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.loot;

import com.mojang.serialization.MapCodec;
import dev.neobridge.loot.GlobalLootModifiers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public class LootTableIdCondition implements LootItemCondition {
   public static final ResourceLocation UNKNOWN_LOOT_TABLE = ResourceLocation.fromNamespaceAndPath("neoforge", "unknown_loot_table");
   public static final MapCodec<LootTableIdCondition> CODEC = ResourceLocation.CODEC.fieldOf("loot_table_id").xmap(LootTableIdCondition::new, c -> c.targetLootTableId);
   public static final LootItemConditionType LOOT_TABLE_ID = new LootItemConditionType(CODEC);
   private final ResourceLocation targetLootTableId;

   private LootTableIdCondition(ResourceLocation targetLootTableId) {
      this.targetLootTableId = targetLootTableId;
   }

   public static LootTableIdCondition.Builder builder(ResourceLocation targetLootTableId) {
      return new LootTableIdCondition.Builder(targetLootTableId);
   }

   @Override
   public LootItemConditionType getType() {
      return LOOT_TABLE_ID;
   }

   @Override
   public boolean test(LootContext context) {
      return this.targetLootTableId.equals(GlobalLootModifiers.currentTableId());
   }

   public static class Builder implements LootItemCondition.Builder {
      private final ResourceLocation targetLootTableId;

      public Builder(ResourceLocation targetLootTableId) {
         this.targetLootTableId = targetLootTableId;
      }

      @Override
      public LootItemCondition build() {
         return new LootTableIdCondition(this.targetLootTableId);
      }
   }
}
