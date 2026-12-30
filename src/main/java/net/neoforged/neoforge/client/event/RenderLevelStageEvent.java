package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import org.joml.Matrix4f;

public class RenderLevelStageEvent extends Event {
   private final RenderLevelStageEvent.Stage stage;
   private final LevelRenderer levelRenderer;
   private final PoseStack poseStack;
   private final Matrix4f modelViewMatrix;
   private final Matrix4f projectionMatrix;
   private final int renderTick;
   private final DeltaTracker partialTick;
   private final Camera camera;
   private final Frustum frustum;

   public RenderLevelStageEvent(
      RenderLevelStageEvent.Stage stage,
      LevelRenderer levelRenderer,
      PoseStack poseStack,
      Matrix4f modelViewMatrix,
      Matrix4f projectionMatrix,
      int renderTick,
      DeltaTracker partialTick,
      Camera camera,
      Frustum frustum
   ) {
      this.stage = stage;
      this.levelRenderer = levelRenderer;
      this.poseStack = poseStack != null ? poseStack : new PoseStack();
      this.modelViewMatrix = modelViewMatrix;
      this.projectionMatrix = projectionMatrix;
      this.renderTick = renderTick;
      this.partialTick = partialTick;
      this.camera = camera;
      this.frustum = frustum;
   }

   public RenderLevelStageEvent.Stage getStage() {
      return this.stage;
   }

   public LevelRenderer getLevelRenderer() {
      return this.levelRenderer;
   }

   public PoseStack getPoseStack() {
      return this.poseStack;
   }

   public Matrix4f getModelViewMatrix() {
      return this.modelViewMatrix;
   }

   public Matrix4f getProjectionMatrix() {
      return this.projectionMatrix;
   }

   public int getRenderTick() {
      return this.renderTick;
   }

   /** O getPartialTick do Forge, que responde ja o numero. */
   public float neobridge$partialTick() {
      return this.getPartialTick().getGameTimeDeltaPartialTick(false);
   }

   public DeltaTracker getPartialTick() {
      return this.partialTick;
   }

   public Camera getCamera() {
      return this.camera;
   }

   public Frustum getFrustum() {
      return this.frustum;
   }

   public static final class Stage {
      public static final RenderLevelStageEvent.Stage AFTER_SKY = new RenderLevelStageEvent.Stage("after_sky");
      public static final RenderLevelStageEvent.Stage AFTER_SOLID_BLOCKS = new RenderLevelStageEvent.Stage("after_solid_blocks");
      public static final RenderLevelStageEvent.Stage AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS = new RenderLevelStageEvent.Stage("after_cutout_mipped_blocks");
      public static final RenderLevelStageEvent.Stage AFTER_CUTOUT_BLOCKS = new RenderLevelStageEvent.Stage("after_cutout_blocks");
      public static final RenderLevelStageEvent.Stage AFTER_ENTITIES = new RenderLevelStageEvent.Stage("after_entities");
      public static final RenderLevelStageEvent.Stage AFTER_BLOCK_ENTITIES = new RenderLevelStageEvent.Stage("after_block_entities");
      public static final RenderLevelStageEvent.Stage AFTER_TRANSLUCENT_BLOCKS = new RenderLevelStageEvent.Stage("after_translucent_blocks");
      public static final RenderLevelStageEvent.Stage AFTER_TRIPWIRE_BLOCKS = new RenderLevelStageEvent.Stage("after_tripwire_blocks");
      public static final RenderLevelStageEvent.Stage AFTER_PARTICLES = new RenderLevelStageEvent.Stage("after_particles");
      public static final RenderLevelStageEvent.Stage AFTER_WEATHER = new RenderLevelStageEvent.Stage("after_weather");
      public static final RenderLevelStageEvent.Stage AFTER_LEVEL = new RenderLevelStageEvent.Stage("after_level");
      private final String name;

      private Stage(String name) {
         this.name = name;
      }

      @Override
      public String toString() {
         return ResourceLocation.withDefaultNamespace(this.name).toString();
      }
   }
}
