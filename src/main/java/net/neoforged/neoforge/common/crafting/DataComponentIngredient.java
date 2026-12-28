package net.neoforged.neoforge.common.crafting;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Arrays;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

/** Itens com certos componentes. Estrito: os componentes tem de ser exatamente estes; senao chega que os tenha. */
public class DataComponentIngredient implements ICustomIngredient {
   public static final MapCodec<DataComponentIngredient> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            RegistryCodecs.homogeneousList(Registries.ITEM).fieldOf("items").forGetter(DataComponentIngredient::items),
            DataComponentPredicate.CODEC.fieldOf("components").forGetter(DataComponentIngredient::components),
            Codec.BOOL.optionalFieldOf("strict", false).forGetter(DataComponentIngredient::isStrict)
         )
         .apply(i, DataComponentIngredient::new)
   );
   public static final IngredientType<DataComponentIngredient> TYPE = new IngredientType<>(CODEC);
   private final HolderSet<Item> items;
   private final DataComponentPredicate components;
   private final boolean strict;
   private final ItemStack[] stacks;

   public DataComponentIngredient(HolderSet<Item> items, DataComponentPredicate components, boolean strict) {
      this.items = items;
      this.components = components;
      this.strict = strict;
      this.stacks = items.stream().map(h -> new ItemStack(h, 1, components.asPatch())).toArray(ItemStack[]::new);
   }

   @Override
   public boolean test(ItemStack stack) {
      return this.strict
         ? Arrays.stream(this.stacks).anyMatch(s -> ItemStack.isSameItemSameComponents(s, stack))
         : this.items.contains(stack.getItemHolder()) && this.components.test(stack);
   }

   @Override
   public Stream<ItemStack> getItems() {
      return Stream.of(this.stacks);
   }

   @Override
   public boolean isSimple() {
      return false;
   }

   @Override
   public IngredientType<?> getType() {
      return TYPE;
   }

   public HolderSet<Item> items() {
      return this.items;
   }

   public DataComponentPredicate components() {
      return this.components;
   }

   public boolean isStrict() {
      return this.strict;
   }

   public static Ingredient of(boolean strict, ItemStack stack) {
      return of(strict, stack.getComponents(), stack.getItem());
   }

   public static <T> Ingredient of(boolean strict, DataComponentType<? super T> type, T value, ItemLike... items) {
      return of(strict, DataComponentPredicate.builder().expect(type, value).build(), items);
   }

   public static <T> Ingredient of(boolean strict, Supplier<? extends DataComponentType<? super T>> type, T value, ItemLike... items) {
      return of(strict, type.get(), value, items);
   }

   public static Ingredient of(boolean strict, DataComponentMap components, ItemLike... items) {
      return of(strict, DataComponentPredicate.allOf(components), items);
   }

   @SafeVarargs
   public static Ingredient of(boolean strict, DataComponentMap components, Holder<Item>... items) {
      return of(strict, DataComponentPredicate.allOf(components), items);
   }

   public static Ingredient of(boolean strict, DataComponentMap components, HolderSet<Item> items) {
      return of(strict, DataComponentPredicate.allOf(components), items);
   }

   @SafeVarargs
   public static Ingredient of(boolean strict, DataComponentPredicate components, Holder<Item>... items) {
      return of(strict, components, HolderSet.direct(items));
   }

   public static Ingredient of(boolean strict, DataComponentPredicate components, ItemLike... items) {
      return of(strict, components, HolderSet.direct(Arrays.stream(items).map(ItemLike::asItem).map(Item::builtInRegistryHolder).toList()));
   }

   public static Ingredient of(boolean strict, DataComponentPredicate components, HolderSet<Item> items) {
      return new DataComponentIngredient(items, components, strict).toVanilla();
   }
}
