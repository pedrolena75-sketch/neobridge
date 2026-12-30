/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import java.util.Map;
import java.util.function.Function;
import net.minecraft.client.model.SkullModel;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.level.block.SkullBlock;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.fml.LogicalSide;
import org.jetbrains.annotations.ApiStatus;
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
      private static final java.util.Map<ModelLayerLocation, Supplier<LayerDefinition>> LAYERS = new java.util.concurrent.ConcurrentHashMap<>();

      public void registerLayerDefinition(ModelLayerLocation layerLocation, Supplier<LayerDefinition> supplier) {
         // o Fabric recusa a segunda vez; no NeoForge vale a ultima
         if (LAYERS.put(layerLocation, supplier) == null) {
            EntityModelLayerRegistry.registerModelLayer(layerLocation, () -> LAYERS.get(layerLocation).get());
         }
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
      /** O nome do Forge. */
      public <R extends net.minecraft.client.renderer.entity.EntityRenderer<? extends net.minecraft.world.entity.player.Player, ?>> R getPlayerSkin(net.minecraft.client.resources.PlayerSkin.Model skinName) {
         return this.getSkin(skinName);
      }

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

    /**
     * Fired for registering additional {@linkplain net.minecraft.client.model.SkullModelBase skull models}.
     *
     * <p>This event is not {@linkplain ICancellableEvent cancellable}, and does not have a result.</p>
     *
     * <p>This event is fired on the mod-specific event bus,
     * only on the {@linkplain LogicalSide#CLIENT logical client}.</p>
     */
    public static class CreateSkullModels extends EntityRenderersEvent {
        private final Map<SkullBlock.Type, Function<EntityModelSet, SkullModelBase>> skullModels;

        @ApiStatus.Internal
        public CreateSkullModels(Map<SkullBlock.Type, Function<EntityModelSet, SkullModelBase>> skullModels) {
            this.skullModels = skullModels;
        }

        /**
         * Registers a {@link SkullModel} for a skull block with the given {@link SkullBlock.Type}.
         *
         * @param type          a unique skull type; an exception will be thrown if multiple mods register models
         *                      for the same type or a mod tries to register a model for a vanilla type
         * @param layerLocation the key that identifies the {@link LayerDefinition} used by the model
         */
        public void registerSkullModel(SkullBlock.Type type, ModelLayerLocation layerLocation) {
            this.registerSkullModel(type, layerLocation, SkullModel::new);
        }

        /**
         * Registers the entity model for a skull block with the given {@link SkullBlock.Type}.
         *
         * @param type          a unique skull type; an exception will be thrown if multiple mods register models
         *                      for the same type or a mod tries to register a model for a vanilla type
         * @param layerLocation the key that identifies the {@link LayerDefinition} used by the model
         * @param factory       the factory to create the skull model instance, taking in the root {@link ModelPart} and
         *                      returning the model.
         */
        public void registerSkullModel(SkullBlock.Type type, ModelLayerLocation layerLocation, Function<ModelPart, SkullModelBase> factory) {
            this.registerSkullModel(type, modelSet -> factory.apply(modelSet.bakeLayer(layerLocation)));
        }

        /**
         * Registers the entity model for a skull block with the given {@link SkullBlock.Type}.
         *
         * @param type    a unique skull type; an exception will be thrown if multiple mods register models for
         *                the same type or a mod tries to register a model for a vanilla type
         * @param factory the factory to create the skull model instance. A typical implementation will simply bake
         *                a model using {@link EntityModelSet#bakeLayer(ModelLayerLocation)} and pass it to the
         *                constructor for {@link SkullModel}
         */
        public void registerSkullModel(SkullBlock.Type type, Function<EntityModelSet, SkullModelBase> factory) {
            if (type instanceof SkullBlock.Types) {
                throw new IllegalArgumentException("Cannot register skull model for vanilla skull type: " + type.getSerializedName());
            }
            if (skullModels.putIfAbsent(type, factory) != null) {
                throw new IllegalArgumentException("Factory already registered for provided skull type: " + type.getSerializedName());
            }
        }
    }
}
