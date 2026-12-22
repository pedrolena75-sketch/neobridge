package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.util.NeoForgeExtraCodecs;
import org.jetbrains.annotations.Nullable;

/** Um ingrediente e uma quantidade. As receitas do Mekanism sao feitas disto. */
public final class SizedIngredient {
   public static final Codec<SizedIngredient> FLAT_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            // o vanilla nao tem o MAP_CODEC_NONEMPTY do NeoForge: o Ingredient le o mesmo objeto, e ignora o "count"
            MapCodec.<Ingredient>assumeMapUnsafe(Ingredient.CODEC_NONEMPTY).forGetter(SizedIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(SizedIngredient::count)
         )
         .apply(instance, SizedIngredient::new)
   );
   public static final Codec<SizedIngredient> NESTED_CODEC = RecordCodecBuilder.create(
      instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(SizedIngredient::ingredient),
            NeoForgeExtraCodecs.optionalFieldAlwaysWrite(ExtraCodecs.POSITIVE_INT, "count", 1).forGetter(SizedIngredient::count)
         )
         .apply(instance, SizedIngredient::new)
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, SizedIngredient> STREAM_CODEC = StreamCodec.composite(
      Ingredient.CONTENTS_STREAM_CODEC, SizedIngredient::ingredient, ByteBufCodecs.VAR_INT, SizedIngredient::count, SizedIngredient::new
   );
   private final Ingredient ingredient;
   private final int count;
   @Nullable
   private ItemStack[] cachedStacks;

   public static SizedIngredient of(ItemLike item, int count) {
      return new SizedIngredient(Ingredient.of(item), count);
   }

   public static SizedIngredient of(TagKey<Item> tag, int count) {
      return new SizedIngredient(Ingredient.of(tag), count);
   }

   public SizedIngredient(Ingredient ingredient, int count) {
      if (count <= 0) {
         throw new IllegalArgumentException("Size must be positive");
      }

      this.ingredient = ingredient;
      this.count = count;
   }

   public Ingredient ingredient() {
      return this.ingredient;
   }

   public int count() {
      return this.count;
   }

   public boolean test(ItemStack stack) {
      return this.ingredient.test(stack) && stack.getCount() >= this.count;
   }

   public ItemStack[] getItems() {
      if (this.cachedStacks == null) {
         this.cachedStacks = Stream.of(this.ingredient.getItems()).map(s -> s.copyWithCount(this.count)).toArray(ItemStack[]::new);
      }

      return this.cachedStacks;
   }

   @Override
   public boolean equals(Object o) {
      return this == o || o instanceof SizedIngredient other && this.count == other.count && this.ingredient.equals(other.ingredient);
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.ingredient, this.count);
   }

   @Override
   public String toString() {
      return this.count + "x " + this.ingredient;
   }
}
