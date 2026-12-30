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
      Visuals.register();
      NeoModManager.postToAll(c -> new RegisterColorHandlersEvent.Block(), "registrar cores de blocos");
      NeoModManager.postToAll(c -> new RegisterColorHandlersEvent.Item(), "registrar cores de itens");
      registerSpawnEggColors();
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.ModelEvent.RegisterGeometryLoaders(), "registrar geometrias");
      NeoModManager.postToAll(c -> new RegisterParticleProvidersEvent(), "registrar particulas");
      registerClientExtensions();
      NeoModManager.postToAll(c -> new RegisterMenuScreensEvent(), "registrar telas de menu");
      NeoModManager.postToAll(c -> new RegisterClientReloadListenersEvent(), "registrar reload listeners do cliente");
      NeoModManager.postToAll(c -> new EntityRenderersEvent.RegisterLayerDefinitions(), "registrar camadas de modelo");
      NeoModManager.postToAll(c -> new EntityRenderersEvent.RegisterRenderers(), "registrar renderers");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent(), "registrar tooltips");
      NeoModManager.postToAll(c -> new RegisterGuiLayersEvent(), "registrar camadas de HUD");
      var forgeLayers = new net.neoforged.neoforge.client.event.AddGuiOverlayLayersEvent(
         net.neoforged.neoforge.client.gui.overlay.ForgeLayeredDraw.neobridge$root()
      );
      NeoModManager.postToAll(c -> forgeLayers, "registrar camadas de HUD do Forge");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent(), "registrar efeitos de dimensao");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent(), "registrar decoracoes de itens");
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.client.gui.map.RegisterMapDecorationRenderersEvent(), "registrar decoracoes de mapa");
      net.neoforged.neoforge.client.DimensionTransitionScreenManager.neobridge$init();
      net.neoforged.neoforge.client.RecipeBookManager.init();
      net.neoforged.neoforge.client.PresetEditorManager.neobridge$init();
      NeoModManager.postToAll(FMLClientSetupEvent::new, "client setup");
      net.neoforged.fml.ModLoadingStage.neobridge$finished(net.neoforged.fml.ModLoadingStage.SIDED_SETUP);
      NeoModManager.postToAll(FMLLoadCompleteEvent::new, "load complete");
      net.neoforged.fml.ModLoadingStage.neobridge$finished(net.neoforged.fml.ModLoadingStage.DONE);
   }

   /** O lado do cliente do AdvancedAddEntityPayload: a entidade acabou de chegar no mesmo bundle e recebe os dados. */
   private static void receiveSpawnData(net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload payload, Minecraft mc) {
      net.minecraft.world.entity.Entity entity = mc.level == null ? null : mc.level.getEntity(payload.entityId());
      if (!(entity instanceof net.neoforged.neoforge.entity.IEntityWithComplexSpawn complex)) {
         return;
      }

      net.minecraft.network.RegistryFriendlyByteBuf buf = new net.minecraft.network.RegistryFriendlyByteBuf(
         io.netty.buffer.Unpooled.wrappedBuffer(payload.customSpawnData()), entity.registryAccess()
      );
      try {
         complex.readSpawnData(buf);
      } catch (RuntimeException e) {
         dev.neobridge.NeoBridge.LOG.error("Dados de spawn de {} nao lidos", entity, e);
      } finally {
         buf.release();
      }
   }

   public void onInitializeClient() {
      net.neoforged.neoforge.common.util.LogicalSidedProvider.setClient(Minecraft::getInstance);
      ClientPlayNetworking.registerGlobalReceiver(
         net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload.TYPE, (payload, context) -> receiveSpawnData(payload, context.client())
      );
      ClientPlayNetworking.registerGlobalReceiver(dev.neobridge.ext.MenuBridge.MenuData.TYPE, (payload, context) -> dev.neobridge.ext.MenuBridge.receive(payload.data()));
      if (NeoModManager.hasMods() || !dev.neobridge.loader.NeoBridgeLoader.leftOut().isEmpty()) {
         ModMenuBridge.install();
      }

      if (NeoModManager.hasMods()) {
         FluidOverlays.install();
         // dentro do carregamento de recursos: um shader/modelo de um mod que falhe nao pode parar o jogo inteiro
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.RegisterShadersEvent.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.ModifyBakingResult.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.RegisterAdditional.class);
         BridgeEventBus.TOLERANT.add(net.neoforged.neoforge.client.event.ModelEvent.BakingCompleted.class);
         NetworkBridge.attachClient(NeoBridgeClient::registerClientHandler, ClientPlayNetworking::send);
         NetworkBridge.attachClientChannels(
            (listener, id) -> listener instanceof net.minecraft.client.multiplayer.ClientPacketListener
               ? ClientPlayNetworking.canSend(id)
               : net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.canSend(id)
         );
         // so o cliente sabe os registos quando nao ha servidor nesta maquina (ver NetworkBridge.registries)
         NetworkBridge.attachClientRegistries(() -> {
            net.minecraft.client.multiplayer.ClientPacketListener handler = Minecraft.getInstance().getConnection();
            return handler == null ? null : handler.registryAccess();
         });
         dev.neobridge.network.ConfigurationBridge.attachClient(NeoBridgeClient::registerConfigHandler);
         // as teclas sim, ja aqui: a Fabric API so as junta as Options se forem registadas antes de estas existirem
         NeoModManager.postToAll(c -> new RegisterKeyMappingsEvent(Minecraft.getInstance().options), "registrar teclas");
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

      // o mesmo para blocos, efeitos e fluidos (o mel e o chocolate do Create so dizem a sua textura assim)
      for (net.minecraft.world.level.block.Block block : net.minecraft.core.registries.BuiltInRegistries.BLOCK) {
         if (!event.isBlockRegistered(block)) {
            askExtensions(block, ((net.neoforged.neoforge.common.extensions.IBlockExtension)block)::initializeClient, ext -> {
               if (ext instanceof net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions extensions) {
                  event.registerBlock(extensions, block);
               }
            });
         }
      }

      for (net.minecraft.world.effect.MobEffect effect : net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT) {
         if (!event.isMobEffectRegistered(effect)) {
            askExtensions(effect, ((net.neoforged.neoforge.common.extensions.IMobEffectExtension)effect)::initializeClient, ext -> {
               if (ext instanceof net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions extensions) {
                  event.registerMobEffect(extensions, effect);
               }
            });
         }
      }

      java.util.Set<net.neoforged.neoforge.fluids.FluidType> types = java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
      for (net.minecraft.world.level.material.Fluid fluid : net.minecraft.core.registries.BuiltInRegistries.FLUID) {
         types.add(((net.neoforged.neoforge.common.extensions.IFluidExtension)fluid).getFluidType());
      }

      for (net.neoforged.neoforge.fluids.FluidType type : types) {
         if (!event.isFluidTypeRegistered(type)) {
            askExtensions(type, (java.util.function.Consumer)(java.util.function.Consumer<java.util.function.Consumer>)type::initializeClient, ext -> {
               if (ext instanceof net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions extensions) {
                  event.registerFluidType(extensions, type);
               }
            });
         }
      }
   }

   private static void askExtensions(Object who, java.util.function.Consumer<java.util.function.Consumer<Object>> ask, java.util.function.Consumer<Object> use) {
      try {
         ask.accept(use);
      } catch (RuntimeException e) {
         dev.neobridge.NeoBridge.LOG.warn("initializeClient de {} falhou", who, e);
      }
   }

   /** O mesmo, para os pacotes da fase de configuracao (antes de o mundo aparecer). */
   @SuppressWarnings("unchecked")
   private static <T extends CustomPacketPayload> void registerConfigHandler(dev.neobridge.network.ConfigurationBridge.ClientHandler<T> h) {
      net.fabricmc.fabric.api.client.networking.v1.ClientConfigurationNetworking.registerGlobalReceiver(
         h.type(), (payload, context) -> h.handler().handle((T)payload, new ClientPayloadContext(context.networkHandler()))
      );
   }

   private static <T extends CustomPacketPayload> void registerClientHandler(NetworkBridge.ClientHandler<T> h) {
      ClientPlayNetworking.registerGlobalReceiver(h.type(), (payload, context) -> h.handler().handle((T)payload, new ClientPayloadContext(context.player().connection)));
   }

   /**
    * As cores dos ovos de spawn dos mods. O NeoForge faz isto num {@code @EventBusSubscriber} seu, que aqui nao
    * corre. E a vanilla tambem nao chega la: ela da a tinta aos ovos que estao no seu mapa BY_ID, e como estes
    * entram todos com a chave nula, so o ultimo la fica. Sem isto, os ovos dos mods saiam todos por tingir.
    */
   private static void registerSpawnEggColors() {
      for (net.neoforged.neoforge.common.DeferredSpawnEggItem egg : net.neoforged.neoforge.common.DeferredSpawnEggItem.modEggs()) {
         net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM
            .register((stack, layer) -> net.minecraft.util.FastColor.ARGB32.opaque(egg.getColor(layer)), egg);
      }
   }
}
