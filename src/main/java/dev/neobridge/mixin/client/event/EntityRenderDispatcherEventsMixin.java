package dev.neobridge.mixin.client.event;

import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** EntityRenderersEvent.AddLayers: depois de os renderizadores serem (re)criados, os mods acrescentam camadas. */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherEventsMixin {
   @Shadow
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;
   @Shadow
   private Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> playerRenderers;
   @Shadow
   @Final
   private ItemRenderer itemRenderer;
   @Shadow
   @Final
   private BlockRenderDispatcher blockRenderDispatcher;
   @Shadow
   @Final
   private ItemInHandRenderer itemInHandRenderer;
   @Shadow
   @Final
   private Font font;
   @Shadow
   @Final
   private EntityModelSet entityModels;

   @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
   private void neobridge$addLayers(ResourceManager resourceManager, CallbackInfo ci) {
      EntityRendererProvider.Context context = new EntityRendererProvider.Context(
         (EntityRenderDispatcher)(Object)this, this.itemRenderer, this.blockRenderDispatcher, this.itemInHandRenderer, resourceManager, this.entityModels, this.font
      );
      ModLoader.postEvent(new EntityRenderersEvent.AddLayers(this.renderers, this.playerRenderers, context));
   }
}
