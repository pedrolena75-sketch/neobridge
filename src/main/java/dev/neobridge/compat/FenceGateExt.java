package dev.neobridge.compat;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.WoodType;

/** A cancela do NeoForge sem tipo de madeira, so com os sons: o vanilla recebe um tipo feito de proposito (por registar). */
public interface FenceGateExt {
   ThreadLocal<BlockBehaviour.Properties> PENDING = new ThreadLocal<>();

   static WoodType woodType(BlockBehaviour.Properties properties, SoundEvent open, SoundEvent close) {
      PENDING.set(properties);
      SoundType sound = ((FenceGateExt)properties).neobridge$soundType();
      return new WoodType("neobridge_custom_gate", BlockSetType.OAK, sound, sound, close, open);
   }

   static BlockBehaviour.Properties properties() {
      BlockBehaviour.Properties properties = PENDING.get();
      PENDING.remove();
      return properties;
   }

   SoundType neobridge$soundType();
}
