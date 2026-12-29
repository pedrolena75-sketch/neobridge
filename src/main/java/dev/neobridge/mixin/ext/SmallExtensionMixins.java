package dev.neobridge.mixin.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.FullChunkStatus;
import net.minecraft.tags.TagEntry;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeMap;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** Metodos soltos que o NeoForge junta a classes do jogo e que os mods chamam. */
public final class SmallExtensionMixins {
   private SmallExtensionMixins() {
   }

   @Mixin(TagEntry.class)
   public abstract static class Tags {
      @Shadow
      @Final
      private ResourceLocation id;
      @Shadow
      @Final
      private boolean tag;
      @Shadow
      @Final
      private boolean required;

      public ResourceLocation getId() {
         return this.id;
      }

      public boolean isRequired() {
         return this.required;
      }

      public boolean isTag() {
         return this.tag;
      }
   }

   @Mixin(RecipeManager.class)
   public abstract static class Recipes {
      @Shadow
      private RecipeMap recipes;

      public RecipeMap recipeMap() {
         return this.recipes;
      }
   }

   @Mixin(Player.class)
   public abstract static class DestroySpeed {
      @Shadow
      public abstract float getDestroySpeed(BlockState state);

      // shortcut: o BreakSpeed que sai daqui nao leva a posicao, como o do jogo
      public float getDestroySpeed(BlockState state, BlockPos pos) {
         return this.getDestroySpeed(state);
      }
   }

   @Mixin(ProjectileWeaponItem.class)
   public abstract static class CustomArrow {
      public AbstractArrow customArrow(AbstractArrow arrow, ItemStack projectile, ItemStack weapon) {
         return arrow;
      }

      @ModifyReturnValue(method = "createProjectile", at = @At("RETURN"))
      private Projectile neobridge$customArrow(Projectile made, @Local(argsOnly = true, ordinal = 0) ItemStack weapon, @Local(argsOnly = true, ordinal = 1) ItemStack ammo) {
         return made instanceof AbstractArrow arrow ? this.customArrow(arrow, ammo, weapon) : made;
      }
   }

   @Mixin(Level.class)
   public abstract static class Levels {
      // shortcut: a duracao do dia e sempre a do jogo; quem a queira mudar precisa do advanceDaytime do NeoForge
      public float getDayTimeFraction() {
         return 0.0F;
      }

      public float getDayTimePerTick() {
         return -1.0F;
      }

      /** O que o setBlock faz depois de trocar o bloco. */
      public void markAndNotifyBlock(BlockPos pos, LevelChunk chunk, BlockState before, BlockState after, int flags, int recursionLeft) {
         Level self = (Level)(Object)this;
         Block block = after.getBlock();
         BlockState now = self.getBlockState(pos);
         if (now != after) {
            return;
         }

         if (before != now) {
            self.setBlocksDirty(pos, before, now);
         }

         if ((flags & 2) != 0
            && (!self.isClientSide || (flags & 4) == 0)
            && (self.isClientSide || chunk == null || chunk.getFullStatus() != null && chunk.getFullStatus().isOrAfter(FullChunkStatus.BLOCK_TICKING))) {
            self.sendBlockUpdated(pos, before, after, flags);
         }

         if ((flags & 1) != 0) {
            self.blockUpdated(pos, before.getBlock());
            if (!self.isClientSide && after.hasAnalogOutputSignal()) {
               self.updateNeighbourForOutputSignal(pos, block);
            }
         }

         if ((flags & 16) == 0 && recursionLeft > 0) {
            int next = flags & -34;
            before.updateIndirectNeighbourShapes(self, pos, next, recursionLeft - 1);
            after.updateNeighbourShapes(self, pos, next, recursionLeft - 1);
            after.updateIndirectNeighbourShapes(self, pos, next, recursionLeft - 1);
         }

         self.onBlockStateChange(pos, before, now);
         ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)after).onBlockStateChange(self, pos, before);
      }
   }
}
