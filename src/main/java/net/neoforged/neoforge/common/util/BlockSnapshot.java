package net.neoforged.neoforge.common.util;

import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class BlockSnapshot {
   private final ResourceKey<Level> dim;
   private final BlockPos pos;
   private final int flags;
   private final BlockState state;
   private final CompoundTag nbt;
   private final LevelAccessor level;

   private BlockSnapshot(ResourceKey<Level> dim, LevelAccessor level, BlockPos pos, BlockState state, CompoundTag nbt, int flags) {
      this.dim = dim;
      this.pos = pos.immutable();
      this.state = state;
      this.flags = flags;
      this.nbt = nbt;
      this.level = level;
   }

   public static BlockSnapshot create(ResourceKey<Level> dim, LevelAccessor level, BlockPos pos) {
      return create(dim, level, pos, 3);
   }

   public static BlockSnapshot create(ResourceKey<Level> dim, LevelAccessor level, BlockPos pos, int flag) {
      BlockEntity be = level.getBlockEntity(pos);
      CompoundTag nbt = be == null ? null : be.saveWithFullMetadata(level.registryAccess());
      return new BlockSnapshot(dim, level, pos, level.getBlockState(pos), nbt, flag);
   }

   public BlockState getState() {
      return this.state;
   }

   public BlockState getCurrentState() {
      return this.level.getBlockState(this.pos);
   }

   public BlockEntity recreateBlockEntity(RegistryAccess registries) {
      return this.nbt == null ? null : BlockEntity.loadStatic(this.pos, this.state, this.nbt, registries);
   }

   public boolean restore() {
      return this.restore(this.flags | 2);
   }

   public boolean restore(int flags) {
      return this.restoreToLocation(this.level, this.pos, flags);
   }

   public boolean restoreToLocation(LevelAccessor level, BlockPos pos, int flags) {
      level.setBlock(pos, this.state, flags);
      if (this.nbt != null) {
         BlockEntity be = level.getBlockEntity(pos);
         if (be != null) {
            be.loadWithComponents(this.nbt, level.registryAccess());
            be.setChanged();
         }
      }

      return true;
   }

   public ResourceKey<Level> getDimension() {
      return this.dim;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public int getFlags() {
      return this.flags;
   }

   public CompoundTag getTag() {
      return this.nbt;
   }

   public LevelAccessor getLevel() {
      return this.level;
   }
}
