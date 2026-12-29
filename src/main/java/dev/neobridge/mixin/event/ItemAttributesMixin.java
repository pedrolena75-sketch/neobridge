package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import java.util.function.BiConsumer;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * O ItemAttributeModifierEvent existia mas nunca disparava, e e dos mais usados que ha: e assim que um mod muda o
 * dano, a velocidade de ataque ou a armadura de um item, incluindo os do proprio jogo. Apanham-se as duas formas de
 * percorrer os modificadores, e dentro de cada uma os dois caminhos: o do componente do item e o dos modificadores
 * de origem, que e o caminho dos itens que nunca foram tocados.
 */
@Mixin(ItemStack.class)
public abstract class ItemAttributesMixin {
   @WrapOperation(
      method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/component/ItemAttributeModifiers;forEach(Lnet/minecraft/world/entity/EquipmentSlot;Ljava/util/function/BiConsumer;)V"
      )
   )
   private void neobridge$slot(
      ItemAttributeModifiers modifiers,
      EquipmentSlot slot,
      BiConsumer<Holder<Attribute>, AttributeModifier> consumer,
      Operation<Void> original
   ) {
      original.call(this.neobridge$changed(modifiers), slot, consumer);
   }

   @WrapOperation(
      method = "forEachModifier(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/item/component/ItemAttributeModifiers;forEach(Lnet/minecraft/world/entity/EquipmentSlotGroup;Ljava/util/function/BiConsumer;)V"
      )
   )
   private void neobridge$group(
      ItemAttributeModifiers modifiers,
      EquipmentSlotGroup group,
      BiConsumer<Holder<Attribute>, AttributeModifier> consumer,
      Operation<Void> original
   ) {
      original.call(this.neobridge$changed(modifiers), group, consumer);
   }

   private ItemAttributeModifiers neobridge$changed(ItemAttributeModifiers modifiers) {
      // todos os itens trazem o componente, vazio: os que dao os atributos em codigo (as macas do EvilCraft) respondem aqui
      if (modifiers.modifiers().isEmpty()) {
         modifiers = ((IItemExtension)((ItemStack)(Object)this).getItem()).getDefaultAttributeModifiers((ItemStack)(Object)this);
      }

      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (!bus.hasListeners(ItemAttributeModifierEvent.class)) {
         return modifiers;
      }

      return bus.post(new ItemAttributeModifierEvent((ItemStack)(Object)this, modifiers)).build();
   }
}
