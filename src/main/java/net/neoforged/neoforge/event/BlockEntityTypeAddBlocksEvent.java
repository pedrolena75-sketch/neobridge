package net.neoforged.neoforge.event;

import java.util.function.BiPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** Blocos novos que passam a poder ter um block entity ja existente (uma placa ou bau de um mod com a logica do vanilla). */
public class BlockEntityTypeAddBlocksEvent extends Event implements IModBusEvent {
   public void modify(BlockEntityType<?> type, Block... blocks) {
      for (Block block : blocks) {
         type.addSupportedBlock(block);
      }
   }

   public void modify(ResourceKey<BlockEntityType<?>> key, Block... blocks) {
      this.modify(BuiltInRegistries.BLOCK_ENTITY_TYPE.getOrThrow(key), blocks);
   }

   public void modify(BiPredicate<ResourceKey<BlockEntityType<?>>, BlockEntityType<?>> filter, Block... blocks) {
      BuiltInRegistries.BLOCK_ENTITY_TYPE.entrySet().forEach(e -> {
         if (filter.test(e.getKey(), e.getValue())) {
            this.modify(e.getValue(), blocks);
         }
      });
   }
}
