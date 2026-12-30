package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.util.TriState;

public abstract class PlayerInteractEvent extends PlayerEvent {
   private final InteractionHand hand;
   private final BlockPos pos;
   private final Direction face;
   private InteractionResult cancellationResult = InteractionResult.PASS;

   protected PlayerInteractEvent(Player player, InteractionHand hand, BlockPos pos, Direction face) {
      super(player);
      this.hand = hand;
      this.pos = pos;
      this.face = face;
   }

   public InteractionHand getHand() {
      return this.hand;
   }

   public ItemStack getItemStack() {
      return this.getEntity().getItemInHand(this.hand);
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public Direction getFace() {
      return this.face;
   }

   public Level getLevel() {
      return this.getEntity().level();
   }

   public LogicalSide getSide() {
      return this.getLevel().isClientSide() ? LogicalSide.CLIENT : LogicalSide.SERVER;
   }

   public InteractionResult getCancellationResult() {
      return this.cancellationResult;
   }

   public void setCancellationResult(InteractionResult result) {
      this.cancellationResult = result;
   }

   public static class RightClickBlock extends PlayerInteractEvent implements ICancellableEvent {
      private final BlockHitResult hitVec;
      private TriState useBlock = TriState.DEFAULT;
      private TriState useItem = TriState.DEFAULT;

      public RightClickBlock(Player player, InteractionHand hand, BlockPos pos, BlockHitResult hitVec) {
         super(player, hand, pos, hitVec.getDirection());
         this.hitVec = hitVec;
      }

      public BlockHitResult getHitVec() {
         return this.hitVec;
      }

      public TriState getUseBlock() {
         return this.useBlock;
      }

      public TriState getUseItem() {
         return this.useItem;
      }

      public void setUseBlock(TriState triggerBlock) {
         this.useBlock = triggerBlock;
      }

      public void setUseItem(TriState triggerItem) {
         this.useItem = triggerItem;
      }

      /** Com as respostas do Forge. */
      public void setUseBlock(net.neoforged.bus.api.Event.Result triggerBlock) {
         this.useBlock = dev.neobridge.event.ForgeEventBridge.tri(triggerBlock);
      }

      public void setUseItem(net.neoforged.bus.api.Event.Result triggerItem) {
         this.useItem = dev.neobridge.event.ForgeEventBridge.tri(triggerItem);
      }
   }

   public static class RightClickItem extends PlayerInteractEvent implements ICancellableEvent {
      public RightClickItem(Player player, InteractionHand hand) {
         super(player, hand, player.blockPosition(), null);
      }
   }

   public static class EntityInteract extends PlayerInteractEvent implements ICancellableEvent {
      private final net.minecraft.world.entity.Entity target;

      public EntityInteract(Player player, InteractionHand hand, net.minecraft.world.entity.Entity target) {
         super(player, hand, target.blockPosition(), null);
         this.target = target;
      }

      public net.minecraft.world.entity.Entity getTarget() {
         return this.target;
      }
   }

   public static class EntityInteractSpecific extends PlayerInteractEvent implements ICancellableEvent {
      private final net.minecraft.world.phys.Vec3 localPos;
      private final net.minecraft.world.entity.Entity target;

      public EntityInteractSpecific(Player player, InteractionHand hand, net.minecraft.world.entity.Entity target, net.minecraft.world.phys.Vec3 localPos) {
         super(player, hand, target.blockPosition(), null);
         this.localPos = localPos;
         this.target = target;
      }

      public net.minecraft.world.phys.Vec3 getLocalPos() {
         return this.localPos;
      }

      public net.minecraft.world.entity.Entity getTarget() {
         return this.target;
      }
   }

   public static class LeftClickBlock extends PlayerInteractEvent implements ICancellableEvent {
      private TriState useBlock = TriState.DEFAULT;
      private TriState useItem = TriState.DEFAULT;
      private final PlayerInteractEvent.LeftClickBlock.Action action;

      public LeftClickBlock(Player player, BlockPos pos, Direction face, PlayerInteractEvent.LeftClickBlock.Action action) {
         super(player, InteractionHand.MAIN_HAND, pos, face);
         this.action = action;
      }

      public TriState getUseBlock() {
         return this.useBlock;
      }

      public TriState getUseItem() {
         return this.useItem;
      }

      public PlayerInteractEvent.LeftClickBlock.Action getAction() {
         return this.action;
      }

      public void setUseBlock(TriState triggerBlock) {
         this.useBlock = triggerBlock;
      }

      public void setUseItem(TriState triggerItem) {
         this.useItem = triggerItem;
      }

      public enum Action {
         START,
         STOP,
         ABORT,
         CLIENT_HOLD;
      }
   }

   public static class LeftClickEmpty extends PlayerInteractEvent {
      public LeftClickEmpty(Player player) {
         super(player, InteractionHand.MAIN_HAND, player.blockPosition(), null);
      }
   }

   public static class RightClickEmpty extends PlayerInteractEvent {
      public RightClickEmpty(Player player, InteractionHand hand) {
         super(player, hand, player.blockPosition(), null);
      }
   }
}
