package net.neoforged.neoforge.event.level;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public abstract class BlockEvent extends Event {
   private final LevelAccessor level;
   private final BlockPos pos;
   private final BlockState state;

   public BlockEvent(LevelAccessor level, BlockPos pos, BlockState state) {
      this.level = level;
      this.pos = pos;
      this.state = state;
   }

   public LevelAccessor getLevel() {
      return this.level;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockState getState() {
      return this.state;
   }

   public static class EntityPlaceEvent extends BlockEvent implements ICancellableEvent {
      private final net.minecraft.world.entity.Entity entity;
      private final net.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot;
      private final BlockState placedBlock;
      private final BlockState placedAgainst;

      public EntityPlaceEvent(net.neoforged.neoforge.common.util.BlockSnapshot blockSnapshot, BlockState placedAgainst, net.minecraft.world.entity.Entity entity) {
         super(blockSnapshot.getLevel(), blockSnapshot.getPos(), blockSnapshot.getLevel().getBlockState(blockSnapshot.getPos()));
         this.entity = entity;
         this.blockSnapshot = blockSnapshot;
         this.placedBlock = this.getState();
         this.placedAgainst = placedAgainst;
      }

      public net.minecraft.world.entity.Entity getEntity() {
         return this.entity;
      }

      public net.neoforged.neoforge.common.util.BlockSnapshot getBlockSnapshot() {
         return this.blockSnapshot;
      }

      public BlockState getPlacedBlock() {
         return this.placedBlock;
      }

      public BlockState getPlacedAgainst() {
         return this.placedAgainst;
      }
   }

   public static class EntityMultiPlaceEvent extends BlockEvent.EntityPlaceEvent {
      private final java.util.List<net.neoforged.neoforge.common.util.BlockSnapshot> blockSnapshots;

      public EntityMultiPlaceEvent(java.util.List<net.neoforged.neoforge.common.util.BlockSnapshot> blockSnapshots, BlockState placedAgainst, net.minecraft.world.entity.Entity entity) {
         super(blockSnapshots.get(0), placedAgainst, entity);
         this.blockSnapshots = java.util.List.copyOf(blockSnapshots);
      }

      public java.util.List<net.neoforged.neoforge.common.util.BlockSnapshot> getReplacedBlockSnapshots() {
         return this.blockSnapshots;
      }
   }

   public static class FluidPlaceBlockEvent extends BlockEvent implements ICancellableEvent {
      private final BlockPos liquidPos;
      private BlockState newState;
      private final BlockState origState;

      public FluidPlaceBlockEvent(LevelAccessor level, BlockPos pos, BlockPos liquidPos, BlockState state) {
         super(level, pos, level.getBlockState(pos));
         this.liquidPos = liquidPos;
         this.newState = state;
         this.origState = level.getBlockState(pos);
      }

      public BlockPos getLiquidPos() {
         return this.liquidPos;
      }

      public BlockState getNewState() {
         return this.newState;
      }

      public void setNewState(BlockState state) {
         this.newState = state;
      }

      public BlockState getOriginalState() {
         return this.origState;
      }
   }

   public static class BreakEvent extends BlockEvent implements ICancellableEvent {
      private final Player player;

      public BreakEvent(Level level, BlockPos pos, BlockState state, Player player) {
         super(level, pos, state);
         this.player = player;
      }

      public Player getPlayer() {
         return this.player;
      }
   }

   /** Um portal do Nether prestes a abrir-se. */
   public static class PortalSpawnEvent extends BlockEvent implements ICancellableEvent {
      private final net.minecraft.world.level.portal.PortalShape size;

      public PortalSpawnEvent(LevelAccessor level, BlockPos pos, BlockState state, net.minecraft.world.level.portal.PortalShape size) {
         super(level, pos, state);
         this.size = size;
      }

      public net.minecraft.world.level.portal.PortalShape getPortalSize() {
         return this.size;
      }
   }

   /** Uma ferramenta a mudar um bloco (descascar, lavrar, abrir caminho). O bloco final e o que o mod disser. */
   public static class BlockToolModificationEvent extends BlockEvent implements ICancellableEvent {
      private final net.minecraft.world.item.context.UseOnContext context;
      private final net.neoforged.neoforge.common.ItemAbility itemAbility;
      private final boolean simulate;
      private BlockState state;

      public BlockToolModificationEvent(
         BlockState originalState, net.minecraft.world.item.context.UseOnContext context, net.neoforged.neoforge.common.ItemAbility itemAbility, boolean simulate
      ) {
         super(context.getLevel(), context.getClickedPos(), originalState);
         this.context = context;
         this.state = originalState;
         this.itemAbility = itemAbility;
         this.simulate = simulate;
      }

      public Player getPlayer() {
         return this.context.getPlayer();
      }

      public net.minecraft.world.item.ItemStack getHeldItemStack() {
         return this.context.getItemInHand();
      }

      public net.neoforged.neoforge.common.ItemAbility getItemAbility() {
         return this.itemAbility;
      }

      /** O nome que o Forge lhe da. */
      public net.neoforged.neoforge.common.ItemAbility getToolAction() {
         return this.itemAbility;
      }

      public boolean isSimulated() {
         return this.simulate;
      }

      public net.minecraft.world.item.context.UseOnContext getContext() {
         return this.context;
      }

      public void setFinalState(BlockState finalState) {
         this.state = finalState;
      }

      public BlockState getFinalState() {
         return this.state;
      }
   }

   /** Os eventos de plantacao do Forge. Os do NeoForge estao em event.level.block. */
   public static class CropGrowEvent extends BlockEvent {
      public CropGrowEvent(Level level, BlockPos pos, BlockState state) {
         super(level, pos, state);
      }

      public static class Pre extends CropGrowEvent {
         public Pre(Level level, BlockPos pos, BlockState state) {
            super(level, pos, state);
         }
      }

      public static class Post extends CropGrowEvent {
         private final BlockState originalState;

         public Post(Level level, BlockPos pos, BlockState original, BlockState state) {
            super(level, pos, state);
            this.originalState = original;
         }

         public BlockState getOriginalState() {
            return this.originalState;
         }
      }
   }
}
