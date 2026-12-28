package net.neoforged.neoforge.event.entity.living;

public class ArmorHurtEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private java.util.EnumMap<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> armorEntries;
   public ArmorHurtEvent(java.util.EnumMap<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> p0, net.minecraft.world.entity.LivingEntity p1) {
      super(p1);
      this.armorEntries = p0;
   }
   public net.minecraft.world.item.ItemStack getArmorItemStack(net.minecraft.world.entity.EquipmentSlot p0) {
      return this.armorEntries.containsKey(p0) ? this.armorEntries.get(p0).armorItemStack : net.minecraft.world.item.ItemStack.EMPTY;
   }
   public java.lang.Float getOriginalDamage(net.minecraft.world.entity.EquipmentSlot p0) {
      return this.armorEntries.containsKey(p0) ? this.armorEntries.get(p0).originalDamage : 0.0F;
   }
   public java.lang.Float getNewDamage(net.minecraft.world.entity.EquipmentSlot p0) {
      return this.armorEntries.containsKey(p0) ? this.armorEntries.get(p0).newDamage : 0.0F;
   }
   public void setNewDamage(net.minecraft.world.entity.EquipmentSlot p0, float p1) {
      if (this.armorEntries.containsKey(p0)) {
         this.armorEntries.get(p0).newDamage = p1;
      }
   }
   public java.util.Map<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> getArmorMap() {
      return this.armorEntries;
   }

   public static class ArmorEntry {
      public net.minecraft.world.item.ItemStack armorItemStack;
      public float originalDamage;
      public float newDamage;
      public ArmorEntry(net.minecraft.world.item.ItemStack p0, float p1) {
         this.originalDamage = p1;
         this.armorItemStack = p0;
         this.newDamage = p1;
      }
   }
}
