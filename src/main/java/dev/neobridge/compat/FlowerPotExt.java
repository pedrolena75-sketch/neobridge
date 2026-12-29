package dev.neobridge.compat;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Os vasos como no NeoForge: a flor e o vaso vazio podem ainda nao estar registados. Os mods chegam ca pelo LateLink. */
public interface FlowerPotExt {
   ThreadLocal<Pending> PENDING = new ThreadLocal<>();

   record Pending(Supplier<FlowerPotBlock> emptyPot, Supplier<? extends Block> flower, BlockBehaviour.Properties properties) {
   }

   /** Para o construtor do NeoForge (ver JarPatcher.CTOR_ARG_ADAPTERS): o vanilla recebe null e o FlowerPotMixin fica com o resto. */
   static Block flower(Supplier<FlowerPotBlock> emptyPot, Supplier<? extends Block> flower, BlockBehaviour.Properties properties) {
      PENDING.set(new Pending(emptyPot, flower, properties));
      return null;
   }

   static BlockBehaviour.Properties properties() {
      return PENDING.get().properties();
   }

   Pending neobridge$fromMod();

   Map<ResourceLocation, Supplier<? extends Block>> neobridge$fullPots();

   default FlowerPotBlock getEmptyPot() {
      Pending mod = this.neobridge$fromMod();
      return mod == null ? (FlowerPotBlock)Blocks.FLOWER_POT : mod.emptyPot() == null ? (FlowerPotBlock)(Object)this : mod.emptyPot().get();
   }

   default void addPlant(ResourceLocation flower, Supplier<? extends Block> fullPot) {
      if (this.getEmptyPot() != (Object)this) {
         throw new IllegalArgumentException("Cannot add plant to non-empty pot: " + this + " (Please call addPlant on the empty pot instead)");
      }

      this.neobridge$fullPots().put(flower, fullPot);
   }

   default Map<ResourceLocation, Supplier<? extends Block>> getFullPotsView() {
      return Collections.unmodifiableMap(this.neobridge$fullPots());
   }
}
