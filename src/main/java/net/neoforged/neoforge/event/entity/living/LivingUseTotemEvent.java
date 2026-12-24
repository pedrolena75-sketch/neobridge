package net.neoforged.neoforge.event.entity.living;

public class LivingUseTotemEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.damagesource.DamageSource source;
   private net.minecraft.world.item.ItemStack totem;
   private net.minecraft.world.InteractionHand hand;
   public LivingUseTotemEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.damagesource.DamageSource p1, net.minecraft.world.item.ItemStack p2, net.minecraft.world.InteractionHand p3) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.source = p1;
      this.totem = p2;
      this.hand = p3;
   }
   public net.minecraft.world.damagesource.DamageSource getSource() {
      return this.source;
   }
   public net.minecraft.world.item.ItemStack getTotem() {
      return this.totem;
   }
   public net.minecraft.world.InteractionHand getHandHolding() {
      return (net.minecraft.world.InteractionHand)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.InteractionHand.class, this, LivingUseTotemEvent.class, "net/neoforged/neoforge/event/entity/living/LivingUseTotemEvent", "getHandHolding");
   }
}
