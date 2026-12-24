package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Combustivel de mods NeoForge.
 *
 * <p>Substitui o antigo FuelBridge, que assentava no FuelRegistry da Fabric API -- esse desapareceu, e o vanilla
 * passou a ter o FuelValues. A troca melhora a ponte em vez de so a manter: o FurnaceFuelBurnTimeEvent e POR STACK no NeoForge, e o
 * FuelRegistry do Fabric era por item, o que obrigava a perguntar uma vez a cada item com o stack padrao e a aproximar.
 * O burnDuration(ItemStack) e por stack, por isso a pergunta passa a ser exatamente a que o evento espera, e no momento
 * certo em vez de toda de uma vez no arranque.
 */
@Mixin(FuelValues.class)
public class FuelValuesMixin {
   @Inject(method = "burnDuration(Lnet/minecraft/world/item/ItemStack;)I", at = @At("RETURN"), cancellable = true)
   private void neobridge$combustivelDeMods(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(FurnaceFuelBurnTimeEvent.class)) {
         return;
      }

      FurnaceFuelBurnTimeEvent event =
            bus.post(new FurnaceFuelBurnTimeEvent(stack, cir.getReturnValueI(), RecipeType.SMELTING, (FuelValues)(Object)this));
      if (event.isCanceled()) {
         cir.setReturnValue(Math.max(0, event.getBurnTime()));
      }
   }
}
