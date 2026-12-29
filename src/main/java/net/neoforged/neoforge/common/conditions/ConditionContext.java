package net.neoforged.neoforge.common.conditions;

import java.util.Collection;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagManager;

/** As tags do datapack que se esta a carregar, mesmo antes de o jogo as ligar aos registos. */
public class ConditionContext implements ICondition.IContext {
   private final TagManager tagManager;

   public ConditionContext(TagManager tagManager) {
      this.tagManager = tagManager;
   }

   @Override
   @SuppressWarnings({"unchecked", "rawtypes"})
   public <T> Map<ResourceLocation, Collection<Holder<T>>> getAllTags(ResourceKey<? extends Registry<T>> registry) {
      for (TagManager.LoadResult<?> loaded : this.tagManager.getResult()) {
         if (loaded.key() == registry) {
            return (Map)loaded.tags();
         }
      }

      return Map.of();
   }
}
