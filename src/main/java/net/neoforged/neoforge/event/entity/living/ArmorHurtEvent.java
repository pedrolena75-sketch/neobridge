package net.neoforged.neoforge.event.entity.living;

public class ArmorHurtEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private java.util.EnumMap<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> armorEntries;
   public ArmorHurtEvent(java.util.EnumMap<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> p0, net.minecraft.world.entity.LivingEntity p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.armorEntries = p0;
   }
   public net.minecraft.world.item.ItemStack getArmorItemStack(net.minecraft.world.entity.EquipmentSlot p0) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, ArmorHurtEvent.class, "net/neoforged/neoforge/event/entity/living/ArmorHurtEvent", "getArmorItemStack");
   }
   public java.lang.Float getOriginalDamage(net.minecraft.world.entity.EquipmentSlot p0) {
      return (java.lang.Float)dev.neobridge.runtime.LateLink.stub(java.lang.Float.class, this, ArmorHurtEvent.class, "net/neoforged/neoforge/event/entity/living/ArmorHurtEvent", "getOriginalDamage");
   }
   public java.lang.Float getNewDamage(net.minecraft.world.entity.EquipmentSlot p0) {
      return (java.lang.Float)dev.neobridge.runtime.LateLink.stub(java.lang.Float.class, this, ArmorHurtEvent.class, "net/neoforged/neoforge/event/entity/living/ArmorHurtEvent", "getNewDamage");
   }
   public void setNewDamage(net.minecraft.world.entity.EquipmentSlot p0, float p1) {
   }
   public java.util.Map<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry> getArmorMap() {
      return (java.util.Map<net.minecraft.world.entity.EquipmentSlot, net.neoforged.neoforge.event.entity.living.ArmorHurtEvent.ArmorEntry>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, ArmorHurtEvent.class, "net/neoforged/neoforge/event/entity/living/ArmorHurtEvent", "getArmorMap");
   }

   public static class ArmorEntry {
      public net.minecraft.world.item.ItemStack armorItemStack;
      public float originalDamage;
      public float newDamage;
      public ArmorEntry(net.minecraft.world.item.ItemStack p0, float p1) {
         this.originalDamage = p1;
      }
   }
}
