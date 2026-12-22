package dev.neobridge.capability;

import dev.neobridge.NeoBridge;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StoragePreconditions;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/**
 * O caminho inverso de {@link CapabilityFallbacks}: inventarios, tanques e itens-contentor de mods NeoForge passam a
 * existir na Transfer API do Fabric. Assim tubos, funis e maquinas de mods Fabric conseguem mexer neles.
 */
public final class FabricExports {
   private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;
   private static int[] counts = new int[4];

   private FabricExports() {
   }

   /** Blocos com inventario, blocos com tanque, itens-contentor de fluido e blocos com energia exportados. */
   public static int[] counts() {
      return counts.clone();
   }

   /** Chamado depois do RegisterCapabilitiesEvent. */
   public static void install() {
      Set<Block> itemBlocks = Capabilities.ItemHandler.BLOCK.neobridge$blocks();
      if (!itemBlocks.isEmpty()) {
         ItemStorage.SIDED.registerForBlocks(
            (level, pos, state, be, side) -> NeoItemStorage.of(
               Capabilities.ItemHandler.BLOCK.neobridge$provided(level, pos, state, be, side), List.of(level, pos.immutable())
            ),
            itemBlocks.toArray(Block[]::new)
         );
      }

      Set<Block> fluidBlocks = Capabilities.FluidHandler.BLOCK.neobridge$blocks();
      if (!fluidBlocks.isEmpty()) {
         FluidStorage.SIDED.registerForBlocks(
            (level, pos, state, be, side) -> NeoFluidStorage.of(
               Capabilities.FluidHandler.BLOCK.neobridge$provided(level, pos, state, be, side), List.of("fluid", level, pos.immutable())
            ),
            fluidBlocks.toArray(Block[]::new)
         );
      }

      Set<Item> fluidItems = Capabilities.FluidHandler.ITEM.neobridge$items();
      if (!fluidItems.isEmpty()) {
         FluidStorage.ITEM.registerForItems((stack, context) -> new FluidItem(context), fluidItems.toArray(Item[]::new));
      }

      int energyBlocks = 0;
      try {
         energyBlocks = RebornEnergyBridge.exportBlocks();
      } catch (RuntimeException | LinkageError e) {
         NeoBridge.LOG.warn("Ponte de energia com Team Reborn Energy falhou: {}", e.toString());
      }

      counts = new int[]{itemBlocks.size(), fluidBlocks.size(), fluidItems.size(), energyBlocks};

      if (NeoBridge.LOG.isDebugEnabled() || Boolean.getBoolean("neobridge.debugTransfer")) {
         NeoBridge.LOG.info("Blocos exportados para ItemStorage.SIDED: {}",
            itemBlocks.stream().map(b -> net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(b).toString()).sorted().toList());
      }

      int total = itemBlocks.size() + fluidBlocks.size() + fluidItems.size();
      if (total > 0) {
         NeoBridge.LOG.info(
            "Transfer API do Fabric: {} bloco(s) com inventario, {} com tanque e {} item(ns)-contentor de fluido de mods NeoForge",
            itemBlocks.size(), fluidBlocks.size(), fluidItems.size()
         );
      }
   }

   /**
    * Item-contentor de fluido (balde, tanque portatil). Cada operacao corre numa copia do item e troca o item do
    * contexto pelo resultado com {@code context.exchange}, que ja respeita a transacao do Fabric.
    */
   private static final class FluidItem implements Storage<FluidVariant> {
      private final ContainerItemContext context;

      FluidItem(ContainerItemContext context) {
         this.context = context;
      }

      private IFluidHandlerItem handler() {
         ItemVariant variant = this.context.getItemVariant();
         if (variant.isBlank()) {
            return null;
         }

         return Capabilities.FluidHandler.ITEM.getCapability(variant.toStack(1), null);
      }

      @Override
      public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
         StoragePreconditions.notBlankNotNegative(resource, maxAmount);
         IFluidHandlerItem handler = this.handler();
         int mb = (int)Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
         if (handler == null || mb <= 0) {
            return 0L;
         }

         int filled = handler.fill(NeoFluidStorage.toStack(resource, mb), IFluidHandler.FluidAction.EXECUTE);
         return filled > 0 && this.exchange(handler.getContainer(), transaction) ? filled * DROPLETS_PER_MB : 0L;
      }

      @Override
      public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
         StoragePreconditions.notBlankNotNegative(resource, maxAmount);
         IFluidHandlerItem handler = this.handler();
         int mb = (int)Math.min(Integer.MAX_VALUE, maxAmount / DROPLETS_PER_MB);
         if (handler == null || mb <= 0) {
            return 0L;
         }

         FluidStack drained = handler.drain(NeoFluidStorage.toStack(resource, mb), IFluidHandler.FluidAction.EXECUTE);
         return !drained.isEmpty() && this.exchange(handler.getContainer(), transaction) ? drained.getAmount() * DROPLETS_PER_MB : 0L;
      }

      private boolean exchange(ItemStack result, TransactionContext transaction) {
         return this.context.exchange(ItemVariant.of(result), 1L, transaction) == 1L;
      }

      @Override
      public java.util.Iterator<StorageView<FluidVariant>> iterator() {
         IFluidHandlerItem handler = this.handler();
         if (handler == null) {
            return java.util.Collections.emptyIterator();
         }

         java.util.List<StorageView<FluidVariant>> tanks = new java.util.ArrayList<>();
         for (int i = 0; i < handler.getTanks(); i++) {
            FluidStack fluid = handler.getFluidInTank(i);
            long capacity = handler.getTankCapacity(i) * DROPLETS_PER_MB;
            tanks.add(new TankView(this, fluid, capacity));
         }

         return tanks.iterator();
      }
   }

   private record TankView(FluidItem owner, FluidStack fluid, long capacity) implements StorageView<FluidVariant> {
      @Override
      public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
         return this.owner.extract(resource, maxAmount, transaction);
      }

      @Override
      public boolean isResourceBlank() {
         return this.fluid.isEmpty();
      }

      @Override
      public FluidVariant getResource() {
         return this.fluid.isEmpty() ? FluidVariant.blank() : this.fluid.neobridge$variant();
      }

      @Override
      public long getAmount() {
         return this.fluid.getAmount() * DROPLETS_PER_MB;
      }

      @Override
      public long getCapacity() {
         return this.capacity;
      }
   }
}
