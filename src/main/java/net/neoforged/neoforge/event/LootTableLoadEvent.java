package net.neoforged.neoforge.event;

public class LootTableLoadEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.resources.ResourceLocation name;
   private net.minecraft.world.level.storage.loot.LootTable table;
   public LootTableLoadEvent(net.minecraft.resources.ResourceLocation p0, net.minecraft.world.level.storage.loot.LootTable p1) {
      this.name = p0;
      this.table = p1;
   }
   public net.minecraft.resources.ResourceLocation getName() {
      return this.name;
   }
   public net.minecraft.world.level.storage.loot.LootTable getTable() {
      return this.table;
   }
   public void setTable(net.minecraft.world.level.storage.loot.LootTable p0) {
      this.table = p0;
   }
}
