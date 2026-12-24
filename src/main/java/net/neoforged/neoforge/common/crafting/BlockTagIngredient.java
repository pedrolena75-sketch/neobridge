package net.neoforged.neoforge.common.crafting;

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
      return (Stream<ItemStack>)dev.neobridge.runtime.LateLink.stub(Stream.class, this, BlockTagIngredient.class, "net/neoforged/neoforge/common/crafting/BlockTagIngredient", "getItems");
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
}
