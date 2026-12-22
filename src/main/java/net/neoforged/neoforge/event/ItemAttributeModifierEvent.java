package net.neoforged.neoforge.event;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.neoforged.bus.api.Event;

public class ItemAttributeModifierEvent extends Event {
   private final ItemStack stack;
   private final ItemAttributeModifiers defaultModifiers;
   private final List<ItemAttributeModifiers.Entry> entries;

   public ItemAttributeModifierEvent(ItemStack stack, ItemAttributeModifiers defaultModifiers) {
      this.stack = stack;
      this.defaultModifiers = defaultModifiers;
      this.entries = new ArrayList<>(defaultModifiers.modifiers());
   }

   public ItemStack getItemStack() {
      return this.stack;
   }

   public ItemAttributeModifiers getDefaultModifiers() {
      return this.defaultModifiers;
   }

   public List<ItemAttributeModifiers.Entry> getModifiers() {
      return List.copyOf(this.entries);
   }

   public boolean addModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      for (ItemAttributeModifiers.Entry e : this.entries) {
         if (e.attribute().equals(attribute) && e.modifier().id().equals(modifier.id())) {
            return false;
         }
      }

      return this.entries.add(new ItemAttributeModifiers.Entry(attribute, modifier, slot));
   }

   public void replaceModifier(Holder<Attribute> attribute, AttributeModifier modifier, EquipmentSlotGroup slot) {
      this.entries.removeIf(e -> e.attribute().equals(attribute) && e.modifier().id().equals(modifier.id()));
      this.entries.add(new ItemAttributeModifiers.Entry(attribute, modifier, slot));
   }

   public boolean removeIf(Predicate<ItemAttributeModifiers.Entry> condition) {
      return this.entries.removeIf(condition);
   }

   public void clearModifiers() {
      this.entries.clear();
   }

   public ItemAttributeModifiers build() {
      return new ItemAttributeModifiers(List.copyOf(this.entries), this.defaultModifiers.showInTooltip());
   }
}
