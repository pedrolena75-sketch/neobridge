package dev.neobridge.mixin.ext;

import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Level.class)
public abstract class LevelExtensionMixin implements ILevelExtension {
   @Unique
   private double neobridge$maxEntityRadius = 2.0;

   @Override
   public double getMaxEntityRadius() {
      return this.neobridge$maxEntityRadius;
   }

   @Override
   public double increaseMaxEntityRadius(double value) {
      this.neobridge$maxEntityRadius = Math.max(this.neobridge$maxEntityRadius, value);
      return this.neobridge$maxEntityRadius;
   }
}
