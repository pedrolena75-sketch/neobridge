package dev.neobridge.mixin.ext.client;

import java.util.Map;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {
   @Shadow
   private Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> playerRenderers;
   @Shadow
   private Map<EntityType<?>, EntityRenderer<?, ?>> renderers;

   public Map<PlayerSkin.Model, EntityRenderer<? extends Player, ?>> getSkinMap() {
      return java.util.Collections.unmodifiableMap(this.playerRenderers);
   }

   public Map<EntityType<?>, EntityRenderer<?, ?>> getRenderers() {
      return java.util.Collections.unmodifiableMap(this.renderers);
   }
}
