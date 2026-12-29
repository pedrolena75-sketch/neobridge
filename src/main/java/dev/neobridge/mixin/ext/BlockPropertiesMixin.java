package dev.neobridge.mixin.ext;

import java.util.function.Supplier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(BlockBehaviour.Properties.class)
public abstract class BlockPropertiesMixin implements dev.neobridge.compat.FenceGateExt {
   @org.spongepowered.asm.mixin.Shadow
   net.minecraft.world.level.block.SoundType soundType;

   @Override
   public net.minecraft.world.level.block.SoundType neobridge$soundType() {
      return this.soundType;
   }

   /** lootFrom: usa a loot table de outro bloco (se ainda nao estiver registado, mantem a propria). */
   public BlockBehaviour.Properties lootFrom(Supplier<? extends Block> blockIn) {
      BlockBehaviour.Properties self = (BlockBehaviour.Properties)(Object)this;
      try {
         self.overrideLootTable(blockIn.get().getLootTable());
      } catch (RuntimeException ignored) {
      }

      return self;
   }
}
