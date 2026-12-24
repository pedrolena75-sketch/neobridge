package net.neoforged.neoforge.client.event;

public class RenderBlockScreenEffectEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.player.Player player;
   private com.mojang.blaze3d.vertex.PoseStack poseStack;
   private net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent.OverlayType overlayType;
   private net.minecraft.world.level.block.state.BlockState blockState;
   private net.minecraft.core.BlockPos blockPos;
   public RenderBlockScreenEffectEvent(net.minecraft.world.entity.player.Player p0, com.mojang.blaze3d.vertex.PoseStack p1, net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent.OverlayType p2, net.minecraft.world.level.block.state.BlockState p3, net.minecraft.core.BlockPos p4) {
      this.player = p0;
      this.poseStack = p1;
      this.overlayType = p2;
      this.blockState = p3;
      this.blockPos = p4;
   }
   public net.minecraft.world.entity.player.Player getPlayer() {
      return this.player;
   }
   public com.mojang.blaze3d.vertex.PoseStack getPoseStack() {
      return this.poseStack;
   }
   public net.neoforged.neoforge.client.event.RenderBlockScreenEffectEvent.OverlayType getOverlayType() {
      return this.overlayType;
   }
   public net.minecraft.world.level.block.state.BlockState getBlockState() {
      return this.blockState;
   }
   public net.minecraft.core.BlockPos getBlockPos() {
      return this.blockPos;
   }

   public enum OverlayType {
      FIRE, BLOCK, WATER;
      private OverlayType() {
      }
   }
}
