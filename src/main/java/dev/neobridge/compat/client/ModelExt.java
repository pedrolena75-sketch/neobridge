package dev.neobridge.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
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
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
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
   private static final Hook GET_QUADS = new Hook(
      "getQuads", MethodType.methodType(List.class, BlockState.class, Direction.class, RandomSource.class, ModelData.class, RenderType.class)
   );
   private static final Hook GET_MODEL_DATA = new Hook(
      "getModelData", MethodType.methodType(ModelData.class, BlockAndTintGetter.class, BlockPos.class, BlockState.class, ModelData.class)
   );
   private static final Hook GET_RENDER_TYPES = new Hook(
      "getRenderTypes", MethodType.methodType(ChunkRenderTypeSet.class, BlockState.class, RandomSource.class, ModelData.class)
   );
   private static final Hook GET_ITEM_RENDER_TYPES = new Hook("getRenderTypes", MethodType.methodType(List.class, ItemStack.class, boolean.class));
   private static final Hook GET_RENDER_PASSES = new Hook("getRenderPasses", MethodType.methodType(List.class, ItemStack.class, boolean.class));
   private static final Hook APPLY_TRANSFORM = new Hook(
      "applyTransform", MethodType.methodType(BakedModel.class, ItemDisplayContext.class, PoseStack.class, boolean.class)
   );
   private static final Hook GET_PARTICLE_ICON = new Hook("getParticleIcon", MethodType.methodType(TextureAtlasSprite.class, ModelData.class));
   private static final Hook USE_AMBIENT_OCCLUSION = new Hook(
      "useAmbientOcclusion", MethodType.methodType(TriState.class, BlockState.class, ModelData.class, RenderType.class)
   );
   private static final Hook GET_RENDER_BOUNDING_BOX = new Hook("getRenderBoundingBox", MethodType.methodType(AABB.class, BlockEntity.class));

   private ModelExt() {
   }

   /**
    * Um metodo que o NeoForge acrescenta e que os modelos dos mods podem implementar, procurado uma vez por classe.
    * Antes cada chamada criava o MethodType e uma chave de texto: dezenas de MB de lixo por minuto ao desenhar itens.
    */
   private static final class Hook {
      private final ClassValue<MethodHandle> byClass;
      /** O objeto a quem este fio esta a entregar a chamada (ver of). */
      private final ThreadLocal<Object> active = new ThreadLocal<>();

      Hook(String name, MethodType type) {
         this.byClass = new ClassValue<>() {
            @Override
            protected MethodHandle computeValue(Class<?> cls) {
               for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
                  if (c.getName().startsWith("net.minecraft.") || c.getName().startsWith("dev.neobridge.")) {
                     continue;
                  }

                  try {
                     var m = c.getDeclaredMethod(name, type.parameterArray());
                     if (m.getReturnType() == type.returnType() && java.lang.reflect.Modifier.isPublic(m.getModifiers())) {
                        // O metodo e publico mas a classe do mod muitas vezes nao e (quase todos os modelos do AE2), e
                        // ai o publicLookup recusa-se a liga-lo. Com o setAccessible o unreflect nao faz essa conta.
                        m.setAccessible(true);
                        return LOOKUP.unreflect(m);
                     }
                  } catch (ReflectiveOperationException | RuntimeException ignored) {
                  }
               }

               for (Class<?> itf : cls.getInterfaces()) {
                  try {
                     var m = itf.getMethod(name, type.parameterArray());
                     if (m.isDefault() && !itf.getName().startsWith("dev.neobridge.")) {
                        // pelo mesmo motivo do ciclo de cima: a interface do mod pode nao ser publica
                        m.setAccessible(true);
                        return LOOKUP.unreflect(m);
                     }
                  } catch (ReflectiveOperationException | RuntimeException ignored) {
                  }
               }

               return null;
            }
         };
      }

      /**
       * MethodHandle do metodo declarado pela classe do objeto (ou superclasse de mod), ou null. Tambem null quando a
       * chamada vem de dentro desse metodo para o mesmo objeto: e o "super" do mod (o padrao do NeoForge, que o
       * NeoBridge redireciona para aqui) e recebe o padrao. Sem isto entrava em ciclo (o renderer do triturador do
       * Draconic fechava o jogo com StackOverflowError).
       */
      MethodHandle of(Object receiver) {
         MethodHandle h = this.byClass.get(receiver.getClass());
         return h != null && this.active.get() != receiver ? h : null;
      }

      /**
       * O modelo a quem entregar a chamada: o Continuity e outros mods Fabric embrulham os modelos, e o metodo que o mod
       * escreveu esta no de dentro. Sem isto perdiam-se os dados do modelo (o Robit do Mekanism ficava sem pele).
       */
      BakedModel target(Object receiver) {
         BakedModel model = (BakedModel)receiver;
         while (this.byClass.get(model.getClass()) == null
            && model instanceof net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel wrapper
            && wrapper.getWrappedModel() != null) {
            model = wrapper.getWrappedModel();
         }

         return this.byClass.get(model.getClass()) != null ? model : (BakedModel)receiver;
      }

      Object call(MethodHandle h, Object receiver, Object... args) {
         Object previous = this.active.get();
         this.active.set(receiver);
         try {
            return ModelExt.call(h, receiver, args);
         } finally {
            this.active.set(previous);
         }
      }
   }

   private static Object call(MethodHandle handle, Object receiver, Object... args) {
      try {
         Object[] all = new Object[args.length + 1];
         all[0] = receiver;
         System.arraycopy(args, 0, all, 1, args.length);
         return handle.invokeWithArguments(all);
      } catch (RuntimeException | Error e) {
         throw e;
      } catch (Throwable t) {
         throw new RuntimeException(t);
      }
   }

   @SuppressWarnings("unchecked")
   public static List<BakedQuad> getQuads(Object receiver, BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType) {
      BakedModel model = GET_QUADS.target(receiver);
      MethodHandle h = GET_QUADS.of(model);
      return h != null ? (List<BakedQuad>)GET_QUADS.call(h, model, state, side, rand, data, renderType) : model.getQuads(state, side, rand);
   }

   public static ModelData getModelData(Object receiver, BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
      BakedModel model = GET_MODEL_DATA.target(receiver);
      MethodHandle h = GET_MODEL_DATA.of(model);
      return h != null ? (ModelData)GET_MODEL_DATA.call(h, model, level, pos, state, data) : data;
   }

   /**
    * As camadas que o modelo de um mod declara (getRenderTypes do NeoForge, ex.: o vidro de quartzo do AE2), ou null se
    * nao declara: os modelos JSON dizem-no pelo "render_type" (ver ModelRenderTypes).
    */
   @org.jetbrains.annotations.Nullable
   public static ChunkRenderTypeSet declaredRenderTypes(BakedModel model, BlockState state, RandomSource rand) {
      // modelo do proprio NeoBridge (o Hook so procura em classes de mods)
      if (model instanceof net.neoforged.neoforge.client.model.CompositeModel.Baked composite) {
         ChunkRenderTypeSet types = composite.getRenderTypes(state, rand, ModelData.EMPTY);
         return types.isEmpty() ? null : types;
      }

      MethodHandle h = GET_RENDER_TYPES.of(model);
      if (h != null) {
         return (ChunkRenderTypeSet)GET_RENDER_TYPES.call(h, model, state, rand, ModelData.EMPTY);
      }

      // o Continuity (e outros mods Fabric) embrulha os modelos: a camada e a que o modelo de dentro pede
      return model instanceof net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel wrapper && wrapper.getWrappedModel() != null
         ? declaredRenderTypes(wrapper.getWrappedModel(), state, rand)
         : null;
   }

   public static ChunkRenderTypeSet getRenderTypes(Object receiver, BlockState state, RandomSource rand, ModelData data) {
      BakedModel model = GET_RENDER_TYPES.target(receiver);
      MethodHandle h = GET_RENDER_TYPES.of(model);
      if (h != null) {
         return (ChunkRenderTypeSet)GET_RENDER_TYPES.call(h, model, state, rand, data);
      }

      ChunkRenderTypeSet declared = declaredRenderTypes(model, state, rand);
      return declared != null ? declared : ChunkRenderTypeSet.of(ItemBlockRenderTypes.getChunkRenderType(state));
   }

   @SuppressWarnings("unchecked")
   public static List<RenderType> getRenderTypes(Object receiver, ItemStack stack, boolean fabulous) {
      BakedModel model = GET_ITEM_RENDER_TYPES.target(receiver);
      MethodHandle h = GET_ITEM_RENDER_TYPES.of(model);
      return h != null ? (List<RenderType>)GET_ITEM_RENDER_TYPES.call(h, model, stack, fabulous) : List.of(ItemBlockRenderTypes.getRenderType(stack, fabulous));
   }

   public static boolean hasRenderPasses(BakedModel model) {
      return GET_RENDER_PASSES.of(GET_RENDER_PASSES.target(model)) != null || GET_ITEM_RENDER_TYPES.of(GET_ITEM_RENDER_TYPES.target(model)) != null;
   }

   @SuppressWarnings("unchecked")
   public static List<BakedModel> getRenderPasses(Object receiver, ItemStack stack, boolean fabulous) {
      BakedModel model = GET_RENDER_PASSES.target(receiver);
      MethodHandle h = GET_RENDER_PASSES.of(model);
      return h != null ? (List<BakedModel>)GET_RENDER_PASSES.call(h, model, stack, fabulous) : List.of(model);
   }

   public static BakedModel applyTransform(Object receiver, ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
      BakedModel model = (BakedModel)receiver;
      // modelo do proprio NeoBridge (o Hook so procura em classes de mods)
      if (model instanceof net.neoforged.neoforge.client.model.SeparateTransformsModel.Baked separate) {
         return separate.applyTransform(context, poseStack, leftHand);
      }

      MethodHandle h = APPLY_TRANSFORM.of(model);
      if (h != null) {
         return (BakedModel)APPLY_TRANSFORM.call(h, model, context, poseStack, leftHand);
      }

      // um mod Fabric embrulhou o modelo NeoForge (ex.: o EmissiveBakedModel do Continuity): quem posiciona e o de dentro
      BakedModel inner = neoForgeInsideFabricWrapper(model);
      if (inner != null) {
         BakedModel result = applyTransform(inner, context, poseStack, leftHand);
         return result == inner ? model : result;
      }

      if (!LACKS_TRANSFORMS.get(model.getClass())) {
         model.getTransforms().getTransform(context).apply(leftHand, poseStack);
      }

      return model;
   }

   /**
    * Modelos de mods que se posicionam pelo applyTransform do NeoForge, ou que nem tem getTransforms (no NeoForge o
    * BakedModel da-lhe um valor por omissao; no vanilla e abstrato e dava AbstractMethodError). O ItemRenderer passa
    * estes pelo applyTransform, como o NeoForge (ItemRendererTransformMixin).
    */
   public static boolean usesNeoForgeTransform(BakedModel model) {
      return model instanceof net.neoforged.neoforge.client.model.SeparateTransformsModel.Baked
         || LACKS_TRANSFORMS.get(model.getClass())
         || APPLY_TRANSFORM.of(model) != null
         || neoForgeInsideFabricWrapper(model) != null;
   }

   /** O modelo dentro de um wrapper da Fabric API, se esse modelo se posiciona pelo applyTransform do NeoForge. */
   @org.jetbrains.annotations.Nullable
   private static BakedModel neoForgeInsideFabricWrapper(BakedModel model) {
      if (model instanceof net.fabricmc.fabric.api.renderer.v1.model.WrapperBakedModel wrapper) {
         BakedModel inner = wrapper.getWrappedModel();
         if (inner != null && inner != model && usesNeoForgeTransform(inner)) {
            return inner;
         }
      }

      return null;
   }

   /**
    * BakedModel.getTransforms pela assinatura (o unico metodo sem argumentos que devolve ItemTransforms). Pelo nome
    * Mojang carregava-se a arvore de mapeamentos inteira ao desenhar o primeiro item (um soluco e dezenas de MB).
    */
   private static final String GET_TRANSFORMS = java.util.Arrays.stream(BakedModel.class.getMethods())
      .filter(m -> m.getParameterCount() == 0 && m.getReturnType() == net.minecraft.client.renderer.block.model.ItemTransforms.class)
      .map(java.lang.reflect.Method::getName)
      .findFirst()
      .orElse(null);

   private static final ClassValue<Boolean> LACKS_TRANSFORMS = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> cls) {
         try {
            return GET_TRANSFORMS != null && java.lang.reflect.Modifier.isAbstract(cls.getMethod(GET_TRANSFORMS).getModifiers());
         } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
         }
      }
   };

   public static TextureAtlasSprite getParticleIcon(Object receiver, ModelData data) {
      BakedModel model = GET_PARTICLE_ICON.target(receiver);
      MethodHandle h = GET_PARTICLE_ICON.of(model);
      return h != null ? (TextureAtlasSprite)GET_PARTICLE_ICON.call(h, model, data) : model.getParticleIcon();
   }

   public static TriState useAmbientOcclusion(Object receiver, BlockState state, ModelData data, RenderType renderType) {
      BakedModel model = USE_AMBIENT_OCCLUSION.target(receiver);
      MethodHandle h = USE_AMBIENT_OCCLUSION.of(model);
      return h != null ? (TriState)USE_AMBIENT_OCCLUSION.call(h, model, state, data, renderType) : (model.useAmbientOcclusion() ? TriState.DEFAULT : TriState.FALSE);
   }

   public static ModelData levelModelData(BlockAndTintGetter level, BlockPos pos) {
      BlockEntity be = level.getBlockEntity(pos);
      return be == null ? ModelData.EMPTY : blockEntityModelData(be);
   }

   public static ModelData blockEntityModelData(BlockEntity be) {
      return ((net.neoforged.neoforge.common.extensions.IBlockEntityExtension)be).getModelData();
   }

   public static void requestModelDataUpdate(BlockEntity be) {
   }

   /** A caixa que o renderer do mod diz ocupar (getRenderBoundingBox do NeoForge), ou o bloco. */
   public static AABB renderBoundingBox(Object renderer, BlockEntity be) {
      MethodHandle h = GET_RENDER_BOUNDING_BOX.of(renderer);
      return h != null ? (AABB)GET_RENDER_BOUNDING_BOX.call(h, renderer, be) : new AABB(be.getBlockPos());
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
      boolean ao = Minecraft.useAmbientOcclusion() && (modelAo == TriState.TRUE || modelAo == TriState.DEFAULT && state.getLightEmission() == 0);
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
      net.minecraft.world.phys.Vec3 offset = state.getOffset(level, pos);
      poseStack.translate(offset.x, offset.y, offset.z);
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
      renderer.renderModel(pose, consumer, state, model, red, green, blue, light, overlay);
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
      dispatcher.renderSingleBlock(state, poseStack, buffers, light, overlay);
   }

   public static void putBulkData(
      Object receiver, PoseStack.Pose pose, BakedQuad quad, float red, float green, float blue, float alpha, int light, int overlay, boolean readExistingColor
   ) {
      VertexConsumer consumer = (VertexConsumer)receiver;
      if (!readExistingColor || !dev.neobridge.client.FaceData.put(consumer, pose, quad, red, green, blue, alpha, light, overlay)) {
         consumer.putBulkData(pose, quad, red, green, blue, alpha, light, overlay);
      }
   }

   public static boolean hasAmbientOcclusion(BakedQuad quad) {
      return true;
   }

   public static BakedQuad newBakedQuad(int[] vertices, int tintIndex, Direction direction, TextureAtlasSprite sprite, boolean shade, boolean hasAmbientOcclusion) {
      return new BakedQuad(vertices, tintIndex, direction, sprite, shade);
   }

   public static BakedModel bake(Object receiver, ResourceLocation location, ModelState state, java.util.function.Function<?, ?> sprites) {
      return ((ModelBaker)receiver).bake(location, state);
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
      dev.neobridge.client.TooltipContext.with(stack, () -> graphics.renderTooltip(font, lines, image, x, y));
   }

   public static void renderTooltipBackground(GuiGraphics graphics, int x, int y, int width, int height, int z, int backgroundTop, int backgroundBottom, int borderTop, int borderBottom) {
      dev.neobridge.client.TooltipContext.drawBackground(
         graphics, x, y, width, height, z, backgroundTop, backgroundBottom, borderTop, borderBottom
      );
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

   public static net.minecraft.client.color.item.ItemColors itemColors(Minecraft minecraft) {
      return minecraft.itemColors;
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

   public static net.minecraft.client.renderer.ShaderInstance newShader(
      net.minecraft.server.packs.resources.ResourceProvider provider, ResourceLocation location, com.mojang.blaze3d.vertex.VertexFormat format
   ) throws java.io.IOException {
      // o construtor vanilla junta o nome a "minecraft:shaders/core/": com "create:glowing_shader" o caminho fica
      // invalido e o carregamento de recursos parava a ~90%. A Fabric API so aceita outro namespace no FabricShaderProgram.
      if (ResourceLocation.DEFAULT_NAMESPACE.equals(location.getNamespace())) {
         return new net.minecraft.client.renderer.ShaderInstance(provider, location.getPath(), format);
      }

      return new net.fabricmc.fabric.impl.client.rendering.FabricShaderProgram(provider, location, format);
   }

   private static net.minecraft.client.resources.model.ModelBakery bakery;
   private static java.util.Map<net.minecraft.client.resources.model.ModelResourceLocation, net.minecraft.client.resources.model.UnbakedModel> topLevelModels = java.util.Map.of();

   /** O NeoForge guarda o ModelBakery no ModelManager e deixa os mods ler os modelos dele depois de cozidos. */
   public static void bakery(
      net.minecraft.client.resources.model.ModelBakery modelBakery,
      java.util.Map<net.minecraft.client.resources.model.ModelResourceLocation, net.minecraft.client.resources.model.UnbakedModel> topLevel
   ) {
      bakery = modelBakery;
      topLevelModels = topLevel;
   }

   public static net.minecraft.client.resources.model.ModelBakery getModelBakery(net.minecraft.client.resources.model.ModelManager manager) {
      return bakery;
   }

   public static net.minecraft.client.resources.model.UnbakedModel getTopLevelModel(
      net.minecraft.client.resources.model.ModelBaker baker, net.minecraft.client.resources.model.ModelResourceLocation location
   ) {
      return topLevelModels.get(fabricVariant(location));
   }

   public static net.minecraft.client.resources.model.ModelResourceLocation fabricVariant(net.minecraft.client.resources.model.ModelResourceLocation location) {
      return "standalone".equals(location.variant()) ? new net.minecraft.client.resources.model.ModelResourceLocation(location.id(), "fabric_resource") : location;
   }

   public static net.neoforged.neoforge.client.model.geometry.BlockGeometryBakingContext customData(Object model) {
      return new net.neoforged.neoforge.client.model.geometry.BlockGeometryBakingContext((net.minecraft.client.renderer.block.model.BlockModel)model);
   }

   public static void setRenderLayer(net.minecraft.world.level.material.Fluid fluid, RenderType type) {
      BlockRenderLayerMap.INSTANCE.putFluid(fluid, type);
   }

   public static void enableStencil(Object renderTarget) {
   }

   public static boolean isConflictContextAndModifierActive(Object keyMapping) {
      return true;
   }

   public static net.minecraft.client.particle.TerrainParticle updateSprite(net.minecraft.client.particle.TerrainParticle particle, BlockState state, BlockPos pos) {
      return particle;
   }
}
