package dev.neobridge.compat;

import dev.neobridge.event.BridgeEventBus;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.AddAttributeTooltipsEvent;
import net.neoforged.neoforge.client.event.GatherSkippedAttributeTooltipsEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.AttributeTooltipContext;

/** As linhas de atributos do tooltip de um item: o que os mods escondem e o que acrescentam. */
public final class AttributeTooltips {
   /** Os tooltips tambem se fazem fora da thread do jogo, no indice de pesquisa do criativo. */
   private static final ThreadLocal<GatherSkippedAttributeTooltipsEvent> SKIPPED = new ThreadLocal<>();

   private AttributeTooltips() {
   }

   /** O metodo privado do ItemStack que escreve as linhas. */
   public interface Lines {
      void neobridge$attributeLines(Consumer<Component> tooltip, Player player);
   }

   public static void write(ItemStack stack, Consumer<Component> tooltip, AttributeTooltipContext context, Runnable vanilla) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      GatherSkippedAttributeTooltipsEvent skipped = null;
      if (bus.hasListeners(GatherSkippedAttributeTooltipsEvent.class)) {
         skipped = bus.post(new GatherSkippedAttributeTooltipsEvent(stack, context));
      }

      if (skipped == null || !skipped.isSkippingAll()) {
         SKIPPED.set(skipped);
         try {
            vanilla.run();
         } finally {
            SKIPPED.remove();
         }
      }

      if (bus.hasListeners(AddAttributeTooltipsEvent.class)) {
         bus.post(new AddAttributeTooltipsEvent(stack, tooltip, context));
      }
   }

   /** null se o grupo inteiro esta escondido. */
   public static BiConsumer<Holder<Attribute>, AttributeModifier> filter(EquipmentSlotGroup group, BiConsumer<Holder<Attribute>, AttributeModifier> lines) {
      GatherSkippedAttributeTooltipsEvent skipped = SKIPPED.get();
      if (skipped == null) {
         return lines;
      }

      return skipped.isSkipped(group) ? null : (attribute, modifier) -> {
         if (!skipped.isSkipped(modifier.id())) {
            lines.accept(attribute, modifier);
         }
      };
   }
}
