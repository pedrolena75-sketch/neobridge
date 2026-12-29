package dev.neobridge.ext;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlag;

/** O que o FeatureFlagMixins junta as flags. */
public interface ModdedFlag {
   void neobridge$modded();

   interface Builder {
      FeatureFlag create(ResourceLocation name, boolean modded);
   }
}
