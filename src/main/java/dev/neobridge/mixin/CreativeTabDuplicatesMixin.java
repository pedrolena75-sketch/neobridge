package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.NeoModManager;
import java.util.Set;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackLinkedSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Como no NeoForge (CommonHooks.onCreativeModeTabBuildContents): o mesmo item com os mesmos componentes posto duas vezes
 * numa aba fica so uma vez. No vanilla e erro, e o Orespawn Revived junta duas Portal Guns iguais (corta o nome do
 * canal): abrir o inventario crashava o jogo.
 */
@Mixin(CreativeModeTab.class)
abstract class CreativeTabDuplicatesMixin {
   @WrapOperation(
      method = "buildContents",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/CreativeModeTab$DisplayItemsGenerator;accept(Lnet/minecraft/world/item/CreativeModeTab$ItemDisplayParameters;Lnet/minecraft/world/item/CreativeModeTab$Output;)V"
      )
   )
   private void neobridge$skipDuplicates(
      CreativeModeTab.DisplayItemsGenerator generator, CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output, Operation<Void> original
   ) {
      if (!NeoModManager.hasMods()) {
         original.call(generator, parameters, output);
         return;
      }

      // os livros encantados vem duas vezes de proposito: uma so para o separador, outra so para a pesquisa
      Set<ItemStack> shown = ItemStackLinkedSet.createTypeAndComponentsSet();
      original.call(generator, parameters, (CreativeModeTab.Output)(stack, visibility) -> {
         if (visibility == CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY || shown.add(stack)) {
            output.accept(stack, visibility);
         } else if (visibility == CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS) {
            output.accept(stack, CreativeModeTab.TabVisibility.SEARCH_TAB_ONLY);
         }
      });
   }
}
