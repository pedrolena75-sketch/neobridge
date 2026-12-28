package net.neoforged.neoforge.fluids;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.fluids.capability.wrappers.CauldronWrapper;

/** Que fluido, e quanto, representa cada bloco de caldeirao. */
public final class CauldronFluidContent {
   private static final Map<Block, CauldronFluidContent> BLOCK_TO_CAULDRON = new HashMap<>();
   private static final Map<Fluid, CauldronFluidContent> FLUID_TO_CAULDRON = new HashMap<>();
   public final Block block;
   public final Fluid fluid;
   /** Quantidade com o caldeirao cheio. */
   public final int totalAmount;
   public final int maxLevel;
   /** Null quando o caldeirao so existe cheio. */
   public final IntegerProperty levelProperty;

   static {
      register(Blocks.CAULDRON, Fluids.EMPTY, FluidType.BUCKET_VOLUME, null);
      register(Blocks.WATER_CAULDRON, Fluids.WATER, FluidType.BUCKET_VOLUME, LayeredCauldronBlock.LEVEL);
      register(Blocks.LAVA_CAULDRON, Fluids.LAVA, FluidType.BUCKET_VOLUME, null);
   }

   private CauldronFluidContent(Block block, Fluid fluid, int totalAmount, int maxLevel, IntegerProperty levelProperty) {
      this.block = block;
      this.fluid = fluid;
      this.totalAmount = totalAmount;
      this.maxLevel = maxLevel;
      this.levelProperty = levelProperty;
   }

   public int currentLevel(BlockState state) {
      if (this.fluid == Fluids.EMPTY) {
         return 0;
      }
      return this.levelProperty == null ? 1 : state.getValue(this.levelProperty);
   }

   public static CauldronFluidContent getForBlock(Block block) {
      return BLOCK_TO_CAULDRON.get(block);
   }

   public static CauldronFluidContent getForFluid(Fluid fluid) {
      return FLUID_TO_CAULDRON.get(fluid);
   }

   public static void init() {
      dev.neobridge.NeoModManager.postToAll(c -> new RegisterCauldronFluidContentEvent(), "registrar caldeiroes");
   }

   static void register(Block block, Fluid fluid, int totalAmount, IntegerProperty levelProperty) {
      if (totalAmount <= 0) {
         throw new IllegalArgumentException("Quantidade invalida para o caldeirao " + block + ": " + totalAmount);
      }
      int maxLevel = levelProperty == null ? 1 : levelProperty.getPossibleValues().stream().mapToInt(Integer::intValue).max().orElse(0);
      if (maxLevel <= 0) {
         throw new IllegalArgumentException("O caldeirao " + block + " nao tem niveis");
      }
      CauldronFluidContent content = new CauldronFluidContent(block, fluid, totalAmount, maxLevel, levelProperty);
      if (BLOCK_TO_CAULDRON.putIfAbsent(block, content) != null) {
         throw new IllegalArgumentException("O caldeirao " + block + " ja tem um fluido");
      }
      FLUID_TO_CAULDRON.putIfAbsent(fluid, content);
   }

   public static void registerCapabilities(RegisterCapabilitiesEvent event) {
      for (Block block : BLOCK_TO_CAULDRON.keySet()) {
         event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, blockEntity, side) -> new CauldronWrapper(level, pos), block);
      }
   }
}
