package net.neoforged.neoforge.client;

import com.google.common.collect.ImmutableList;
import dev.neobridge.NeoModManager;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.RecipeBookCategories;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.client.event.RegisterRecipeBookCategoriesEvent;

/** Separadores do livro de receitas registados pelos mods. */
public final class RecipeBookManager {
   private static final Map<RecipeBookCategories, ImmutableList<RecipeBookCategories>> AGGREGATES = new LinkedHashMap<>();
   private static final Map<RecipeBookType, ImmutableList<RecipeBookCategories>> TYPES = new HashMap<>();
   private static final Map<RecipeType<?>, Function<RecipeHolder<?>, RecipeBookCategories>> LOOKUPS = new HashMap<>();

   private RecipeBookManager() {
   }

   public static void init() {
      NeoModManager.postToAll(c -> new RegisterRecipeBookCategoriesEvent(AGGREGATES, TYPES, LOOKUPS), "registrar categorias do livro de receitas");
   }

   public static RecipeBookCategories neobridge$find(RecipeHolder<?> recipe) {
      Function<RecipeHolder<?>, RecipeBookCategories> lookup = LOOKUPS.get(recipe.value().getType());
      return lookup == null ? null : lookup.apply(recipe);
   }

   public static <T extends Recipe<?>> RecipeBookCategories findCategories(RecipeType<T> type, RecipeHolder<T> recipe) {
      Function<RecipeHolder<?>, RecipeBookCategories> lookup = LOOKUPS.get(type);
      return lookup == null ? null : lookup.apply(recipe);
   }

   public static Map<RecipeBookCategories, List<RecipeBookCategories>> getAggregateCategories() {
      if (AGGREGATES.isEmpty()) {
         return RecipeBookCategories.AGGREGATE_CATEGORIES;
      }

      Map<RecipeBookCategories, List<RecipeBookCategories>> all = new LinkedHashMap<>(RecipeBookCategories.AGGREGATE_CATEGORIES);
      all.putAll(AGGREGATES);
      return Collections.unmodifiableMap(all);
   }

   public static List<RecipeBookCategories> getCustomCategoriesOrEmpty(RecipeBookType type) {
      return TYPES.getOrDefault(type, ImmutableList.of());
   }
}
