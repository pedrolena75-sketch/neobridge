package net.neoforged.neoforge.event.entity.player;

public class UseItemOnBlockEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.level.Level level;
   private net.minecraft.world.entity.player.Player player;
   private net.minecraft.world.InteractionHand hand;
   private net.minecraft.world.item.ItemStack heldItem;
   private net.minecraft.core.BlockPos pos;
   private net.minecraft.core.Direction face;
   private net.minecraft.world.item.context.UseOnContext context;
   private net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent.UsePhase usePhase;
   private net.minecraft.world.ItemInteractionResult cancellationResult;
   public UseItemOnBlockEvent(net.minecraft.world.item.context.UseOnContext p0, net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent.UsePhase p1) {
      this.level = null;
      this.player = null;
      this.hand = null;
      this.heldItem = null;
      this.pos = null;
      this.face = null;
      this.context = p0;
      this.usePhase = p1;
   }
   public net.minecraft.world.entity.player.Player getPlayer() {
      return this.player;
   }
   public net.minecraft.world.InteractionHand getHand() {
      return this.hand;
   }
   public net.minecraft.world.item.ItemStack getItemStack() {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, UseItemOnBlockEvent.class, "net/neoforged/neoforge/event/entity/player/UseItemOnBlockEvent", "getItemStack");
   }
   public net.minecraft.core.BlockPos getPos() {
      return this.pos;
   }
   public net.minecraft.core.Direction getFace() {
      return this.face;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public net.minecraft.world.item.context.UseOnContext getUseOnContext() {
      return (net.minecraft.world.item.context.UseOnContext)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.context.UseOnContext.class, this, UseItemOnBlockEvent.class, "net/neoforged/neoforge/event/entity/player/UseItemOnBlockEvent", "getUseOnContext");
   }
   public net.neoforged.neoforge.event.entity.player.UseItemOnBlockEvent.UsePhase getUsePhase() {
      return this.usePhase;
   }
   public net.neoforged.fml.LogicalSide getSide() {
      return (net.neoforged.fml.LogicalSide)dev.neobridge.runtime.LateLink.stub(net.neoforged.fml.LogicalSide.class, this, UseItemOnBlockEvent.class, "net/neoforged/neoforge/event/entity/player/UseItemOnBlockEvent", "getSide");
   }
   public void cancelWithResult(net.minecraft.world.ItemInteractionResult p0) {
   }
   public net.minecraft.world.ItemInteractionResult getCancellationResult() {
      return this.cancellationResult;
   }
   public void setCancellationResult(net.minecraft.world.ItemInteractionResult p0) {
      this.cancellationResult = p0;
   }

   public enum UsePhase {
      ITEM_BEFORE_BLOCK, BLOCK, ITEM_AFTER_BLOCK;
      private UsePhase() {
      }
   }
}
