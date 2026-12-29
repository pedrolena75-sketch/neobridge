package dev.neobridge.mixin.ext;

import com.google.common.base.Preconditions;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.ext.ModdedFlag;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlag;
import net.minecraft.world.flag.FeatureFlagRegistry;
import net.minecraft.world.flag.FeatureFlags;
import net.neoforged.neoforge.common.util.flag.FeatureFlagLoader;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * As flags que os mods declaram no neoforge.mods.toml (featureFlags).
 * shortcut: cabem 60, ao todo, nas 64 do jogo; o NeoForge nao tem limite. Alargar o FeatureFlagSet se um pack passar disso.
 */
public final class FeatureFlagMixins {
   private FeatureFlagMixins() {
   }

   @Mixin(FeatureFlags.class)
   public abstract static class Load {
      @WrapOperation(
         method = "<clinit>",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/flag/FeatureFlagRegistry$Builder;build()Lnet/minecraft/world/flag/FeatureFlagRegistry;")
      )
      private static FeatureFlagRegistry neobridge$load(FeatureFlagRegistry.Builder builder, Operation<FeatureFlagRegistry> original) {
         FeatureFlagLoader.loadModdedFlags(builder);
         return original.call(builder);
      }
   }

   @Mixin(FeatureFlag.class)
   public abstract static class Flag implements ModdedFlag {
      @Unique
      private boolean neobridge$modded;

      @Override
      public void neobridge$modded() {
         this.neobridge$modded = true;
      }

      public boolean isModded() {
         return this.neobridge$modded;
      }
   }

   @Mixin(FeatureFlagRegistry.Builder.class)
   public abstract static class Builder implements ModdedFlag.Builder {
      @Shadow
      public abstract FeatureFlag create(ResourceLocation name);

      @Override
      public FeatureFlag create(ResourceLocation name, boolean modded) {
         FeatureFlag flag = this.create(name);
         if (modded) {
            ((ModdedFlag)flag).neobridge$modded();
         }

         return flag;
      }
   }

   @Mixin(FeatureFlagRegistry.class)
   public abstract static class Registry {
      @Shadow
      @Final
      private Map<ResourceLocation, FeatureFlag> names;

      public FeatureFlag getFlag(ResourceLocation name) {
         return Preconditions.checkNotNull(this.names.get(name), "Flag %s was not registered", name);
      }

      public Map<ResourceLocation, FeatureFlag> getAllFlags() {
         return this.names;
      }

      public boolean hasAnyModdedFlags() {
         return this.names.keySet().stream().anyMatch(name -> !name.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE));
      }
   }
}
