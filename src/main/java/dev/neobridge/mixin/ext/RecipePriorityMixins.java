package dev.neobridge.mixin.ext;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import java.util.Comparator;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.common.crafting.RecipePriorityManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** data/neoforge/recipe_priorities.json: quando duas receitas servem, ganha a de maior prioridade. */
public final class RecipePriorityMixins {
   private RecipePriorityMixins() {
   }

   @Mixin(RecipeMap.class)
   public interface ByType {
      @Mutable
      @Accessor("byType")
      void neobridge$byType(Multimap<RecipeType<?>, RecipeHolder<?>> byType);
   }

   @Mixin(RecipeManager.class)
   public abstract static class Order {
      @Shadow
      private RecipeMap recipes;
      @Unique
      private Object2IntMap<ResourceKey<Recipe<?>>> neobridge$priorities = Object2IntMaps.emptyMap();

      public void setPriorityMap(Object2IntMap<ResourceKey<Recipe<?>>> priorities) {
         this.neobridge$priorities = priorities;
      }

      @Inject(
         method = "prepare(Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)Lnet/minecraft/world/item/crafting/RecipeMap;",
         at = @At("HEAD")
      )
      private void neobridge$load(ResourceManager resources, ProfilerFiller profiler, CallbackInfoReturnable<RecipeMap> cir) {
         this.neobridge$priorities = RecipePriorityManager.neobridge$load(resources);
      }

      @Inject(method = "finalizeRecipeLoading", at = @At("HEAD"))
      private void neobridge$order(FeatureFlagSet features, CallbackInfo ci) {
         if (!this.neobridge$priorities.isEmpty()) {
            Comparator<RecipeHolder<?>> priority = Comparator.comparingInt(recipe -> this.neobridge$priorities.getOrDefault(recipe.id(), 0));
            ImmutableMultimap.Builder<RecipeType<?>, RecipeHolder<?>> byType = ImmutableMultimap.builder();
            this.recipes.values().stream().sorted(priority.reversed()).forEach(recipe -> byType.put(recipe.value().getType(), recipe));
            ((ByType)this.recipes).neobridge$byType(byType.build());
         }
      }
   }
}
