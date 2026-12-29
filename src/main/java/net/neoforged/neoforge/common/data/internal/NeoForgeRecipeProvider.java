/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.packs.VanillaRecipeProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.util.ObfuscationReflectionHelper;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.common.crafting.DifferenceIngredient;
import org.jetbrains.annotations.Nullable;

public final class NeoForgeRecipeProvider extends VanillaRecipeProvider {
    private final InterceptingRecipeOutput output;

    private NeoForgeRecipeProvider(HolderLookup.Provider provider, InterceptingRecipeOutput output) {
        super(provider, output);
        this.output = output;
    }

    private void exclude(ItemLike item) {
        output.excludes.add(ResourceKey.create(Registries.RECIPE, BuiltInRegistries.ITEM.getKey(item.asItem())));
    }

    private void exclude(String name) {
        output.excludes.add(ResourceKey.create(Registries.RECIPE, ResourceLocation.parse(name)));
    }

    private void replace(ItemLike item, TagKey<Item> tag) {
        output.replacements.put(item.asItem(), tag);
    }

    @Override
    public void buildRecipes() {
    }

    private static class InterceptingRecipeOutput implements RecipeOutput {
        private final HolderGetter<Item> items;
        private final RecipeOutput output;
        private final Map<Item, TagKey<Item>> replacements = new HashMap<>();
        private final Map<Item, Ingredient> specialReplacements = new HashMap<>();
        private final Set<ResourceKey<Recipe<?>>> excludes = new HashSet<>();

        private InterceptingRecipeOutput(HolderGetter<Item> items, RecipeOutput output) {
            this.items = items;
            this.output = output;
        }

        @Override
        public Advancement.Builder advancement() {
            return output.advancement();
        }

        @Override
        public void includeRootAdvancement() {
            // Let's not
        }

        // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
        // Fica como metodo proprio, para o nome nao sair da API.
        public void accept(ResourceKey<Recipe<?>> id, Recipe<?> recipe, @Nullable AdvancementHolder advancement, ICondition... conditions) {
            Recipe<?> modified = enhance(id, recipe);
            if (modified != null)
                dev.neobridge.compat.VanillaStatics.recipeAccept(output, id.location(), modified, null, conditions);
        }

        @Nullable
        private Recipe<?> enhance(ResourceKey<Recipe<?>> id, Recipe<?> vanilla) {
            if (vanilla instanceof ShapelessRecipe shapeless)
                return enhance(id, shapeless);
            if (vanilla instanceof ShapedRecipe shaped)
                return enhance(id, shaped);
            return null;
        }

        @Nullable
        private ShapelessRecipe enhance(ResourceKey<Recipe<?>> id, ShapelessRecipe vanilla) {
            List<Ingredient> ingredients = ObfuscationReflectionHelper.getPrivateValue(ShapelessRecipe.class, vanilla, "ingredients");
            boolean modified = false;
            for (int x = 0; x < ingredients.size(); x++) {
                Ingredient ing = enhance(id, ingredients.get(x));
                if (ing != null) {
                    ingredients.set(x, ing);
                    modified = true;
                }
            }
            return modified ? vanilla : null;
        }

        @Nullable
        private ShapedRecipe enhance(ResourceKey<Recipe<?>> id, ShapedRecipe vanilla) {
            ShapedRecipePattern pattern = ObfuscationReflectionHelper.getPrivateValue(ShapedRecipe.class, vanilla, "pattern");
            if (pattern == null) throw new IllegalStateException(ShapedRecipe.class.getName() + " has no field pattern");
            ShapedRecipePattern.Data data = ((Optional<ShapedRecipePattern.Data>) ObfuscationReflectionHelper.getPrivateValue(ShapedRecipePattern.class, pattern, "data")).orElseThrow(() -> new IllegalArgumentException("recipe " + id + " does not have pattern data"));
            Map<Character, Ingredient> ingredients = data.key();
            boolean modified = false;
            for (Character x : ingredients.keySet()) {
                Ingredient ing = enhance(id, ingredients.get(x));
                if (ing != null) {
                    ingredients.put(x, ing);
                    modified = true;
                }
            }
            return modified ? vanilla : null;
        }

        @Nullable
        private Ingredient enhance(ResourceKey<Recipe<?>> name, Ingredient vanilla) {
            if (excludes.contains(name))
                return null;

            return vanilla.values.unwrap().map(
                    tagKey -> null,
                    items -> {
                        if (items.size() == 1) {
                            var specialReplacement = specialReplacements.get(items.getFirst().value());
                            if (specialReplacement != null) {
                                return specialReplacement;
                            }

                            var replacement = replacements.get(items.getFirst().value());
                            if (replacement != null) {
                                return Ingredient.of(this.items.getOrThrow(replacement));
                            }
                        }

                        for (var holder : items) {
                            if (replacements.containsKey(holder.value())) {
                                throw new IllegalArgumentException("Cannot replace '%s' which is part of a multi-item ingredient.".formatted(holder.value()));
                            }
                        }
                        return null;
                    });
        }
       
       // Gerado para o 1.21.4: o InterceptingRecipeOutput so declarava a forma publica e este
       // metodo abstrato do supertipo ficou por implementar.
       public void accept(net.minecraft.resources.ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key, net.minecraft.world.item.crafting.Recipe<?> recipe, net.minecraft.advancements.AdvancementHolder advancement) {
       }
    }

    public static final class Runner extends RecipeProvider.Runner {
        public Runner(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider) {
            super(output, lookupProvider);
        }

        @Override
        protected RecipeProvider createRecipeProvider(HolderLookup.Provider lookupProvider, RecipeOutput output) {
            return new NeoForgeRecipeProvider(lookupProvider, new InterceptingRecipeOutput(lookupProvider.lookupOrThrow(Registries.ITEM), output));
        }

        @Override
        public String getName() {
            return "NeoForge recipes";
        }
    }
}
