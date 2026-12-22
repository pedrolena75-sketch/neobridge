package dev.neobridge.mixin.ext;

import dev.neobridge.capability.ForgeCaps;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.capabilities.Capability;
import net.neoforged.neoforge.common.capabilities.ICapabilityProvider;
import net.neoforged.neoforge.common.util.LazyOptional;
import org.spongepowered.asm.mixin.Mixin;

/**
 * O getCapability do Forge nas classes do jogo, como o Forge faz com os seus patches. Um mod Forge que sobreponha o
 * metodo no seu BlockEntity continua a chamar super e cai aqui; quem nao o sobrepoe (um bau vanilla, um bloco de um mod
 * Fabric) responde pelo que a Transfer API do Fabric souber (ver ForgeCaps).
 */
public final class ForgeCapabilityMixins {
   private ForgeCapabilityMixins() {
   }

   @Mixin(BlockEntity.class)
   public abstract static class OfBlockEntity implements ICapabilityProvider {
      @Override
      public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
         return ForgeCaps.ofBlockEntity((BlockEntity)(Object)this, cap, side);
      }
   }

   @Mixin(ItemStack.class)
   public abstract static class OfItemStack implements ICapabilityProvider {
      @Override
      public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
         return ForgeCaps.ofItemStack((ItemStack)(Object)this, cap, side);
      }
   }

   @Mixin(Entity.class)
   public abstract static class OfEntity implements ICapabilityProvider {
      @Override
      public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
         return ForgeCaps.ofEntity((Entity)(Object)this, cap, side);
      }
   }
}
