package net.neoforged.neoforge.client.extensions.common;

import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

/** Renderizadores customizados de itens viram entradas do BuiltinItemRendererRegistry do Fabric. */
public class RegisterClientExtensionsEvent extends Event implements IModBusEvent {
   public void registerItem(IClientItemExtensions extensions, ItemLike... items) {
      for (ItemLike like : items) {
         Item item = like.asItem();
         IClientItemExtensions.NEOBRIDGE$BY_ITEM.put(item, extensions);
         BlockEntityWithoutLevelRenderer custom = null;
         try {
            custom = extensions.getCustomRenderer();
         } catch (RuntimeException ignored) {
         }

         if (custom != null && custom != net.minecraft.client.Minecraft.getInstance().getItemRenderer().blockEntityRenderer) {
            BlockEntityWithoutLevelRenderer renderer = custom;
            try {
               BuiltinItemRendererRegistry.INSTANCE.register(item, renderer::renderByItem);
            } catch (IllegalArgumentException alreadyRegistered) {
               dev.neobridge.NeoBridge.LOG.debug("Item {} ja tem renderizador builtin", item);
            }
         }
      }
   }

   public void registerItem(IClientItemExtensions extensions, Item... items) {
      this.registerItem(extensions, (ItemLike[])items);
   }

   @SafeVarargs
   public final void registerItem(IClientItemExtensions extensions, net.minecraft.core.Holder<Item>... items) {
      for (net.minecraft.core.Holder<Item> holder : items) {
         this.registerItem(extensions, (ItemLike)holder.value());
      }
   }

   public boolean isItemRegistered(Item item) {
      return IClientItemExtensions.NEOBRIDGE$BY_ITEM.containsKey(item);
   }

   public void registerBlock(IClientBlockExtensions extensions, Block... blocks) {
      for (Block block : blocks) {
         IClientBlockExtensions.NEOBRIDGE$BY_BLOCK.put(block, extensions);
      }
   }

   public boolean isBlockRegistered(Block block) {
      return IClientBlockExtensions.NEOBRIDGE$BY_BLOCK.containsKey(block);
   }

   @SafeVarargs
   public final void registerBlock(IClientBlockExtensions extensions, net.minecraft.core.Holder<Block>... blocks) {
      for (net.minecraft.core.Holder<Block> holder : blocks) {
         this.registerBlock(extensions, holder.value());
      }
   }

   /** Aspeto dos fluidos: no mundo quem os desenha e o FluidRenderHandler do Fabric. */
   public void registerFluidType(IClientFluidTypeExtensions extensions, net.neoforged.neoforge.fluids.FluidType... fluidTypes) {
      for (net.neoforged.neoforge.fluids.FluidType type : fluidTypes) {
         IClientFluidTypeExtensions.NEOBRIDGE$BY_TYPE.put(type, extensions);
         for (net.minecraft.world.level.material.Fluid fluid : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
            if (((net.neoforged.neoforge.common.extensions.IFluidExtension)fluid).getFluidType() == type) {
               IClientFluidTypeExtensions.neobridge$registerRenderer(fluid, extensions);
            }
         }
      }
   }

   @SafeVarargs
   public final void registerFluidType(IClientFluidTypeExtensions extensions, net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType>... fluidTypes) {
      for (net.minecraft.core.Holder<net.neoforged.neoforge.fluids.FluidType> holder : fluidTypes) {
         this.registerFluidType(extensions, holder.value());
      }
   }

   public void registerMobEffect(Object extensions, Object... mobEffects) {
   }

}
