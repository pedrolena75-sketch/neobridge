package dev.neobridge.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.VarHandle;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;

/**
 * Destino dos redirecionamentos de metodos que o NeoForge adiciona a interfaces de renderizacao (BakedModel,
 * VertexConsumer, ...). Se a classe do modelo implementa a versao NeoForge do metodo (comum em modelos de mods),
 * ela e chamada; senao usa-se o equivalente vanilla.
 */
public final class ModelExt {
   private static final MethodHandles.Lookup LOOKUP = MethodHandles.publicLookup();
   private static final String FABRIC_STANDALONE_VARIANT = "fabric_resource";

   private ModelExt() {
   }

   private static final VarHandle PARTIAL_TICK = partialTickField();

   private static VarHandle partialTickField() {
      try {
         return MethodHandles.lookup().findVarHandle(net.minecraft.client.renderer.entity.state.EntityRenderState.class, "partialTick", float.class);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("falta o mixin do EntityRenderState", e);
      }
   }

   /** Campo publico que so existe com o jogo a correr (ClientMembersMixins). */
   public static void setPartialTick(net.minecraft.client.renderer.entity.state.EntityRenderState state, float value) {
      PARTIAL_TICK.set(state, value);
   }

   private static final ClassValue<Boolean> SLOT_CONTENTS = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> cls) {
         for (Class<?> c = cls; c != null && !c.getName().startsWith("net.minecraft."); c = c.getSuperclass()) {
            try {
               c.getDeclaredMethod("renderSlotContents", GuiGraphics.class, ItemStack.class, net.minecraft.world.inventory.Slot.class, String.class);
               return true;
            } catch (NoSuchMethodException | LinkageError ignored) {
            }
         }

         return SlotMixins.PRESENT;
      }
   };

   /** Se algum mixin de um mod injeta no renderSlotContents do NeoForge: entao e por ele que se desenha. */
   private static final class SlotMixins {
      static final boolean PRESENT = find();

      private static boolean find() {
         Class<?> screen = net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class;
         return java.util.Arrays.stream(screen.getDeclaredMethods())
            .map(m -> m.getAnnotation(org.spongepowered.asm.mixin.transformer.meta.MixinMerged.class))
            .filter(java.util.Objects::nonNull)
            .map(org.spongepowered.asm.mixin.transformer.meta.MixinMerged::mixin)
            .filter(name -> !name.startsWith("dev.neobridge."))
            .distinct()
            .anyMatch(name -> {
               try (java.io.InputStream in = screen.getClassLoader().getResourceAsStream(name.replace('.', '/') + ".class")) {
                  return in != null && new String(in.readAllBytes(), java.nio.charset.StandardCharsets.ISO_8859_1).contains("renderSlotContents");
               } catch (java.io.IOException e) {
                  return false;
               }
            });
      }
   }

   public static boolean drawsSlotContents(Class<?> screen) {
      return SLOT_CONTENTS.get(screen);
   }

   /** Modelos de mods com metodos que o NeoForge chama e o desenho normal do jogo nao. */
   private static final ClassValue<Boolean> DYNAMIC = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> cls) {
         return overrides(cls, "getQuads", BlockState.class, Direction.class, RandomSource.class, ModelData.class, RenderType.class)
            || overrides(cls, "getModelData", BlockAndTintGetter.class, BlockPos.class, BlockState.class, ModelData.class)
            || overrides(cls, "getRenderTypes", BlockState.class, RandomSource.class, ModelData.class)
            || overrides(cls, "useAmbientOcclusion", BlockState.class, ModelData.class, RenderType.class);
      }
   };

   private static final ClassValue<Boolean> ITEM_LAYERS = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> cls) {
         return overrides(cls, "getRenderPasses", ItemStack.class) || overrides(cls, "getRenderType", ItemStack.class);
      }
   };

   private static boolean overrides(Class<?> cls, String name, Class<?>... parameters) {
      try {
         Class<?> owner = cls.getMethod(name, parameters).getDeclaringClass();
         return owner != IBakedModelExtension.class && !owner.getName().startsWith("net.minecraft.");
      } catch (NoSuchMethodException | LinkageError e) {
         return false;
      }
   }

   public static boolean isDynamic(BakedModel model) {
      return DYNAMIC.get(model.getClass());
   }

   /** Itens que o NeoForge desenha em varias passagens, ou numa camada que o modelo escolhe. */
   public static boolean hasItemLayers(BakedModel model) {
      return ITEM_LAYERS.get(model.getClass())
         || model instanceof ModelParts.Baked simple && !simple.neobridge$renderTypes().isEmpty()
         || model instanceof net.minecraft.client.resources.model.DelegateBakedModel delegate && hasItemLayers(delegate.parent);
   }

   public static List<BakedQuad> getQuads(BakedModel model, BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
      return ((IBakedModelExtension)model).getQuads(state, side, rand, data, renderType);
   }

   public static ModelData getModelData(BakedModel model, BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
      return ((IBakedModelExtension)model).getModelData(level, pos, state, data);
   }

   public static ChunkRenderTypeSet getRenderTypes(BakedModel model, BlockState state, RandomSource rand, ModelData data) {
      return ((IBakedModelExtension)model).getRenderTypes(state, rand, data);
   }

   public static ChunkRenderTypeSet getRenderLayers(BlockState state) {
      return ChunkRenderTypeSet.of(dev.neobridge.client.ModelRenderTypes.inferred(state.getBlock()) ? RenderType.solid() : ItemBlockRenderTypes.getChunkRenderType(state));
   }

   public static TriState useAmbientOcclusion(BakedModel model, BlockState state, ModelData data, RenderType renderType) {
      return ((IBakedModelExtension)model).useAmbientOcclusion(state, data, renderType);
   }

   public static ModelData levelModelData(BlockAndTintGetter level, BlockPos pos) {
      return dev.neobridge.compat.VanillaStatics.blockModelData(level, pos);
   }

   public static ModelData blockEntityModelData(BlockEntity be) {
      return ((net.neoforged.neoforge.common.extensions.IBlockEntityExtension)be).getModelData();
   }

   public static void requestModelDataUpdate(BlockEntity be) {
   }

   /**
    * Consumidores que querem saber, camada a camada, se o modelo usa AO. O NeoforgeMeshEmitter do Flywheel (malhas das
    * contraptions do Create) recebe-o no NeoForge por um mixin na versao NeoForge do tesselateBlock, que no vanilla nao
    * existe; sem isto essas malhas ficavam sempre sem ambient occlusion.
    */
   private static final ClassValue<MethodHandle> PREPARE_LAYER = new ClassValue<>() {
      @Override
      protected MethodHandle computeValue(Class<?> type) {
         try {
            return java.lang.invoke.MethodHandles.publicLookup().findVirtual(type, "prepareForModelLayer", MethodType.methodType(void.class, boolean.class));
         } catch (ReflectiveOperationException | RuntimeException e) {
            return null;
         }
      }
   };

   public static void tesselateBlock(
      ModelBlockRenderer renderer,
      BlockAndTintGetter level,
      BakedModel model,
      BlockState state,
      BlockPos pos,
      PoseStack poseStack,
      VertexConsumer consumer,
      boolean checkSides,
      RandomSource random,
      long seed,
      int packedOverlay,
      ModelData data,
      RenderType renderType
   ) {
      // a mesma regra do tesselateBlock do NeoForge
      TriState modelAo = useAmbientOcclusion(model, state, data, renderType);
      boolean ao = Minecraft.useAmbientOcclusion() && (modelAo == TriState.TRUE || modelAo == TriState.DEFAULT && ((net.neoforged.neoforge.common.extensions.IBlockStateExtension)state).getLightEmission(level, pos) == 0);
      MethodHandle prepare = PREPARE_LAYER.get(consumer.getClass());
      if (prepare != null) {
         try {
            prepare.invoke(consumer, ao);
         } catch (Throwable ignored) {
         }
      }

      // Direto ao tesselateWithAO / WithoutAO, como no NeoForge, e nao pelo tesselateBlock vanilla: e ai que o Sodium e o
      // Indigo (Fabric API) desviam os modelos FRAPI (ex.: os do Continuity), que escrevem vertice a vertice. Os emissores
      // do Create e do Flywheel so aceitam quads inteiros (putBulkData) e o jogo fechava ("only supports putBulkData").
      net.minecraft.world.phys.Vec3 offset = state.getOffset(pos);
      poseStack.translate(offset.x, offset.y, offset.z);
      model = dev.neobridge.client.DynamicModels.with(model, data, renderType);
      try {
         if (ao) {
            renderer.tesselateWithAO(level, model, state, pos, poseStack, consumer, checkSides, random, seed, packedOverlay);
         } else {
            renderer.tesselateWithoutAO(level, model, state, pos, poseStack, consumer, checkSides, random, seed, packedOverlay);
         }
      } catch (Throwable t) {
         net.minecraft.CrashReport report = net.minecraft.CrashReport.forThrowable(t, "Tesselating block model");
         net.minecraft.CrashReportCategory category = report.addCategory("Block model being tesselated");
         net.minecraft.CrashReportCategory.populateBlockDetails(category, level, pos, state);
         category.setDetail("Using AO", ao);
         throw new net.minecraft.ReportedException(report);
      }
   }

   public static void renderModel(
      ModelBlockRenderer renderer,
      PoseStack.Pose pose,
      VertexConsumer consumer,
      BlockState state,
      BakedModel model,
      float red,
      float green,
      float blue,
      int light,
      int overlay,
      ModelData data,
      RenderType renderType
   ) {
      // um modelo com desenho proprio da Fabric API (ex.: o Continuity) segue inteiro
      boolean plain = model.isVanillaAdapter() || isDynamic(model);
      renderer.renderModel(pose, consumer, state, plain ? dev.neobridge.client.DynamicModels.with(model, data, renderType) : model, red, green, blue, light, overlay);
   }

   public static void renderSingleBlock(
      net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher,
      BlockState state,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int light,
      int overlay,
      ModelData data,
      RenderType renderType
   ) {
      if (state.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL || !isDynamic(dispatcher.getBlockModel(state))) {
         dispatcher.renderSingleBlock(state, poseStack, buffers, light, overlay);
         return;
      }

      BakedModel model = dispatcher.getBlockModel(state);
      int color = Minecraft.getInstance().getBlockColors().getColor(state, null, null, 0);
      float red = (color >> 16 & 0xFF) / 255.0F;
      float green = (color >> 8 & 0xFF) / 255.0F;
      float blue = (color & 0xFF) / 255.0F;
      for (RenderType type : getRenderTypes(model, state, RandomSource.create(42L), data)) {
         VertexConsumer consumer = buffers.getBuffer(renderType != null ? renderType : net.neoforged.neoforge.client.RenderTypeHelper.getEntityRenderType(type));
         renderModel(dispatcher.getModelRenderer(), poseStack.last(), consumer, state, model, red, green, blue, light, overlay, data, type);
      }
   }

   public static void renderBatched(
      net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher,
      BlockState state,
      BlockPos pos,
      BlockAndTintGetter level,
      PoseStack poseStack,
      VertexConsumer consumer,
      boolean checkSides,
      RandomSource random,
      ModelData data,
      RenderType renderType
   ) {
      tesselateBlock(
         dispatcher.getModelRenderer(), level, dispatcher.getBlockModel(state), state, pos, poseStack, consumer, checkSides, random, state.getSeed(pos),
         net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY, data, renderType
      );
   }

   public static void renderBreakingTexture(
      net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher,
      BlockState state,
      BlockPos pos,
      BlockAndTintGetter level,
      PoseStack poseStack,
      VertexConsumer consumer,
      ModelData data
   ) {
      if (state.getRenderShape() == net.minecraft.world.level.block.RenderShape.MODEL) {
         renderBatched(dispatcher, state, pos, level, poseStack, consumer, true, RandomSource.create(), getModelData(dispatcher.getBlockModel(state), level, pos, state, data), null);
      }
   }

   public static net.minecraft.client.renderer.block.LiquidBlockRenderer getLiquidBlockRenderer(net.minecraft.client.renderer.block.BlockRenderDispatcher dispatcher) {
      return dispatcher.liquidBlockRenderer;
   }

   public static void tesselateWithAO(
      ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer,
      boolean checkSides, RandomSource random, long seed, int packedOverlay, ModelData data, RenderType renderType
   ) {
      renderer.tesselateWithAO(level, dev.neobridge.client.DynamicModels.with(model, data, renderType), state, pos, poseStack, consumer, checkSides, random, seed, packedOverlay);
   }

   public static void tesselateWithoutAO(
      ModelBlockRenderer renderer, BlockAndTintGetter level, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer,
      boolean checkSides, RandomSource random, long seed, int packedOverlay, ModelData data, RenderType renderType
   ) {
      renderer.tesselateWithoutAO(level, dev.neobridge.client.DynamicModels.with(model, data, renderType), state, pos, poseStack, consumer, checkSides, random, seed, packedOverlay);
   }

   public static void putBulkData(
      Object receiver, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay, boolean readExistingColor
   ) {
      ((VertexConsumer)receiver).putBulkData(pose, quad, red, green, blue, alpha, light, overlay);
   }

   public static boolean hasAmbientOcclusion(BakedQuad quad) {
      return ((ModelParts.Quad)quad).hasAmbientOcclusion();
   }

   public static BakedQuad newBakedQuad(
      int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade, int lightEmission, boolean hasAmbientOcclusion
   ) {
      BakedQuad quad = new BakedQuad(vertices, tintIndex, direction, sprite, shade, lightEmission);
      ((ModelParts.Quad)quad).neobridge$setAmbientOcclusion(hasAmbientOcclusion);
      return quad;
   }

   public static BakedModel bake(Object receiver, ResourceLocation location, ModelState state, java.util.function.Function<?, ?> sprites) {
      return ((ModelBaker)receiver).bake(location, state);
   }

   public static BakedModel bakeElements(
      List<net.minecraft.client.renderer.block.model.BlockElement> elements, net.minecraft.client.renderer.block.model.TextureSlots slots,
      net.minecraft.client.resources.model.SpriteGetter sprites, ModelState state, boolean ambientOcclusion, boolean blockLight, boolean gui3d,
      net.minecraft.client.renderer.block.model.ItemTransforms transforms, com.mojang.math.Transformation root, net.neoforged.neoforge.client.RenderTypeGroup group
   ) {
      return ModelParts.bakeElements(elements, slots, sprites, state, ambientOcclusion, blockLight, gui3d, transforms, root, group);
   }

   /** ModelResourceLocation.standalone(id) do NeoForge = modelo extra; no Fabric esses usam a variante "fabric_resource". */
   public static ModelResourceLocation standalone(ResourceLocation location) {
      return new ModelResourceLocation(location, FABRIC_STANDALONE_VARIANT);
   }

   public static int drawString(GuiGraphics graphics, Font font, FormattedCharSequence text, float x, float y, int color, boolean dropShadow) {
      graphics.pose().pushPose();
      graphics.pose().translate(x - (int)x, y - (int)y, 0.0F);
      int result = graphics.drawString(font, text, (int)x, (int)y, color, dropShadow);
      graphics.pose().popPose();
      return result;
   }

   public static int drawString(GuiGraphics graphics, Font font, String text, float x, float y, int color, boolean dropShadow) {
      graphics.pose().pushPose();
      graphics.pose().translate(x - (int)x, y - (int)y, 0.0F);
      int result = graphics.drawString(font, text, (int)x, (int)y, color, dropShadow);
      graphics.pose().popPose();
      return result;
   }

   public static void renderTooltip(
      GuiGraphics graphics, Font font, List<Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> image, ItemStack stack, int x, int y
   ) {
      withTooltipStack(graphics, stack, () -> graphics.renderTooltip(font, lines, image, x, y));
   }

   public static void renderTooltipBackground(GuiGraphics graphics, int x, int y, int width, int height, int z, int backgroundTop, int backgroundBottom, int borderTop, int borderBottom) {
      net.minecraft.client.gui.screens.inventory.tooltip.TooltipRenderUtil.renderTooltipBackground(graphics, x, y, width, height, z, null);
   }

   public static FormattedText ellipsize(Font font, FormattedText text, int maxWidth) {
      if (font.width(text) <= maxWidth) {
         return text;
      }

      FormattedText ellipsis = Component.literal("...");
      return FormattedText.composite(font.substrByWidth(text, maxWidth - font.width(ellipsis)), ellipsis);
   }

   public static java.util.Locale javaLocale(Object ignored) {
      String[] code = Minecraft.getInstance().getLanguageManager().getSelected().split("_", 2);
      return code.length == 2 ? java.util.Locale.of(code[0], code[1]) : java.util.Locale.of(code[0]);
   }
   public static int slotColor(Object screen, int index) {
      return -2130706433;
   }

   public static void setRenderLayer(Block block, RenderType type) {
      BlockRenderLayerMap.INSTANCE.putBlock(block, type);
   }

   public static void setRenderLayer(Block block, java.util.function.Predicate<RenderType> predicate) {
      for (RenderType type : RenderType.chunkBufferLayers()) {
         if (predicate.test(type)) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, type);
            return;
         }
      }
   }

   // shortcut: o newShader desapareceu -- o ShaderInstance nao existe no 1.21.4 e o
   // CompiledShaderProgram tem construtor privado (so se cria por link()). Nenhum mod compilado
   // para 1.21.4 pode referir a classe antiga, logo nao havia o que remapear.

   private static net.minecraft.client.resources.model.ModelBakery bakery;

   /** O NeoForge guarda o ModelBakery no ModelManager e deixa os mods ler os modelos dele depois de cozidos. */
   public static void bakery(net.minecraft.client.resources.model.ModelBakery modelBakery) {
      bakery = modelBakery;
   }

   public static net.minecraft.client.resources.model.ModelBakery getModelBakery(net.minecraft.client.resources.model.ModelManager manager) {
      return bakery;
   }

   // O getTopLevelModel e a variante "standalone" sairam da API do NeoForge no 1.21.4: os modelos avulsos pedem-se por
   // ResourceLocation ao ModelManager.getStandaloneModel (ModelManagerMixin). O original esta em api-morta-no-1.21.4/ponte.

   public static void setRenderLayer(net.minecraft.world.level.material.Fluid fluid, RenderType type) {
      BlockRenderLayerMap.INSTANCE.putFluid(fluid, type);
   }

   public static void enableStencil(Object renderTarget) {
   }

   public static boolean isConflictContextAndModifierActive(Object keyMapping) {
      return true;
   }

   public static net.minecraft.client.particle.TerrainParticle updateSprite(net.minecraft.client.particle.TerrainParticle particle, BlockState state, BlockPos pos) {
      BakedModel model = Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
      BlockAndTintGetter level = Minecraft.getInstance().level;
      if (pos != null && level != null && isDynamic(model)) {
         particle.setSprite(((IBakedModelExtension)model).getParticleIcon(getModelData(model, level, pos, state, levelModelData(level, pos))));
      }

      return particle;
   }

   /** ModelBaker.findSprite do NeoForge. */
   public static TextureAtlasSprite findSprite(
      net.minecraft.client.resources.model.ModelBaker baker, net.minecraft.client.renderer.block.model.TextureSlots slots, String slotName
   ) {
      net.minecraft.client.resources.model.Material material = slots.getMaterial(slotName);
      return material != null ? baker.sprites().get(material) : baker.sprites().reportMissingReference(slotName);
   }

   public static boolean hasChannel(
      net.minecraft.client.multiplayer.ClientPacketListener listener, net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<?> type
   ) {
      return net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.canSend(type);
   }

   public static void renderComponentTooltipFromElements(
      GuiGraphics graphics, Font font, List<com.mojang.datafixers.util.Either<FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>> elements, int mouseX, int mouseY, ItemStack stack
   ) {
      withTooltipStack(graphics, stack, () -> graphics.renderTooltipInternal(
            font,
            net.neoforged.neoforge.client.ClientHooks.gatherTooltipComponentsFromElements(stack, elements, mouseX, graphics.guiWidth(), graphics.guiHeight(), font),
            mouseX,
            mouseY,
            net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE,
            null
         ));
   }

   public static java.util.Map<ResourceLocation, net.minecraft.client.particle.ParticleProvider<?>> particleProviders(Object engine) {
      return ((ParticleProvidersByKey)engine).neobridge$providersByKey();
   }

   public static ItemStack tooltipStack(Object graphics) {
      return ((TooltipStackHolder)graphics).neobridge$tooltipStack();
   }

   public static void setTooltipStack(Object graphics, ItemStack stack) {
      ((TooltipStackHolder)graphics).neobridge$setTooltipStack(stack);
   }

   public static void withTooltipStack(GuiGraphics graphics, ItemStack stack, Runnable draw) {
      ItemStack before = tooltipStack(graphics);
      setTooltipStack(graphics, stack);
      try {
         draw.run();
      } finally {
         setTooltipStack(graphics, before);
      }
   }

   /** Um modelo com varias camadas desenha todas quando cai ou e empurrado; a vanilla so conhece uma por bloco. Falso se basta a vanilla. */
   public static boolean tesselateLayers(
      net.minecraft.client.renderer.block.ModelBlockRenderer renderer, net.minecraft.world.level.BlockAndTintGetter level, net.minecraft.client.resources.model.BakedModel model,
      net.minecraft.world.level.block.state.BlockState state, net.minecraft.core.BlockPos pos, com.mojang.blaze3d.vertex.PoseStack poseStack,
      net.minecraft.client.renderer.MultiBufferSource buffers, boolean checkSides, net.minecraft.util.RandomSource random, long seed, int overlay
   ) {
      var data = net.neoforged.neoforge.client.model.data.ModelData.EMPTY;
      var types = ((net.neoforged.neoforge.client.extensions.IBakedModelExtension)model).getRenderTypes(state, net.minecraft.util.RandomSource.create(seed), data).asList();
      if (types.size() < 2) {
         return false;
      }

      for (net.minecraft.client.renderer.RenderType type : types) {
         tesselateBlock(
            renderer, level, model, state, pos, poseStack, buffers.getBuffer(net.neoforged.neoforge.client.RenderTypeHelper.getMovingBlockRenderType(type)), checkSides, random, seed,
            overlay, data, type
         );
      }

      return true;
   }

   /** Chamado no client setup dos mods, como no NeoForge. */
   public static void addWoodType(net.minecraft.world.level.block.state.properties.WoodType type) {
      ResourceLocation id = ResourceLocation.parse(type.name());
      net.minecraft.client.renderer.Sheets.SIGN_MATERIALS.put(type, net.minecraft.client.renderer.Sheets.createSignMaterial(id));
      net.minecraft.client.renderer.Sheets.HANGING_SIGN_MATERIALS.put(type, net.minecraft.client.renderer.Sheets.createHangingSignMaterial(id));
   }

   public static int nextVertexElementId() {
      for (int i = 0; i < com.mojang.blaze3d.vertex.VertexFormatElement.MAX_COUNT; i++) {
         if (com.mojang.blaze3d.vertex.VertexFormatElement.byId(i) == null) {
            return i;
         }
      }

      throw new IllegalStateException("VertexFormatElement count limit exceeded");
   }

   public static <T extends net.minecraft.world.inventory.AbstractContainerMenu> java.util.Optional<net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<T, ?>> screenFactory(
      net.minecraft.world.inventory.MenuType<T> type
   ) {
      return java.util.Optional.ofNullable(net.minecraft.client.gui.screens.MenuScreens.getConstructor(type));
   }

   public static void renderEntityFollowsAngle(
      GuiGraphics graphics, int left, int top, int right, int bottom, int scale, float yOffset, float angleX, float angleY, net.minecraft.world.entity.LivingEntity entity
   ) {
      // o jogo calcula os angulos a partir do rato: da-se-lhe o rato que da estes
      float centerX = (left + right) / 2.0F;
      float centerY = (top + bottom) / 2.0F;
      net.minecraft.client.gui.screens.inventory.InventoryScreen.renderEntityInInventoryFollowsMouse(
         graphics, left, top, right, bottom, scale, yOffset, centerX - (float)Math.tan(angleX) * 40.0F, centerY - (float)Math.tan(angleY) * 40.0F, entity
      );
   }

   public static void renderComponentTooltip(GuiGraphics graphics, Font font, List<? extends FormattedText> lines, int mouseX, int mouseY, ItemStack stack) {
      renderComponentTooltip(graphics, font, lines, mouseX, mouseY, stack, null);
   }

   public static void renderComponentTooltip(
      GuiGraphics graphics, Font font, List<? extends FormattedText> lines, int mouseX, int mouseY, ItemStack stack, ResourceLocation texture
   ) {
      withTooltipStack(graphics, stack, () -> graphics.renderTooltipInternal(
            font,
            net.neoforged.neoforge.client.ClientHooks.gatherTooltipComponents(stack, lines, mouseX, graphics.guiWidth(), graphics.guiHeight(), font),
            mouseX, mouseY, net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE, texture
         ));
   }

   public static void renderComponentTooltipFromElements(
      GuiGraphics graphics, Font font, List<com.mojang.datafixers.util.Either<FormattedText, net.minecraft.world.inventory.tooltip.TooltipComponent>> elements,
      int mouseX, int mouseY, ItemStack stack, ResourceLocation texture
   ) {
      withTooltipStack(graphics, stack, () -> graphics.renderTooltipInternal(
            font,
            net.neoforged.neoforge.client.ClientHooks.gatherTooltipComponentsFromElements(stack, elements, mouseX, graphics.guiWidth(), graphics.guiHeight(), font),
            mouseX, mouseY, net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner.INSTANCE, texture
         ));
   }

   public static void renderTooltip(
      GuiGraphics graphics, Font font, List<net.minecraft.network.chat.Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> image,
      ItemStack stack, int mouseX, int mouseY, ResourceLocation texture
   ) {
      withTooltipStack(graphics, stack, () -> graphics.renderTooltip(font, lines, image, mouseX, mouseY, texture));
   }

   /** O desenho da dica do inventario em curso (so na thread de desenho). */
   public static Runnable slotTooltip;

   public static void slotTooltip(
      GuiGraphics graphics, Font font, List<Component> lines, java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> image,
      ItemStack stack, int x, int y, ResourceLocation texture
   ) {
      slotTooltip.run();
   }
}
