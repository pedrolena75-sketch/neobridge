package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

/** As condicoes padrao do NeoForge (neoforge:mod_loaded, neoforge:not, ...). */
public final class NeoForgeConditions {
   private NeoForgeConditions() {
   }

   public static boolean modLoaded(String modId) {
      return ModList.get().isLoaded(modId) || FabricLoader.getInstance().isModLoaded(modId);
   }

   public static void register() {
      reg("and", AndCondition.CODEC);
      reg("or", OrCondition.CODEC);
      reg("not", NotCondition.CODEC);
      reg("true", TrueCondition.CODEC);
      reg("false", FalseCondition.CODEC);
      reg("mod_loaded", ModLoadedCondition.CODEC);
      reg("item_exists", ItemExistsCondition.CODEC);
      reg("tag_empty", TagEmptyCondition.CODEC);
   }

   private static void reg(String name, MapCodec<? extends ICondition> codec) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neoforge", name);
      if (!net.neoforged.neoforge.registries.NeoForgeRegistries.CONDITION_SERIALIZERS.containsKey(id)) {
         net.minecraft.core.Registry.register(net.neoforged.neoforge.registries.NeoForgeRegistries.CONDITION_SERIALIZERS, id, codec);
      }
   }

}
