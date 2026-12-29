package dev.neobridge.mixin.ext;

import com.google.common.base.CaseFormat;
import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.datafixers.util.Pair;
import net.minecraft.stats.RecipeBookSettings;
import net.minecraft.world.inventory.RecipeBookType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Os livros de receitas que os mods juntam ao RecipeBookType tambem guardam se estao abertos e filtrados. */
@Mixin(RecipeBookSettings.class)
abstract class RecipeBookSettingsMixin {
   @ModifyExpressionValue(
      method = "<clinit>",
      at = @At(
         value = "INVOKE",
         target = "Lcom/google/common/collect/ImmutableMap;of(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lcom/google/common/collect/ImmutableMap;"
      )
   )
   private static ImmutableMap<RecipeBookType, Pair<String, String>> neobridge$modTypes(ImmutableMap<RecipeBookType, Pair<String, String>> vanilla) {
      ImmutableMap.Builder<RecipeBookType, Pair<String, String>> all = ImmutableMap.<RecipeBookType, Pair<String, String>>builder().putAll(vanilla);
      for (RecipeBookType type : RecipeBookType.values()) {
         if (!vanilla.containsKey(type)) {
            String name = CaseFormat.UPPER_UNDERSCORE.to(CaseFormat.UPPER_CAMEL, type.name());
            all.put(type, Pair.of("is" + name + "GuiOpen", "is" + name + "FilteringCraftable"));
         }
      }

      return all.build();
   }
}
