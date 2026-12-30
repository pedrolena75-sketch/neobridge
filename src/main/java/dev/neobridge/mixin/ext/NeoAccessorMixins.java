package dev.neobridge.mixin.ext;

import java.util.Map;
import java.util.Set;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.RegistrationInfo;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.mixins.BlockEntityTypeAccessor;
import net.neoforged.neoforge.mixins.MappedRegistryAccessor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Os acessores do proprio NeoForge, que ha mods a usar (HammerLib). */
public final class NeoAccessorMixins {
   private NeoAccessorMixins() {
   }

   @Mixin(BlockEntityType.class)
   public abstract static class BlockEntityTypes implements BlockEntityTypeAccessor {
      @Override
      public void neoforge$setValidBlocks(Set<Block> validBlocks) {
         ((BlockEntityType<?>)(Object)this).validBlocks = validBlocks;
      }
   }

   @Mixin(MappedRegistry.class)
   public abstract static class Registries<T> implements MappedRegistryAccessor<T> {
      @Shadow
      @Final
      private Map<ResourceKey<T>, RegistrationInfo> registrationInfos;

      @Override
      public Map<ResourceKey<T>, RegistrationInfo> neoforge$getRegistrationInfos() {
         return this.registrationInfos;
      }
   }
}
