package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.ICancellableEvent;

public class BonemealEvent extends PlayerEvent implements ICancellableEvent {
   private final Level level;
   private final BlockPos pos;
   private final BlockState state;
   private final ItemStack stack;
   private final boolean isValidBonemealTarget;
   private boolean success;

   public BonemealEvent(Player player, Level level, BlockPos pos, BlockState state, ItemStack stack) {
      super(player);
      this.level = level;
      this.pos = pos;
      this.state = state;
      this.stack = stack;
      this.isValidBonemealTarget = state.getBlock() instanceof net.minecraft.world.level.block.BonemealableBlock b && b.isValidBonemealTarget(level, pos, state);
   }

   public Level getLevel() {
      return this.level;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getState() {
      return this.state;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public boolean isValidBonemealTarget() {
      return this.isValidBonemealTarget;
   }

   public void setSuccessful(boolean success) {
      this.success = success;
      this.setCanceled(true);
   }

   public boolean isSuccessful() {
      return this.success;
   }

   /** O nome que o Forge lhe da. */
   public BlockState getBlock() {
      return this.state;
   }
}
