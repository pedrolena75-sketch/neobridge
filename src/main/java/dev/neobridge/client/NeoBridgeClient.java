package dev.neobridge.client;

import dev.neobridge.NeoModManager;
import dev.neobridge.bridge.GameEventBridge;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.network.NetworkBridge;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientBlockEntityEvents;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Load;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndWorldTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartWorldTick;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

public final class NeoBridgeClient implements ClientModInitializer {
   private static boolean hooksDone;
   private static boolean setupDone;

   /**
    * Registos do cliente, no mesmo ponto em que o NeoForge os faz ({@code ClientHooks.initClientHooks}, no construtor
    * do Minecraft depois de criar o Gui). O entrypoint do Fabric corre muito antes, quando ainda nao ha cores,
    * particulas, historico de comandos nem Gui: o Create, por exemplo, cria um Gui ao registar as extensoes dos itens.
    */
   public static void initClientHooks() {
      if (hooksDone || !NeoModManager.hasMods()) {
         return;
      }

      hooksDone = true;
      // junta os shaders dos mods aos do vanilla; o ShaderManagerMixin le esta lista
      net.neoforged.neoforge.client.CoreShaderManager.init();
      NeoModManager.postToAll(c -> new RegisterColorHandlersEvent.Block(Minecraft.getInstance().getBlockColors()), "registrar cores de blocos");
      // O RegisterColorHandlersEvent.Item nao existe no 1.21.4: deu lugar ao ItemTintSources, que precisa do
      // mapeador interno da vanilla, e o lado da Fabric tambem ja nao tem onde registrar cores de item.
      // NeoModManager.postToAll(c -> new RegisterColorHandlersEvent.Item(), "registrar cores de itens");
      registerSpawnEggColors();
      NeoModManager.postToAll(c -> new RegisterParticleProvidersEvent(), "registrar particulas");
      registerClientExtensions();
      NeoModManager.postToAll(c -> new RegisterMenuScreensEvent(), "registrar telas de menu");
      NeoModManager.postToAll(c -> new RegisterClientReloadListenersEvent(), "registrar reload listeners do cliente");
      registerItemModelTypes();
      registerSpriteSources();
      registerSortedReloadListeners();
      NeoModManager.postToAll(c -> new EntityRenderersEvent.RegisterLayerDefinitions(), "registrar camadas de modelo");
      NeoModManager.postToAll(c -> new EntityRenderersEvent.RegisterRenderers(), "registrar renderers");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RenderLevelStageEvent.RegisterStageEvent(), "registrar fases de desenho");
      NeoModManager.postToAll(c -> new EntityRenderersEvent.CreateSkullModels(ClientRenderBridge.SKULLS), "registrar cabecas");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent(), "registrar estados de desenho");
      net.neoforged.neoforge.client.gui.ClientTooltipComponentManager.init();
      net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback.EVENT
         .register(net.neoforged.neoforge.client.gui.ClientTooltipComponentManager::createClientTooltipComponent);
      net.neoforged.neoforge.client.EntitySpectatorShaderManager.init();
      registerKeys(Minecraft.getInstance().options);
      net.neoforged.neoforge.client.RecipeBookManager.init();
      NeoModManager.postToAll(c -> new RegisterGuiLayersEvent(), "registrar camadas de HUD");
      ForgeGuiLayers.register();
      net.neoforged.neoforge.client.DimensionSpecialEffectsManager.init();
      net.neoforged.neoforge.client.NamedRenderTypeManager.init();
      net.neoforged.neoforge.client.ColorResolverManager.init();
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent(), "registrar decoracoes de itens");
      net.neoforged.neoforge.client.PresetEditorManager.init();
      net.neoforged.neoforge.client.gui.map.MapDecorationRendererManager.init();
      net.neoforged.neoforge.client.DimensionTransitionScreenManager.init();
      net.neoforged.neoforge.client.entity.animation.json.AnimationTypeManager.init();
   }

   /** O NeoForge corre o setup na primeira recarga, com os recursos ja abertos (ReloadableResourceManagerMixin): o Xaero le la ficheiros seus. */
   public static void clientSetup() {
      if (!hooksDone || setupDone) {
         return;
      }

      setupDone = true;
      dev.neobridge.NeoBridgeInit.commonSetup();
      NeoModManager.postToAll(FMLClientSetupEvent::new, "client setup");
      NeoModManager.postToAll(FMLLoadCompleteEvent::new, "load complete");
      NeoModManager.registerPayloads();
   }

   /** As teclas dos mods entram nas opcoes ja criadas, e as opcoes leem-se outra vez para lhes dar o que o jogador gravou. */
   private static void registerKeys(net.minecraft.client.Options options) {
      net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent event = new net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent(options);
      NeoModManager.postToAll(c -> event, "registrar teclas");
      options.load();
   }

   /** Tipos de fonte de texturas para os atlas: o jogo le este mapa a cada carregamento de recursos. */
   private static void registerSpriteSources() {
      var types = net.minecraft.client.renderer.texture.atlas.SpriteSources.TYPES;
      types.put(net.neoforged.neoforge.client.textures.NamespacedDirectoryLister.ID, net.neoforged.neoforge.client.textures.NamespacedDirectoryLister.TYPE);
      var event = new net.neoforged.neoforge.client.event.RegisterSpriteSourceTypesEvent(types);
      NeoModManager.postToAll(c -> event, "registrar fontes de texturas");
   }

   /** O lado do cliente do AdvancedAddEntityPayload: a entidade acabou de chegar no mesmo bundle e recebe os dados. */
   private static void receiveSpawnData(net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload payload, Minecraft mc) {
      net.minecraft.world.entity.Entity entity = mc.level == null ? null : mc.level.getEntity(payload.entityId());
      if (!(entity instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn complex)) {
         return;
      }

      net.minecraft.network.RegistryFriendlyByteBuf buf = new net.minecraft.network.RegistryFriendlyByteBuf(
         io.netty.buffer.Unpooled.wrappedBuffer(payload.customPayload()), entity.registryAccess()
      );
      try {
         complex.readSpawnData(buf);
      } catch (RuntimeException e) {
         dev.neobridge.NeoBridge.LOG.error("Dados de spawn de {} nao lidos", entity, e);
      } finally {
         buf.release();
      }
   }

   /** Tipos dos modelos de item do 1.21.4: a vanilla le estes mapas a cada carregamento, por isso ainda se vai a tempo. */
   private static void registerItemModelTypes() {
      net.minecraft.client.color.item.ItemTintSources.ID_MAPPER
         .put(neoforge("fluid_contents_tint"), net.neoforged.neoforge.client.color.item.FluidContentsTint.MAP_CODEC);
      net.minecraft.client.renderer.item.ItemModels.ID_MAPPER
         .put(
            neoforge("fluid_container"),
            net.neoforged.neoforge.client.model.item.DynamicFluidContainerModel.Unbaked.MAP_CODEC
         );
      NeoModManager.postToAll(c -> new RegisterColorHandlersEvent.ItemTintSources(net.minecraft.client.color.item.ItemTintSources.ID_MAPPER), "registrar cores de itens");
      NeoModManager.postToAll(
         c -> new net.neoforged.neoforge.client.event.RegisterItemModelsEvent(net.minecraft.client.renderer.item.ItemModels.ID_MAPPER), "registrar tipos de modelo de item"
      );
      NeoModManager.postToAll(
         c -> new net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent(net.minecraft.client.renderer.special.SpecialModelRenderers.ID_MAPPER),
         "registrar modelos especiais"
      );
      NeoModManager.postToAll(
         c -> new net.neoforged.neoforge.client.event.RegisterSelectItemModelPropertyEvent(
            net.minecraft.client.renderer.item.properties.select.SelectItemModelProperties.ID_MAPPER
         ),
         "registrar propriedades de modelo (select)"
      );
      NeoModManager.postToAll(
         c -> new net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent(
            net.minecraft.client.renderer.item.properties.conditional.ConditionalItemModelProperties.ID_MAPPER
         ),
         "registrar propriedades de modelo (condition)"
      );
      NeoModManager.postToAll(
         c -> new net.neoforged.neoforge.client.event.RegisterRangeSelectItemModelPropertyEvent(
            net.minecraft.client.renderer.item.properties.numeric.RangeSelectItemModelProperties.ID_MAPPER
         ),
         "registrar propriedades de modelo (range_dispatch)"
      );
      var blockRenderers = new java.util.HashMap<>(net.minecraft.client.renderer.special.SpecialModelRenderers.STATIC_BLOCK_MAPPING);
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RegisterSpecialBlockModelRendererEvent(blockRenderers), "registrar modelos especiais de blocos");
      net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.CreateSpecialBlockRendererEvent(blockRenderers));
      net.minecraft.client.renderer.special.SpecialModelRenderers.STATIC_BLOCK_MAPPING = blockRenderers;
      var states = new net.neoforged.neoforge.client.event.ModelEvent.RegisterModelStateDefinitions();
      NeoModManager.postToAll(c -> states, "registrar estados de modelo");
      if (!states.getStates().isEmpty()) {
         states.getStates().putAll(net.minecraft.client.resources.model.BlockStateModelLoader.STATIC_DEFINITIONS);
         net.minecraft.client.resources.model.BlockStateModelLoader.STATIC_DEFINITIONS = java.util.Map.copyOf(states.getStates());
      }
   }

   private static net.minecraft.resources.ResourceLocation neoforge(String path) {
      return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", path);
   }

   private static void registerSortedReloadListeners() {
      if (Minecraft.getInstance().getResourceManager() instanceof net.minecraft.server.packs.resources.ReloadableResourceManager manager) {
         var event = new net.neoforged.neoforge.client.event.AddClientReloadListenersEvent(manager);
         event.addListener(neoforge("obj_loader"), net.neoforged.neoforge.client.model.obj.ObjLoader.INSTANCE);
         event.addListener(neoforge("entity_animations"), net.neoforged.neoforge.client.entity.animation.json.AnimationLoader.INSTANCE);
         NeoModManager.postToAll(c -> event, "ordenar reload listeners do cliente");
         manager.listeners = new java.util.ArrayList<>(net.neoforged.neoforge.resource.ReloadListenerSort.sort(event));
      }
   }

   public void onInitializeClient() {
      net.neoforged.neoforge.common.util.LogicalSidedProvider.setClient(Minecraft::getInstance);
      ClientPlayNetworking.registerGlobalReceiver(
         net.neoforged.neoforge.network.payload.RecipeContentPayload.TYPE,
         (payload, context) -> net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
            new net.neoforged.neoforge.client.event.RecipesReceivedEvent(
               payload.recipeTypes(), net.minecraft.world.item.crafting.RecipeMap.create(payload.recipes())
            )
         )
      );
      ClientPlayNetworking.registerGlobalReceiver(
         net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload.TYPE, (payload, context) -> receiveSpawnData(payload, context.client())
      );
      ClientPlayNetworking.registerGlobalReceiver(net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload.TYPE, (payload, context) -> {
         if (((net.neoforged.neoforge.common.extensions.IBlockGetterExtension)context.player().level()).getAuxLightManager(payload.pos())
            instanceof net.neoforged.neoforge.common.world.LevelChunkAuxiliaryLightManager lights) {
            lights.handleLightDataSync(payload.entries());
         }
      });
      ClientPlayNetworking.registerGlobalReceiver(net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload.TYPE, (payload, context) -> {
         context.client().level.setTimeFromServer(payload.gameTime(), payload.dayTime(), payload.gameRule());
         dev.neobridge.ext.DayTimeSpeed speed = dev.neobridge.ext.DayTimeSpeed.of(context.client().level);
         speed.fraction = payload.dayTimeFraction();
         speed.perTick = payload.dayTimePerTick();
      });
      ClientPlayNetworking.registerGlobalReceiver(dev.neobridge.ext.MenuBridge.MenuData.TYPE, (payload, context) -> dev.neobridge.ext.MenuBridge.receive(payload.data()));
      if (NeoModManager.hasMods() || !dev.neobridge.loader.NeoBridgeLoader.leftOut().isEmpty()) {
         ModMenuBridge.install();
         FluidOverlays.install();
      }

      if (NeoModManager.hasMods()) {
         // dentro do carregamento de recursos: um shader/modelo de um mod que falhe nao pode parar o jogo inteiro
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.RegisterShadersEvent.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted.class);
         NetworkBridge.attachClient(NeoBridgeClient::registerClientHandler, ClientPlayNetworking::send);
         NetworkBridge.attachClientChannels(id -> {
            if (Minecraft.getInstance().getConnection() != null) {
               return ClientPlayNetworking.canSend(id);
            }

            try {
               return net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.canSend(id);
            } catch (IllegalStateException e) {
               return false; // nem a configurar nem a jogar
            }
         });
         // so o cliente sabe os registos quando nao ha servidor nesta maquina (ver NetworkBridge.registries)
         NetworkBridge.attachClientRegistries(() -> {
            net.minecraft.client.multiplayer.ClientPacketListener handler = Minecraft.getInstance().getConnection();
            return handler == null ? null : handler.registryAccess();
         });
         dev.neobridge.network.ConfigurationBridge.attachClient(NeoBridgeClient::registerConfigHandler);
         ClientEventBridge.install();
         dev.neobridge.event.ForgeTickBridge.installClient();
         ClientRenderBridge.install();
         net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.CHUNK_LOAD
            .register((level, chunk) -> NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ChunkEvent.Load(chunk, false)));
         net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.CHUNK_UNLOAD
            .register((level, chunk) -> NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.ChunkEvent.Unload(chunk)));
         net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING
            .register(mc -> NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.GameShuttingDownEvent()));
         ClientCommandBridge.install();
         DisabledModsNotice.install();
         dev.neobridge.bridge.BlockEntityLoads loads = new dev.neobridge.bridge.BlockEntityLoads();
         ClientBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> loads.loaded(blockEntity));
         ClientBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> loads.unloaded(blockEntity));
         net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register((handler, mc) -> loads.clear());
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         ClientTickEvents.START_CLIENT_TICK.register((StartTick)mc -> {
            loads.tick();
            if (bus.hasListeners(ClientTickEvent.Pre.class)) {
               bus.post(new ClientTickEvent.Pre());
            }
         });
         ClientTickEvents.END_CLIENT_TICK.register((EndTick)mc -> {
            if (bus.hasListeners(ClientTickEvent.Post.class)) {
               bus.post(new ClientTickEvent.Post());
            }
         });
         ClientTickEvents.START_WORLD_TICK.register((StartWorldTick)level -> {
            if (bus.hasListeners(LevelTickEvent.Pre.class)) {
               bus.post(new LevelTickEvent.Pre(GameEventBridge.ALWAYS, level));
            }
         });
         ClientTickEvents.END_WORLD_TICK.register((EndWorldTick)level -> {
            if (bus.hasListeners(LevelTickEvent.Post.class)) {
               bus.post(new LevelTickEvent.Post(GameEventBridge.ALWAYS, level));
            }
         });
         // o EntityJoinLevelEvent do cliente passou para o ClientEntityJoinMixin: ali e postado antes de a entidade
         // entrar, e por isso cancela-lo mantem-na mesmo de fora
         ItemTooltipCallback.EVENT.register((ItemTooltipCallback)(stack, context, flag, lines) -> {
            if (bus.hasListeners(ItemTooltipEvent.class)) {
               bus.post(new ItemTooltipEvent(stack, Minecraft.getInstance().player, lines, flag, context));
            }
         });
      }
   }

   /** RegisterClientExtensionsEvent + o padrao antigo Item.initializeClient(consumer). */
   @SuppressWarnings({"unchecked", "rawtypes"})
   private static void registerClientExtensions() {
      net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event = new net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent();
      net.neoforged.neoforge.common.NeoForgeMod.MILK_TYPE.asOptional().ifPresent(milk -> event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         @Override
         public net.minecraft.resources.ResourceLocation getStillTexture() {
            return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", "block/milk_still");
         }

         @Override
         public net.minecraft.resources.ResourceLocation getFlowingTexture() {
            return net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", "block/milk_flowing");
         }
      }, milk));
      // agua e lava: ha fluidos de mods que usam estes tipos (a agua falsa do SecurityCraft)
      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         @Override
         public net.minecraft.resources.ResourceLocation getStillTexture() {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_still");
         }

         @Override
         public net.minecraft.resources.ResourceLocation getFlowingTexture() {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_flow");
         }

         @Override
         public net.minecraft.resources.ResourceLocation getOverlayTexture() {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/water_overlay");
         }

         @Override
         public net.minecraft.resources.ResourceLocation getRenderOverlayTexture(Minecraft mc) {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("textures/misc/underwater.png");
         }

         @Override
         public int getTintColor() {
            return 0xFF3F76E4;
         }

         @Override
         public int getTintColor(net.minecraft.world.level.material.FluidState state, net.minecraft.world.level.BlockAndTintGetter getter, net.minecraft.core.BlockPos pos) {
            return net.minecraft.client.renderer.BiomeColors.getAverageWaterColor(getter, pos) | 0xFF000000;
         }
      }, net.neoforged.neoforge.common.NeoForgeMod.WATER_TYPE.value());
      event.registerFluidType(new net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions() {
         @Override
         public net.minecraft.resources.ResourceLocation getStillTexture() {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/lava_still");
         }

         @Override
         public net.minecraft.resources.ResourceLocation getFlowingTexture() {
            return net.minecraft.resources.ResourceLocation.withDefaultNamespace("block/lava_flow");
         }
      }, net.neoforged.neoforge.common.NeoForgeMod.LAVA_TYPE.value());
      // por mod: um mod que falhe aqui (o Orespawn com itens por registar) fica desativado em vez de parar o jogo
      NeoModManager.postToAll(c -> event, "registrar extensoes do cliente");
      for (net.minecraft.world.item.Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM) {
         if (event.isItemRegistered(item)) {
            continue;
         }

         try {
            // ha mods Fabric com a sua propria copia desta API do NeoForge (ex.: o Alex's Mobs para Fabric): o initializeClient
            // deles tem a mesma assinatura e entrega objetos dessa copia, que o proprio mod ja trata. Esses ficam de fora.
            ((net.neoforged.neoforge.common.extensions.IItemExtension)item).initializeClient((java.util.function.Consumer)ext -> {
               if (ext instanceof net.neoforged.neoforge.client.extensions.common.IClientItemExtensions extensions) {
                  event.registerItem(extensions, item);
               }
            });
         } catch (RuntimeException e) {
            dev.neobridge.NeoBridge.LOG.warn("initializeClient de {} falhou", item, e);
         }
      }

      for (net.minecraft.world.level.material.Fluid fluid : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
         if (event.isFluidTypeRegistered(((net.neoforged.neoforge.common.extensions.IFluidExtension)fluid).getFluidType())) {
            var extensions = net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.of(fluid);
            net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions.neobridge$registerRenderer(fluid, extensions);
         }
      }
   }

   /** O mesmo, para os pacotes da fase de configuracao (antes de o mundo aparecer). */
   @SuppressWarnings("unchecked")
   private static <T extends CustomPacketPayload> void registerConfigHandler(dev.neobridge.network.ConfigurationBridge.ClientHandler<T> h) {
      net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.registerGlobalReceiver(
         h.type(), (payload, context) -> NetworkBridge.handle(h.handler(), (T)payload, new net.neoforged.neoforge.network.handling.ClientPayloadContext((net.neoforged.neoforge.common.extensions.ICommonPacketListener)context.networkHandler(), h.type().id()))
      );
   }

   private static <T extends CustomPacketPayload> void registerClientHandler(NetworkBridge.ClientHandler<T> h) {
      ClientPlayNetworking.registerGlobalReceiver(
         h.type(), (payload, context) -> NetworkBridge.handle(h.handler(), (T)payload, new net.neoforged.neoforge.network.handling.ClientPayloadContext((net.neoforged.neoforge.common.extensions.ICommonPacketListener)context.player().connection, h.type().id()))
      );
   }

   /**
    * As cores dos ovos de spawn dos mods. O NeoForge faz isto num {@code @EventBusSubscriber} seu, que aqui nao
    * corre. E a vanilla tambem nao chega la: ela da a tinta aos ovos que estao no seu mapa BY_ID, e como estes
    * entram todos com a chave nula, so o ultimo la fica. Sem isto, os ovos dos mods saiam todos por tingir.
    */
   private static void registerSpawnEggColors() {
      // O ColorProviderRegistry.ITEM saiu da Fabric API no 1.21.4 (so ficou o BLOCK): as cores dos itens
      // passaram a ser fontes de tinta declaradas no modelo do item. Fica o corpo antigo comentado.
//       for (net.neoforged.neoforge.common.DeferredSpawnEggItem egg : net.neoforged.neoforge.common.DeferredSpawnEggItem.modEggs()) {
//          net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM
//             .register((stack, layer) -> net.minecraft.util.ARGB.opaque(egg.getColor(layer)), egg);
//       }
   }
}
