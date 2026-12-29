package dev.neobridge.compat;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.BlockTagIngredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Ingredientes customizados do NeoForge (ICustomIngredient) embrulhados como CustomIngredient do Fabric, com um
 * serializador Fabric por IngredientType (mesmo id do registro neoforge:ingredient_serializer).
 */
public final class CustomIngredientBridge {
   private static final Map<IngredientType<?>, CustomIngredientBridge.Serializer> SERIALIZERS = new ConcurrentHashMap<>();

   private CustomIngredientBridge() {
   }

   public static void registerBuiltins() {
      builtin("block_tag", BlockTagIngredient.TYPE);
      builtin("compound", net.neoforged.neoforge.common.crafting.CompoundIngredient.TYPE);
      builtin("components", net.neoforged.neoforge.common.crafting.DataComponentIngredient.TYPE);
      builtin("difference", net.neoforged.neoforge.common.crafting.DifferenceIngredient.TYPE);
      builtin("intersection", net.neoforged.neoforge.common.crafting.IntersectionIngredient.TYPE);
      builtin("custom_display", net.neoforged.neoforge.common.crafting.CustomDisplayIngredient.TYPE);
   }

   private static void builtin(String name, IngredientType<?> type) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neoforge", name);
      if (!NeoForgeRegistries.INGREDIENT_TYPES.containsKey(id)) {
         Registry.register(NeoForgeRegistries.INGREDIENT_TYPES, id, type);
      }
   }

   /**
    * Um serializador Fabric para cada tipo de ingrediente que os mods registaram (ex.: draconicevolution:stack), logo
    * depois dos registos. A leitura das receitas procura-o pelo id, e a lista que o cliente anuncia ao servidor tambem;
    * criado so ao escrever o primeiro ingrediente, as receitas com esse tipo falhavam ("Unknown custom ingredient
    * serializer").
    */
   public static void registerAll() {
      NeoForgeRegistries.INGREDIENT_TYPES.forEach(CustomIngredientBridge::serializer);
   }

   public static Ingredient toVanilla(ICustomIngredient ingredient) {
      return new CustomIngredientBridge.Adapter(ingredient).toVanilla();
   }

   public static ICustomIngredient getCustomIngredient(Ingredient ingredient) {
      CustomIngredient custom = ingredient.getCustomIngredient();
      return custom instanceof CustomIngredientBridge.Adapter adapter ? adapter.ingredient : null;
   }

   public static boolean isSimple(Ingredient ingredient) {
      ICustomIngredient custom = getCustomIngredient(ingredient);
      return custom == null ? ingredient.getCustomIngredient() == null : custom.isSimple();
   }

   public static boolean isCustom(Ingredient ingredient) {
      return ingredient.getCustomIngredient() != null;
   }

   public static boolean hasNoItems(Ingredient ingredient) {
      return ingredient.items().findAny().isEmpty();
   }

   static synchronized CustomIngredientBridge.Serializer serializer(IngredientType<?> type) {
      return SERIALIZERS.computeIfAbsent(type, t -> {
         ResourceLocation id = NeoForgeRegistries.INGREDIENT_TYPES.getKey(t);
         if (id == null) {
            id = ResourceLocation.fromNamespaceAndPath("neobridge", "unregistered_" + Integer.toHexString(System.identityHashCode(t)));
         }

         CustomIngredientBridge.Serializer s = new CustomIngredientBridge.Serializer(id, t);
         if (CustomIngredientSerializer.get(id) == null) {
            CustomIngredientSerializer.register(s);
         }

         return s;
      });
   }

   static final class Adapter implements CustomIngredient {
      final ICustomIngredient ingredient;

      Adapter(ICustomIngredient ingredient) {
         this.ingredient = ingredient;
      }

      @Override
      public boolean test(ItemStack stack) {
         return this.ingredient.test(stack);
      }

      @Override
      public Stream<Holder<Item>> getMatchingItems() {
         return this.ingredient.items();
      }

      @Override
      public net.minecraft.world.item.crafting.display.SlotDisplay toDisplay() {
         return this.ingredient.display();
      }

      @Override
      public boolean requiresTesting() {
         return !this.ingredient.isSimple();
      }

      @Override
      public CustomIngredientSerializer<?> getSerializer() {
         return serializer(this.ingredient.getType());
      }
   }

   @SuppressWarnings({"unchecked", "rawtypes"})
   static final class Serializer implements CustomIngredientSerializer<CustomIngredientBridge.Adapter> {
      private final ResourceLocation id;
      private final MapCodec<CustomIngredientBridge.Adapter> codec;
      private final StreamCodec<RegistryFriendlyByteBuf, CustomIngredientBridge.Adapter> streamCodec;

      Serializer(ResourceLocation id, IngredientType type) {
         this.id = id;
         MapCodec<ICustomIngredient> inner = (MapCodec<ICustomIngredient>)type.codec();
         this.codec = inner.xmap(CustomIngredientBridge.Adapter::new, a -> a.ingredient);
         StreamCodec<RegistryFriendlyByteBuf, ICustomIngredient> stream = (StreamCodec<RegistryFriendlyByteBuf, ICustomIngredient>)type.streamCodec();
         this.streamCodec = stream.map(CustomIngredientBridge.Adapter::new, a -> a.ingredient);
      }

      @Override
      public ResourceLocation getIdentifier() {
         return this.id;
      }

      @Override
      public MapCodec<CustomIngredientBridge.Adapter> getCodec() {
         return this.codec;
      }

      @Override
      public StreamCodec<RegistryFriendlyByteBuf, CustomIngredientBridge.Adapter> getPacketCodec() {
         return this.streamCodec;
      }
   }
}
