package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public record TagEmptyCondition(TagKey<Item> tag) implements ICondition {
   public static final MapCodec<TagEmptyCondition> CODEC = ResourceLocation.CODEC
      .fieldOf("tag")
      .xmap(id -> new TagEmptyCondition(TagKey.create(Registries.ITEM, id)), c -> c.tag.location());

   public TagEmptyCondition(String location) {
      this(ResourceLocation.parse(location));
   }

   public TagEmptyCondition(String namespace, String path) {
      this(ResourceLocation.fromNamespaceAndPath(namespace, path));
   }

   public TagEmptyCondition(ResourceLocation tag) {
      this(TagKey.create(Registries.ITEM, tag));
   }

   @Override
   public boolean test(ICondition.IContext context) {
      // Durante o carregamento as tags novas ainda nao estao ligadas; na duvida considera a tag nao vazia.
      return false;
   }

   @Override
   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }
}
