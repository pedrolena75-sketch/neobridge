/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.capabilities;

import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.IItemHandler;

/** As capabilities que o proprio Forge traz. Ligadas as do NeoForge, que o NeoBridge ja liga ao Fabric. */
public class ForgeCapabilities {
   public static final Capability<IItemHandler> ITEM_HANDLER = CapabilityManager.of(IItemHandler.class);
   public static final Capability<IFluidHandler> FLUID_HANDLER = CapabilityManager.of(IFluidHandler.class);
   public static final Capability<IFluidHandlerItem> FLUID_HANDLER_ITEM = CapabilityManager.of(IFluidHandlerItem.class);
   public static final Capability<IEnergyStorage> ENERGY = CapabilityManager.of(IEnergyStorage.class);

   private ForgeCapabilities() {
   }
}
