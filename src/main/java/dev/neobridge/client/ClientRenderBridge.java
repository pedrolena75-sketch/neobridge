package dev.neobridge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.neobridge.event.BridgeEventBus;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/** RenderLevelStageEvent e RenderHighlightEvent a partir dos WorldRenderEvents do Fabric; modelos extra via ModelLoadingPlugin. */
public final class ClientRenderBridge {
   /** Os modelos do RegisterAdditional desta volta (ver ModelBakeryRenderTypesMixin). */
   public static volatile Set<net.minecraft.resources.ResourceLocation> additionalModels = Set.of();

   /** Esses modelos ja cozidos. A Fabric API tira-os do resultado antes do BakingCompleted, e o Pipez so os le ai. */
   public static volatile java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.resources.model.BakedModel> standaloneModels = java.util.Map.of();

   /** Os modelos das cabecas dos mods, por tipo (ver SkullModels no RenderEventsMixins). */
   public static final java.util.Map<net.minecraft.world.level.block.SkullBlock.Type, java.util.function.Function<net.minecraft.client.model.geom.EntityModelSet, net.minecraft.client.model.SkullModelBase>> SKULLS = new java.util.HashMap<>();

   private ClientRenderBridge() {
   }

   static void install() {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      WorldRenderEvents.AFTER_SETUP.register(ctx -> stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_SKY));
      WorldRenderEvents.BEFORE_ENTITIES.register(ctx -> {
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS);
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS);
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS);
      });
      WorldRenderEvents.AFTER_ENTITIES.register(ctx -> {
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_ENTITIES);
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES);
      });
      WorldRenderEvents.AFTER_TRANSLUCENT.register(ctx -> {
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS);
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_TRIPWIRE_BLOCKS);
         stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_PARTICLES);
      });
      WorldRenderEvents.LAST.register(ctx -> stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_WEATHER));
      WorldRenderEvents.END.register(ctx -> stage(bus, ctx, RenderLevelStageEvent.Stage.AFTER_LEVEL));
      WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((ctx, hit) -> {
         if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK || !bus.hasListeners(RenderHighlightEvent.Block.class)) {
            return true;
         }

         return !bus.post(new RenderHighlightEvent.Block(ctx.worldRenderer(), ctx.camera(), blockHit, ctx.tickCounter(), poseStack(ctx), ctx.consumers(), false)).isCanceled();
      });
      ModelLoadingPlugin.register(pluginContext -> {
         Set<net.minecraft.resources.ResourceLocation> extra = new HashSet<>();
         ModLoader.postEvent(new ModelEvent.RegisterAdditional(extra::add));
         additionalModels = extra;
         pluginContext.addModels(extra);
      });
   }

   /** Como no NeoForge 21.1: PoseStack novo com a rotacao da camera ja aplicada. */
   private static PoseStack poseStack(WorldRenderContext ctx) {
      PoseStack stack = new PoseStack();
      stack.mulPose(ctx.positionMatrix());
      return stack;
   }

   private static void stage(BridgeEventBus bus, WorldRenderContext ctx, RenderLevelStageEvent.Stage stage) {
      if (bus.hasListeners(RenderLevelStageEvent.class)) {
         bus.post(
            new RenderLevelStageEvent(
               stage,
               ctx.world(),
               ctx.worldRenderer(),
               poseStack(ctx),
               ctx.positionMatrix(),
               ctx.projectionMatrix(),
               (int)ctx.world().getGameTime(),
               ctx.tickCounter(),
               ctx.camera(),
               ctx.frustum(),
               java.util.List.of()
            )
         );
      }
   }
}
