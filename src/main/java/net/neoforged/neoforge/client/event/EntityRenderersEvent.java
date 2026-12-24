package net.neoforged.neoforge.client.event;

import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public abstract class EntityRenderersEvent extends Event implements IModBusEvent {
   protected EntityRenderersEvent() {
   }

   public static class RegisterLayerDefinitions extends EntityRenderersEvent {
      public void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
         EntityModelLayerRegistry.registerModelLayer(layerLocation, supplier::get);
      }
   }

   public static class AddLayers extends EntityRenderersEvent {
      private final java.util.Map<EntityType<?>, net.minecraft.client.renderer.entity.EntityRenderer<?, ?>> renderers;
      private final java.util.Map<net.minecraft.client.resources.PlayerSkin.Model, net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player, ?>> skinMap;
      private final net.minecraft.client.renderer.entity.EntityRendererProvider.Context context;

      public AddLayers(
         java.util.Map<EntityType<?>, net.minecraft.client.renderer.entity.EntityRenderer<?, ?>> renderers,
         java.util.Map<net.minecraft.client.resources.PlayerSkin.Model, net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player, ?>> skinMap,
         net.minecraft.client.renderer.entity.EntityRendererProvider.Context context
      ) {
         this.renderers = renderers;
         this.skinMap = skinMap;
         this.context = context;
      }

      public java.util.Set<net.minecraft.client.resources.PlayerSkin.Model> getSkins() {
         return this.skinMap.keySet();
      }

      @SuppressWarnings("unchecked")
      public <R extends net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player, ?>> R getSkin(net.minecraft.client.resources.PlayerSkin.Model skinName) {
         return (R)this.skinMap.get(skinName);
      }

      @SuppressWarnings("unchecked")
      public <T extends Entity, R extends net.minecraft.client.renderer.entity.EntityRenderer<T, ?>> R getRenderer(EntityType<? extends T> entityType) {
         return (R)this.renderers.get(entityType);
      }

      public java.util.Set<EntityType<?>> getEntityTypes() {
         return this.renderers.keySet();
      }

      public net.minecraft.client.model.geom.EntityModelSet getEntityModels() {
         return this.context.getModelSet();
      }

      public net.minecraft.client.renderer.entity.EntityRendererProvider.Context getContext() {
         return this.context;
      }
   }

   public static class RegisterRenderers extends EntityRenderersEvent {
      public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> entityType, EntityRendererProvider<T> provider) {
         EntityRendererRegistry.register(entityType, provider);
      }

      public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type, BlockEntityRendererProvider<T> provider) {
         BlockEntityRenderers.register(type, provider);
      }
   }
}
