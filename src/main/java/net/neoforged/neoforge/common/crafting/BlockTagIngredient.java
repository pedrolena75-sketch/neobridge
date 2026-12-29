/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.crafting;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;
import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

public class BlockTagIngredient implements ICustomIngredient {
   public static final MapCodec<BlockTagIngredient> CODEC = TagKey.codec(Registries.BLOCK).xmap(BlockTagIngredient::new, BlockTagIngredient::getTag).fieldOf("tag");
   public static final IngredientType<BlockTagIngredient> TYPE = new IngredientType<>(CODEC);
   protected final TagKey<Block> tag;

   public BlockTagIngredient(TagKey<Block> tag) {
      this.tag = tag;
   }

   @Override
   public Stream<ItemStack> getItems() {
      return BuiltInRegistries.BLOCK.get(this.tag).stream().flatMap(set -> set.stream()).map(h -> new ItemStack(h.value())).filter(s -> !s.is(Items.AIR));
   }

   @Override
   public boolean test(ItemStack stack) {
      return stack.getItem() instanceof BlockItem item && item.getBlock().builtInRegistryHolder().is(this.tag);
   }

   public TagKey<Block> getTag() {
      return this.tag;
   }

   @Override
   public boolean isSimple() {
      return false;
   }

   @Override
   public IngredientType<?> getType() {
      return TYPE;
   }

    @Nullable
    protected HolderSet<Item> items;

    protected HolderSet<Item> dissolve() {
        if (items == null) {
            List<Holder<Item>> list = new ArrayList<>();
            for (Holder<Block> block : BuiltInRegistries.BLOCK.getTagOrEmpty(tag)) {
                var item = block.value().asItem();
                if (item != Items.AIR) {
                    list.add(item.builtInRegistryHolder());
                }
            }

            items = HolderSet.direct(list);
        }
        return items;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BlockTagIngredient that)) return false;
        return tag.equals(that.tag);
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }
}
