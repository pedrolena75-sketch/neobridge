package net.neoforged.neoforge.event.entity.living;

public class AnimalTameEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.animal.Animal animal;
   private net.minecraft.world.entity.player.Player tamer;
   public AnimalTameEvent(net.minecraft.world.entity.animal.Animal p0, net.minecraft.world.entity.player.Player p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.animal = p0;
      this.tamer = p1;
   }
   public net.minecraft.world.entity.animal.Animal getAnimal() {
      return this.animal;
   }
   public net.minecraft.world.entity.player.Player getTamer() {
      return this.tamer;
   }
}
