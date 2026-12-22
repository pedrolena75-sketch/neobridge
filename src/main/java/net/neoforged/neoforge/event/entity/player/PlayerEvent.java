package net.neoforged.neoforge.event.entity.player;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.entity.living.LivingEvent;

public abstract class PlayerEvent extends LivingEvent {
   private final Player player;

   public PlayerEvent(Player player) {
      super(player);
      this.player = player;
   }

   public Player getEntity() {
      return this.player;
   }

   public static class BreakSpeed extends PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
      private final net.minecraft.world.level.block.state.BlockState state;
      private final float originalSpeed;
      private float newSpeed;
      private final java.util.Optional<net.minecraft.core.BlockPos> pos;

      public BreakSpeed(Player player, net.minecraft.world.level.block.state.BlockState state, float original, net.minecraft.core.BlockPos pos) {
         super(player);
         this.state = state;
         this.originalSpeed = original;
         this.newSpeed = original;
         this.pos = java.util.Optional.ofNullable(pos);
      }

      public net.minecraft.world.level.block.state.BlockState getState() {
         return this.state;
      }

      public float getOriginalSpeed() {
         return this.originalSpeed;
      }

      public float getNewSpeed() {
         return this.newSpeed;
      }

      public void setNewSpeed(float newSpeed) {
         this.newSpeed = newSpeed;
      }

      public java.util.Optional<net.minecraft.core.BlockPos> getPosition() {
         return this.pos;
      }
   }

   public static class HarvestCheck extends PlayerEvent {
      private final net.minecraft.world.level.block.state.BlockState state;
      private final net.minecraft.world.level.BlockGetter level;
      private final net.minecraft.core.BlockPos pos;
      private boolean success;

      public HarvestCheck(Player player, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) {
         super(player);
         this.state = state;
         this.level = level;
         this.pos = pos;
         this.success = !state.requiresCorrectToolForDrops() || player.hasCorrectToolForDrops(state);
      }

      public net.minecraft.world.level.block.state.BlockState getTargetBlock() {
         return this.state;
      }

      public net.minecraft.world.level.BlockGetter getLevel() {
         return this.level;
      }

      public net.minecraft.core.BlockPos getPos() {
         return this.pos;
      }

      public boolean canHarvest() {
         return this.success;
      }

      public void setCanHarvest(boolean success) {
         this.success = success;
      }
   }

   public static class ItemCraftedEvent extends PlayerEvent {
      private final net.minecraft.world.item.ItemStack crafting;
      private final net.minecraft.world.Container craftMatrix;

      public ItemCraftedEvent(Player player, net.minecraft.world.item.ItemStack crafting, net.minecraft.world.Container craftMatrix) {
         super(player);
         this.crafting = crafting;
         this.craftMatrix = craftMatrix;
      }

      public net.minecraft.world.item.ItemStack getCrafting() {
         return this.crafting;
      }

      public net.minecraft.world.Container getInventory() {
         return this.craftMatrix;
      }
   }

   public static class ItemSmeltedEvent extends PlayerEvent {
      private final net.minecraft.world.item.ItemStack smelting;

      public ItemSmeltedEvent(Player player, net.minecraft.world.item.ItemStack crafting) {
         super(player);
         this.smelting = crafting;
      }

      public net.minecraft.world.item.ItemStack getSmelting() {
         return this.smelting;
      }
   }

   public static class StartTracking extends PlayerEvent {
      private final net.minecraft.world.entity.Entity target;

      public StartTracking(Player player, net.minecraft.world.entity.Entity target) {
         super(player);
         this.target = target;
      }

      public net.minecraft.world.entity.Entity getTarget() {
         return this.target;
      }
   }

   public static class StopTracking extends PlayerEvent {
      private final net.minecraft.world.entity.Entity target;

      public StopTracking(Player player, net.minecraft.world.entity.Entity target) {
         super(player);
         this.target = target;
      }

      public net.minecraft.world.entity.Entity getTarget() {
         return this.target;
      }
   }

   public static class Clone extends PlayerEvent {
      private final Player original;
      private final boolean wasDeath;

      public Clone(Player newPlayer, Player oldPlayer, boolean wasDeath) {
         super(newPlayer);
         this.original = oldPlayer;
         this.wasDeath = wasDeath;
      }

      public Player getOriginal() {
         return this.original;
      }

      public boolean isWasDeath() {
         return this.wasDeath;
      }
   }

   public static class PlayerChangedDimensionEvent extends PlayerEvent {
      private final ResourceKey<Level> from;
      private final ResourceKey<Level> to;

      public PlayerChangedDimensionEvent(Player player, ResourceKey<Level> from, ResourceKey<Level> to) {
         super(player);
         this.from = from;
         this.to = to;
      }

      public ResourceKey<Level> getFrom() {
         return this.from;
      }

      public ResourceKey<Level> getTo() {
         return this.to;
      }
   }

   public static class PlayerLoggedInEvent extends PlayerEvent {
      public PlayerLoggedInEvent(Player player) {
         super(player);
      }
   }

   public static class PlayerLoggedOutEvent extends PlayerEvent {
      public PlayerLoggedOutEvent(Player player) {
         super(player);
      }
   }

   public static class PlayerRespawnEvent extends PlayerEvent {
      private final boolean endConquered;

      public PlayerRespawnEvent(Player player, boolean endConquered) {
         super(player);
         this.endConquered = endConquered;
      }

      public boolean isEndConquered() {
         return this.endConquered;
      }
   }
}
