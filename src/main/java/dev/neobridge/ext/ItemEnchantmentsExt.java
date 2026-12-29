package dev.neobridge.ext;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.neoforged.neoforge.common.CommonHooks;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.enchanting.GetEnchantmentLevelEvent;

/** Encantamentos que so valem em jogo: dados pelo proprio item (IItemExtension) ou por um evento. */
public final class ItemEnchantmentsExt {
   private static final ClassValue<Boolean> OVERRIDES = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> type) {
         try {
            return type.getMethod("getEnchantmentLevel", ItemStack.class, Holder.class).getDeclaringClass() != IItemExtension.class
               || type.getMethod("getAllEnchantments", ItemStack.class, HolderLookup.RegistryLookup.class).getDeclaringClass() != IItemExtension.class;
         } catch (ReflectiveOperationException e) {
            return false;
         }
      }
   };

   private ItemEnchantmentsExt() {
   }

   /** O item responde por si? Os do jogo nao, e este caminho corre a cada golpe e a cada tick. */
   public static boolean asksForItself(Item item) {
      return OVERRIDES.get(item.getClass());
   }

   public static ItemEnchantments all(ItemEnchantments enchantments, ItemStack stack) {
      boolean own = asksForItself(stack.getItem());
      boolean heard = BridgeEventBus.heard(GetEnchantmentLevelEvent.class);
      HolderLookup.RegistryLookup<Enchantment> lookup = own || heard ? CommonHooks.resolveLookup(Registries.ENCHANTMENT) : null;
      if (lookup == null) {
         return enchantments;
      }

      ItemEnchantments all = own ? ((IItemExtension)stack.getItem()).getAllEnchantments(stack, lookup) : enchantments;
      return heard ? EventHooks.getAllEnchantmentLevels(all, stack, lookup) : all;
   }
}
