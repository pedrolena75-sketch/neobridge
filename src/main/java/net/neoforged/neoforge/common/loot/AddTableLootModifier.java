/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.loot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** Junta ao loot o resultado de outra tabela ("neoforge:add_table" nos datapacks). */
public class AddTableLootModifier extends LootModifier {
   public static final MapCodec<AddTableLootModifier> CODEC = RecordCodecBuilder.mapCodec(
      i -> LootModifier.codecStart(i)
         .and(ResourceKey.codec(Registries.LOOT_TABLE).fieldOf("table").forGetter(AddTableLootModifier::table))
         .apply(i, AddTableLootModifier::new)
   );
   private final ResourceKey<LootTable> table;

   public AddTableLootModifier(LootItemCondition[] conditions, ResourceKey<LootTable> table) {
      super(conditions);
      this.table = table;
   }

   public ResourceKey<LootTable> table() {
      return this.table;
   }

   @Override
   protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
      // a versao Raw nao volta a passar pelos modificadores, senao isto chamava-se a si mesmo
      context.getResolver()
         .get(this.table)
         .ifPresent(extra -> extra.value().getRandomItemsRaw(context, LootTable.createStackSplitter(context.getLevel(), generatedLoot::add)));
      return generatedLoot;
   }

   @Override
   public MapCodec<? extends IGlobalLootModifier> codec() {
      return CODEC;
   }
}
