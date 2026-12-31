package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import org.spongepowered.asm.mixin.Mixin;

/**
 * O PlayerDestroyItemEvent existia mas nunca disparava: e por ele que um mod sabe que uma ferramenta do jogador se
 * partiu, para a devolver, substituir ou avisar. Fica na forma do hurtAndBreak que recebe a peca de equipamento,
 * que e a unica que diz em que mao estava o item.
 */
@Mixin(ItemStack.class)
public abstract class PlayerDestroyItemMixin {
   @WrapMethod(method = "hurtAndBreak(ILnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/entity/EquipmentSlot;)V")
   private void neobridge$breaking(int amount, LivingEntity entity, EquipmentSlot slot, Operation<Void> original) {
      ItemStack self = (ItemStack)(Object)this;
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!(entity instanceof Player player) || !bus.hasListeners(PlayerDestroyItemEvent.class)) {
         original.call(amount, entity, slot);
         return;
      }

      // a copia tem de ser feita antes: depois de partir ja nao ha item nenhum para dar ao mod
      ItemStack before = self.copy();
      original.call(amount, entity, slot);
      if (self.isEmpty()) {
         bus.post(new PlayerDestroyItemEvent(player, before, neobridge$hand(slot)));
      }
   }

   private static InteractionHand neobridge$hand(EquipmentSlot slot) {
      // sem switch: num enum ele cria uma classe $1, que o Mixin proibe carregar
      return slot == EquipmentSlot.MAINHAND ? InteractionHand.MAIN_HAND : slot == EquipmentSlot.OFFHAND ? InteractionHand.OFF_HAND : null;
   }
}
