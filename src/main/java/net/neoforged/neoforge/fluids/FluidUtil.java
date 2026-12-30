package net.neoforged.neoforge.fluids;

import java.util.Optional;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageView;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.capability.wrappers.BlockWrapper;
import net.neoforged.neoforge.fluids.capability.wrappers.BucketPickupHandlerWrapper;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;

/** Utilidades de fluido com itens: o lado do item usa a Transfer API do Fabric (baldes vanilla e de mods Fabric). */
public final class FluidUtil {
   private static final long DROPLETS_PER_MB = FluidConstants.BUCKET / 1000L;

   private FluidUtil() {
   }

   public static Optional<FluidStack> getFluidContained(ItemStack container) {
      if (container.isEmpty()) {
         return Optional.empty();
      }

      Storage<FluidVariant> storage = ContainerItemContext.withConstant(container).find(FluidStorage.ITEM);
      if (storage == null) {
         return Optional.empty();
      }

      for (StorageView<FluidVariant> view : storage.nonEmptyViews()) {
         FluidVariant variant = view.getResource();
         return Optional.of(new FluidStack(variant.getFluid().builtInRegistryHolder(), (int)(view.getAmount() / DROPLETS_PER_MB), variant.getComponents()));
      }

      return Optional.empty();
   }

   /** Esvazia ou enche o item da mao do jogador contra o handler (como clicar num tanque com um balde). */
   public static boolean interactWithFluidHandler(Player player, InteractionHand hand, IFluidHandler handler) {
      Storage<FluidVariant> item = ContainerItemContext.forPlayerInteraction(player, hand).find(FluidStorage.ITEM);
      if (item == null) {
         return false;
      }

      try (Transaction tx = Transaction.openOuter()) {
         for (StorageView<FluidVariant> view : item.nonEmptyViews()) {
            FluidVariant variant = view.getResource();
            FluidStack offer = new FluidStack(variant.getFluid().builtInRegistryHolder(), (int)(view.getAmount() / DROPLETS_PER_MB), variant.getComponents());
            int accepted = handler.fill(offer, IFluidHandler.FluidAction.SIMULATE);
            if (accepted > 0) {
               long extracted = item.extract(variant, accepted * DROPLETS_PER_MB, tx);
               if (extracted > 0L) {
                  handler.fill(offer.copyWithAmount((int)(extracted / DROPLETS_PER_MB)), IFluidHandler.FluidAction.EXECUTE);
                  tx.commit();
                  return true;
               }
            }
         }
      }

      try (Transaction tx = Transaction.openOuter()) {
         FluidStack available = handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.SIMULATE);
         if (!available.isEmpty()) {
            long inserted = item.insert(available.neobridge$variant(), available.getAmount() * DROPLETS_PER_MB, tx);
            if (inserted > 0L) {
               handler.drain(available.copyWithAmount((int)(inserted / DROPLETS_PER_MB)), IFluidHandler.FluidAction.EXECUTE);
               tx.commit();
               return true;
            }
         }
      }

      return false;
   }

   /** Os getFluidHandler do Forge devolvem LazyOptional; o ForgeCallsVisitor manda para aqui as chamadas. */
   public static net.neoforged.neoforge.common.util.LazyOptional<IFluidHandlerItem> neobridge$lazyFluidHandler(ItemStack stack) {
      return getFluidHandler(stack).map(h -> net.neoforged.neoforge.common.util.LazyOptional.of(() -> h)).orElseGet(net.neoforged.neoforge.common.util.LazyOptional::empty);
   }

   public static net.neoforged.neoforge.common.util.LazyOptional<IFluidHandler> neobridge$lazyFluidHandler(Level level, BlockPos pos, Direction side) {
      return getFluidHandler(level, pos, side).map(h -> net.neoforged.neoforge.common.util.LazyOptional.of(() -> h)).orElseGet(net.neoforged.neoforge.common.util.LazyOptional::empty);
   }

   public static Optional<IFluidHandlerItem> getFluidHandler(ItemStack stack) {
      return Optional.ofNullable(((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)stack).getCapability(Capabilities.FluidHandler.ITEM));
   }

   public static Optional<IFluidHandler> getFluidHandler(Level level, BlockPos pos, Direction side) {
      return Optional.ofNullable(((net.neoforged.neoforge.common.extensions.ILevelExtension)level).getCapability(Capabilities.FluidHandler.BLOCK, pos, side));
   }

   public static FluidStack tryFluidTransfer(IFluidHandler destination, IFluidHandler source, int maxAmount, boolean doTransfer) {
      FluidStack drainable = source.drain(maxAmount, IFluidHandler.FluidAction.SIMULATE);
      return drainable.isEmpty() ? FluidStack.EMPTY : transfer(destination, source, drainable, doTransfer);
   }

   public static FluidStack tryFluidTransfer(IFluidHandler destination, IFluidHandler source, FluidStack resource, boolean doTransfer) {
      FluidStack drainable = source.drain(resource, IFluidHandler.FluidAction.SIMULATE);
      return !drainable.isEmpty() && FluidStack.isSameFluidSameComponents(resource, drainable)
         ? transfer(destination, source, drainable, doTransfer)
         : FluidStack.EMPTY;
   }

   private static FluidStack transfer(IFluidHandler destination, IFluidHandler source, FluidStack drainable, boolean doTransfer) {
      int fillable = destination.fill(drainable, IFluidHandler.FluidAction.SIMULATE);
      if (fillable > 0) {
         drainable.setAmount(fillable);
         if (!doTransfer) {
            return drainable;
         }

         FluidStack drained = source.drain(drainable, IFluidHandler.FluidAction.EXECUTE);
         if (!drained.isEmpty()) {
            drained.setAmount(destination.fill(drained, IFluidHandler.FluidAction.EXECUTE));
            return drained;
         }
      }

      return FluidStack.EMPTY;
   }

   public static FluidActionResult tryFillContainer(ItemStack container, IFluidHandler source, int maxAmount, Player player, boolean doFill) {
      return getFluidHandler(container.copyWithCount(1)).map(handler -> {
         FluidStack simulated = tryFluidTransfer(handler, source, maxAmount, false);
         if (simulated.isEmpty()) {
            return FluidActionResult.FAILURE;
         }

         if (doFill) {
            tryFluidTransfer(handler, source, maxAmount, true);
         } else {
            handler.fill(simulated, IFluidHandler.FluidAction.EXECUTE);
         }

         return new FluidActionResult(handler.getContainer());
      }).orElse(FluidActionResult.FAILURE);
   }

   public static FluidActionResult tryEmptyContainer(ItemStack container, IFluidHandler destination, int maxAmount, Player player, boolean doDrain) {
      return getFluidHandler(container.copyWithCount(1)).map(handler -> {
         FluidStack moved = tryFluidTransfer(destination, handler, maxAmount, doDrain);
         if (moved.isEmpty()) {
            return FluidActionResult.FAILURE;
         }

         if (!doDrain) {
            handler.drain(moved, IFluidHandler.FluidAction.EXECUTE);
         }

         return new FluidActionResult(handler.getContainer());
      }).orElse(FluidActionResult.FAILURE);
   }

   public static FluidActionResult tryFillContainerAndStow(
      ItemStack container, IFluidHandler fluidSource, IItemHandler inventory, int maxAmount, Player player, boolean doFill
   ) {
      return stow(container, inventory, player, doFill, execute -> tryFillContainer(container, fluidSource, maxAmount, player, execute));
   }

   public static FluidActionResult tryEmptyContainerAndStow(
      ItemStack container, IFluidHandler fluidDestination, IItemHandler inventory, int maxAmount, Player player, boolean doDrain
   ) {
      return stow(container, inventory, player, doDrain, execute -> tryEmptyContainer(container, fluidDestination, maxAmount, player, execute));
   }

   /** Com pilhas de varios itens so um e usado, e o resultado vai para o inventario (ou para o jogador, se nao couber). */
   private static FluidActionResult stow(
      ItemStack container, IItemHandler inventory, Player player, boolean execute, java.util.function.Function<Boolean, FluidActionResult> action
   ) {
      if (container.isEmpty()) {
         return FluidActionResult.FAILURE;
      }

      if (player != null && player.getAbilities().instabuild) {
         return action.apply(execute).isSuccess() ? new FluidActionResult(container) : FluidActionResult.FAILURE;
      }

      if (container.getCount() == 1) {
         FluidActionResult real = action.apply(execute);
         return real.isSuccess() ? real : FluidActionResult.FAILURE;
      }

      FluidActionResult simulated = action.apply(false);
      if (simulated.isSuccess()) {
         ItemStack remainder = ItemHandlerHelper.insertItemStacked(inventory, simulated.getResult(), true);
         if (remainder.isEmpty() || player != null) {
            FluidActionResult real = action.apply(execute);
            remainder = ItemHandlerHelper.insertItemStacked(inventory, real.getResult(), !execute);
            if (!remainder.isEmpty() && player != null && execute) {
               ItemHandlerHelper.giveItemToPlayer(player, remainder);
            }

            ItemStack rest = container.copy();
            rest.shrink(1);
            return new FluidActionResult(rest);
         }
      }

      return FluidActionResult.FAILURE;
   }

   public static boolean interactWithFluidHandler(Player player, InteractionHand hand, Level level, BlockPos pos, Direction side) {
      return getFluidHandler(level, pos, side).map(handler -> interactWithFluidHandler(player, hand, handler)).orElse(false);
   }

   /** Enche o recipiente com o fluido que esta no mundo, ou num bloco com tanque. */
   public static FluidActionResult tryPickUpFluid(ItemStack emptyContainer, Player player, Level level, BlockPos pos, Direction side) {
      if (emptyContainer.isEmpty() || level == null || pos == null) {
         return FluidActionResult.FAILURE;
      }

      BlockState state = level.getBlockState(pos);
      IFluidHandler source = state.getBlock() instanceof BucketPickup pickup
         ? new BucketPickupHandlerWrapper(player, pickup, level, pos)
         : getFluidHandler(level, pos, side).orElse(null);
      return source == null ? FluidActionResult.FAILURE : tryFillContainer(emptyContainer, source, Integer.MAX_VALUE, player, true);
   }

   /** Despeja o fluido do recipiente no mundo. */
   public static FluidActionResult tryPlaceFluid(Player player, Level level, InteractionHand hand, BlockPos pos, ItemStack container, FluidStack resource) {
      return getFluidHandler(container.copyWithCount(1))
         .filter(handler -> tryPlaceFluid(player, level, hand, pos, handler, resource))
         .map(handler -> new FluidActionResult(handler.getContainer()))
         .orElse(FluidActionResult.FAILURE);
   }

   public static boolean tryPlaceFluid(Player player, Level level, InteractionHand hand, BlockPos pos, IFluidHandler fluidSource, FluidStack resource) {
      if (level == null || pos == null || resource.isEmpty() || fluidSource.drain(resource, IFluidHandler.FluidAction.SIMULATE).isEmpty()) {
         return false;
      }

      Fluid fluid = resource.getFluid();
      FluidType type = FluidType.of(fluid);
      BlockState destination = level.getBlockState(pos);
      if (level.dimensionType().ultraWarm() && fluid.is(net.minecraft.tags.FluidTags.WATER)) {
         FluidStack evaporated = fluidSource.drain(resource, IFluidHandler.FluidAction.EXECUTE);
         if (!evaporated.isEmpty()) {
            type.onVaporize(player, level, pos, evaporated);
         }
         return !evaporated.isEmpty();
      }

      BlockPlaceContext context = new BlockPlaceContext(
         level, player, player == null ? InteractionHand.MAIN_HAND : hand, player == null ? ItemStack.EMPTY : player.getItemInHand(hand),
         new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false)
      );
      boolean container = destination.getBlock() instanceof LiquidBlockContainer liquid && liquid.canPlaceLiquid(player, level, pos, destination, fluid);
      if (!container && !level.isEmptyBlock(pos) && !destination.canBeReplaced(context) && !destination.canBeReplaced(fluid)) {
         return false;
      }

      BlockState block = fluid.defaultFluidState().createLegacyBlock();
      if (!container && block.isAir()) {
         return false;
      }
      IFluidHandler target = container
         ? new BlockWrapper.LiquidContainerBlockWrapper((LiquidBlockContainer)destination.getBlock(), level, pos)
         : new BlockWrapper(block, level, pos);
      if (tryFluidTransfer(target, fluidSource, resource, true).isEmpty()) {
         return false;
      }

      SoundEvent sound = type.getSound(resource, SoundActions.BUCKET_EMPTY);
      if (sound != null) {
         level.playSound(player, pos, sound, SoundSource.BLOCKS, 1.0F, 1.0F);
      }
      return true;
   }

   /** Parte com queda de itens o que o fluido vai ocupar (ervas, neve), se nao for ele proprio um liquido. */
   public static void destroyBlockOnFluidPlacement(Level level, BlockPos pos) {
      if (!level.isClientSide) {
         BlockState state = level.getBlockState(pos);
         if (!state.isAir() && !state.liquid() && (!state.isSolid() || state.canBeReplaced())) {
            level.destroyBlock(pos, true);
         }
      }
   }

   public static ItemStack getFilledBucket(FluidStack fluidStack) {
      return fluidStack.isEmpty() ? ItemStack.EMPTY : new ItemStack(fluidStack.getFluid().getBucket());
   }
}
