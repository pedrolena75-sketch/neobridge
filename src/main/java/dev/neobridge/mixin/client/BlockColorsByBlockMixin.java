package dev.neobridge.mixin.client;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.core.IdMapper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * No NeoForge as cores dos blocos estao num {@code Map<Block, BlockColor>}; no vanilla e um IdMapper. O
 * {@code @Accessor("blockColors")} dos mods (Puzzles Lib) recebe esta vista (ver MixinTargets), por isso a prioridade baixa.
 */
@Mixin(value = BlockColors.class, priority = 100)
public abstract class BlockColorsByBlockMixin {
   @Shadow
   @Final
   private IdMapper<BlockColor> blockColors;

   @Unique
   public Map<Block, BlockColor> neobridge$colorsByBlock() {
      IdMapper<BlockColor> colors = this.blockColors;
      return new AbstractMap<>() {
         @Override
         public BlockColor get(Object key) {
            return key instanceof Block block ? colors.byId(BuiltInRegistries.BLOCK.getId(block)) : null;
         }

         @Override
         public BlockColor put(Block block, BlockColor color) {
            BlockColor old = this.get(block);
            colors.addMapping(color, BuiltInRegistries.BLOCK.getId(block));
            return old;
         }

         @Override
         public Set<Entry<Block, BlockColor>> entrySet() {
            return BuiltInRegistries.BLOCK.stream().filter(block -> this.get(block) != null)
               .map(block -> Map.entry(block, this.get(block))).collect(Collectors.toSet());
         }
      };
   }
}
