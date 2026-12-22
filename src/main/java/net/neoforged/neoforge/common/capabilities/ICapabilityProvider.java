package net.neoforged.neoforge.common.capabilities;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.common.util.LazyOptional;
import org.jetbrains.annotations.Nullable;

/** O que o Forge poe nos BlockEntity, ItemStack, Entity e Level, e o que os mods implementam para responder. */
public interface ICapabilityProvider {
   <T> LazyOptional<T> getCapability(Capability<T> cap, @Nullable Direction side);

   default <T> LazyOptional<T> getCapability(Capability<T> cap) {
      return this.getCapability(cap, null);
   }
}
