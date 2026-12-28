package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.registry.DataMapLoader;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.registries.datamaps.builtin.FurnaceFuel;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Combustivel de mods NeoForge, pela ordem deles: o data map furnace_fuels (ou o valor da vanilla), depois o
 * getBurnTime do item, e por fim o FurnaceFuelBurnTimeEvent. Substitui o antigo FuelBridge, que assentava no
 * FuelRegistry da Fabric API; esse desapareceu e a vanilla passou a ter o FuelValues, que ja pergunta por stack.
 */
@Mixin(FuelValues.class)
public class FuelValuesMixin {
   /** O getBurnTime por omissao volta a chamar o burnDuration: a segunda volta so quer o valor de base. */
   @Unique
   private static final ThreadLocal<Boolean> NEOBRIDGE_INSIDE = ThreadLocal.withInitial(() -> false);

   @Inject(method = "burnDuration(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
   private void neobridge$combustivelDeMods(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      if (stack.isEmpty()) {
         return;
      }

      FurnaceFuel fuel = DataMapLoader.get(NeoForgeDataMaps.FURNACE_FUELS, stack.getItemHolder());
      int burnTime = fuel != null ? fuel.burnTime() : cir.getReturnValueI();
      if (!NEOBRIDGE_INSIDE.get()) {
         FuelValues self = (FuelValues)(Object)this;
         NEOBRIDGE_INSIDE.set(true);
         try {
            burnTime = ((IItemExtension)stack.getItem()).getBurnTime(stack, RecipeType.SMELTING, self);
         } finally {
            NEOBRIDGE_INSIDE.set(false);
         }

         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(FurnaceFuelBurnTimeEvent.class)) {
            burnTime = bus.post(new FurnaceFuelBurnTimeEvent(stack, burnTime, RecipeType.SMELTING, self)).getBurnTime();
         }
      }

      // a fornalha da vanilla grava o tempo como short (o Create da 2^31 ao bolo de blaze criativo)
      cir.setReturnValue(Math.clamp(burnTime, 0, Short.MAX_VALUE));
   }

   /** A vanilla so olha para a sua tabela: sem isto o espaco do combustivel recusava os itens dos mods. */
   @Inject(method = "isFuel", at = @At("RETURN"), cancellable = true)
   private void neobridge$isFuel(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
      cir.setReturnValue(((FuelValues)(Object)this).burnDuration(stack) > 0);
   }
}
