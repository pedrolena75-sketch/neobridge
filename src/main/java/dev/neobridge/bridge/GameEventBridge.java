package dev.neobridge.bridge;

import java.util.ArrayList;
import java.util.List;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.CapabilityListeners;
import dev.neobridge.ext.PersistentData;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerChunkEvents;
import net.fabricmc.fabric.api.networking.v1.EntityTrackingEvents;
import net.neoforged.neoforge.common.extensions.ILevelExtension;
import net.neoforged.neoforge.event.GameShuttingDownEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerBlockEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerWorldEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.neoforged.neoforge.common.WorldWorkerManager;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import net.neoforged.neoforge.server.permission.PermissionAPI;
import java.util.function.BooleanSupplier;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AfterDamage;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AllowDeath;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.AfterRespawn;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents.CopyFrom;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents.TagsLoaded;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Load;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents.Unload;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarted;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStarting;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopped;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.ServerStopping;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndWorldTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartTick;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.StartWorldTick;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents.Before;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents;
import net.fabricmc.fabric.api.message.v1.ServerMessageEvents.AllowChatMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.damagesource.DamageContainer;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.ServerChatEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

public final class GameEventBridge {
   public static final BooleanSupplier ALWAYS = () -> true;
   /** Contexto do reload de datapacks, posto pelo ReloadableServerResourcesMixin para o AddReloadListenerEvent. */
   private static volatile net.minecraft.core.RegistryAccess reloadRegistries;
   private static volatile net.minecraft.server.ReloadableServerResources reloadResources;

   /** As condicoes dos JSON (tag_empty, registered...) veem as etiquetas e os registos deste reload. */
   public static volatile net.neoforged.neoforge.common.conditions.ICondition.IContext reloadConditions = net.neoforged.neoforge.common.conditions.ICondition.IContext.EMPTY;

   public static void giveContext(List<net.minecraft.server.packs.resources.PreparableReloadListener> listeners, dev.neobridge.compat.ReloadContextExt resources) {
      for (Object listener : listeners) {
         if (listener instanceof net.neoforged.neoforge.resource.ContextAwareReloadListener aware) {
            aware.injectContext(resources.getConditionContext(), resources.getRegistryLookup());
         }
      }
   }

   private GameEventBridge() {
   }

   public static void neobridge$reloadRegistries(net.minecraft.core.RegistryAccess registries) {
      reloadRegistries = registries;
   }

   public static void neobridge$reloadResources(net.minecraft.server.ReloadableServerResources resources) {
      reloadResources = resources;
   }

   public static void install() {
      IEventBus bus = NeoForge.EVENT_BUS;
      BridgeEventBus ticks = (BridgeEventBus)bus;
      ServerLifecycleEvents.SERVER_STARTING.register((ServerStarting)server -> {
         ServerLifecycleHooks.neobridge$setServer(server);
         dev.neobridge.NeoModManager.loadServerConfigs(server);
         PermissionAPI.initializePermissionAPI();
         TradesBridge.apply(server);
      });
      // o ServerStartingEvent do NeoForge ja tem os mundos carregados (fim do initServer); o SERVER_STARTING do Fabric ainda nao.
      // O ServerAboutToStartEvent sai antes do loadLevel (WorldEventsMixins.ServerStart)
      ServerLifecycleEvents.SERVER_STARTED.register((ServerStarted)server -> {
         bus.post(new ServerStartingEvent(server));
         bus.post(new ServerStartedEvent(server));
      });
      ServerLifecycleEvents.SERVER_STOPPING.register((ServerStopping)server -> bus.post(new ServerStoppingEvent(server)));
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> {
         bus.post(new ServerStoppedEvent(server));
         dev.neobridge.NeoModManager.unloadServerConfigs();
         dev.neobridge.runtime.TickTimes.clear();
         WorldWorkerManager.clear();
         ServerLifecycleHooks.neobridge$setServer(null);
         if (server.isDedicatedServer()) {
            bus.post(new GameShuttingDownEvent());
         }
      });
      ServerWorldEvents.LOAD.register((server, level) -> bus.post(new LevelEvent.Load(level)));
      ServerWorldEvents.UNLOAD.register((server, level) -> {
         bus.post(new LevelEvent.Unload(level));
         FakePlayerFactory.unloadLevel(level);
      });
      ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> {
         if (ticks.hasListeners(ChunkEvent.Load.class)) {
            bus.post(new ChunkEvent.Load(chunk, false));
         }
      });
      ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> {
         if (ticks.hasListeners(ChunkEvent.Unload.class)) {
            bus.post(new ChunkEvent.Unload(chunk));
         }
      });
      ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
         OnDatapackSyncEvent event = new OnDatapackSyncEvent(player.server.getPlayerList(), player);
         bus.post(event);
         // o 1.21.4 ja nao manda as receitas ao cliente; quem precisa delas (JEI...) pede-as no evento. Vai sempre, mesmo vazio
         if (net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.canSend(player, net.neoforged.neoforge.network.payload.RecipeContentPayload.TYPE)) {
            net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking.send(
               player, net.neoforged.neoforge.network.payload.RecipeContentPayload.create(event.getRecipeTypesToSend(), player.server.getRecipeManager().recipes)
            );
         }
      });
      EntityTrackingEvents.START_TRACKING.register((entity, player) -> {
         if (ticks.hasListeners(PlayerEvent.StartTracking.class)) {
            bus.post(new PlayerEvent.StartTracking(player, entity));
         }
      });
      EntityTrackingEvents.STOP_TRACKING.register((entity, player) -> {
         if (ticks.hasListeners(PlayerEvent.StopTracking.class)) {
            bus.post(new PlayerEvent.StopTracking(player, entity));
         }
      });
      ServerEntityEvents.EQUIPMENT_CHANGE.register((entity, slot, from, to) -> {
         if (ticks.hasListeners(LivingEquipmentChangeEvent.class)) {
            bus.post(new LivingEquipmentChangeEvent(entity, slot, from, to));
         }
      });
      BlockEntityLoads loads = new BlockEntityLoads();
      ServerBlockEntityEvents.BLOCK_ENTITY_LOAD.register((blockEntity, level) -> loads.loaded(blockEntity));
      ServerBlockEntityEvents.BLOCK_ENTITY_UNLOAD.register((blockEntity, level) -> loads.unloaded(blockEntity));
      ServerTickEvents.START_SERVER_TICK.register((StartTick)server -> loads.tick());
      ServerLifecycleEvents.SERVER_STOPPED.register((ServerStopped)server -> loads.clear());
      AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
         if (!ticks.hasListeners(PlayerInteractEvent.LeftClickBlock.class)) {
            return InteractionResult.PASS;
         }

         PlayerInteractEvent.LeftClickBlock event = bus.post(
            new PlayerInteractEvent.LeftClickBlock(player, pos, direction, PlayerInteractEvent.LeftClickBlock.Action.START)
         );
         return event.isCanceled() ? InteractionResult.FAIL : InteractionResult.PASS;
      });
      UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
         if (hit != null) {
            if (!ticks.hasListeners(PlayerInteractEvent.EntityInteractSpecific.class)) {
               return InteractionResult.PASS;
            }

            PlayerInteractEvent.EntityInteractSpecific specific = bus.post(
               new PlayerInteractEvent.EntityInteractSpecific(player, hand, entity, hit.getLocation().subtract(entity.position()))
            );
            return specific.isCanceled() ? cancelResult(specific.getCancellationResult()) : InteractionResult.PASS;
         }

         if (!ticks.hasListeners(PlayerInteractEvent.EntityInteract.class)) {
            return InteractionResult.PASS;
         }

         PlayerInteractEvent.EntityInteract event = bus.post(new PlayerInteractEvent.EntityInteract(player, hand, entity));
         return event.isCanceled() ? cancelResult(event.getCancellationResult()) : InteractionResult.PASS;
      });
      CommandRegistrationCallback.EVENT
         .register((CommandRegistrationCallback)(dispatcher, context, selection) -> {
            net.neoforged.neoforge.server.command.NeoForgeCommand.register(dispatcher);
            net.neoforged.neoforge.server.command.ConfigCommand.register(dispatcher);
            bus.post(new RegisterCommandsEvent(dispatcher, selection, context));
         });
      ServerTickEvents.START_SERVER_TICK.register((StartTick)server -> {
         WorldWorkerManager.tick(true);
         if (ticks.hasListeners(ServerTickEvent.Pre.class)) {
            bus.post(new ServerTickEvent.Pre(ALWAYS, server));
         }
      });
      ServerTickEvents.END_SERVER_TICK.register((EndTick)server -> {
         WorldWorkerManager.tick(false);
         CreativeFlight.tick(server);
         if (ticks.hasListeners(ServerTickEvent.Post.class)) {
            bus.post(new ServerTickEvent.Post(ALWAYS, server));
         }
      });
      ServerTickEvents.START_WORLD_TICK.register((StartWorldTick)level -> {
         if (ticks.hasListeners(LevelTickEvent.Pre.class)) {
            bus.post(new LevelTickEvent.Pre(ALWAYS, level));
         }
      });
      ServerTickEvents.END_WORLD_TICK.register((EndWorldTick)level -> {
         if (ticks.hasListeners(LevelTickEvent.Post.class)) {
            bus.post(new LevelTickEvent.Post(ALWAYS, level));
         }
      });
      ServerPlayConnectionEvents.DISCONNECT.register((Disconnect)(handler, server) -> bus.post(new PlayerEvent.PlayerLoggedOutEvent(handler.player)));
      PlayerBlockBreakEvents.BEFORE
         .register((Before)(level, player, pos, state, blockEntity) -> !bus.post(new BlockEvent.BreakEvent(level, pos, state, player)).isCanceled());
      // o LivingDeathEvent passou para o LivingEntityEventsMixin, que o posta dentro do die, depois do totem da
      // imortalidade: o ALLOW_DEATH do Fabric corre antes do totem e dava a entidade como morta quando ela se safava
      // o clique direito num bloco esta nos BehaviourMixins, pela ordem do NeoForge
      ServerChunkEvents.CHUNK_LOAD.register((level, chunk) -> ((ILevelExtension)level).invalidateCapabilities(chunk.getPos()));
      ServerChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> ((ILevelExtension)level).invalidateCapabilities(chunk.getPos()));
      ServerTickEvents.END_WORLD_TICK.register(level -> ((CapabilityListeners)level).cleanCapabilityListenerReferences());
      UseItemCallback.EVENT.register((UseItemCallback)(player, level, hand) -> {
         PlayerInteractEvent.RightClickItem event = bus.post(new PlayerInteractEvent.RightClickItem(player, hand));
         return !event.isCanceled() ? InteractionResult.PASS : cancelResult(event.getCancellationResult());
      });
      AttackEntityCallback.EVENT
         .register(
            (AttackEntityCallback)(player, level, hand, target, hit) -> bus.post(new AttackEntityEvent(player, target)).isCanceled()
               ? InteractionResult.FAIL
               : InteractionResult.PASS
         );
      ServerEntityEvents.ENTITY_LOAD.register((Load)(entity, level) -> {
         // as restantes entidades vao pelo EntityJoinMixin, antes de entrarem, para poderem ser recusadas; os
         // jogadores entram por ServerLevel.addPlayer, que nao passa por la, e por isso so sao anunciados aqui
         if (entity instanceof net.minecraft.server.level.ServerPlayer && ticks.hasListeners(EntityJoinLevelEvent.class)) {
            bus.post(new EntityJoinLevelEvent(entity, level));
         }
      });
      ServerPlayerEvents.COPY_FROM.register((CopyFrom)(oldPlayer, newPlayer, alive) -> {
         PersistentData.copyPlayerPersisted(oldPlayer, newPlayer);
         bus.post(new PlayerEvent.Clone(newPlayer, oldPlayer, !alive));
      });
      ServerPlayerEvents.AFTER_RESPAWN.register((AfterRespawn)(oldPlayer, newPlayer, alive) -> bus.post(new PlayerEvent.PlayerRespawnEvent(newPlayer, alive)));
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD
         .register(
            (AfterPlayerChange)(player, origin, destination) -> bus.post(
               new PlayerEvent.PlayerChangedDimensionEvent(player, origin.dimension(), destination.dimension())
            )
         );
      ServerEntityEvents.ENTITY_UNLOAD.register((Unload)(entity, level) -> {
         if (ticks.hasListeners(EntityLeaveLevelEvent.class)) {
            bus.post(new EntityLeaveLevelEvent(entity, level));
         }
      });
      ServerLivingEntityEvents.AFTER_DAMAGE.register((AfterDamage)(entity, source, baseDamage, damageTaken, blocked) -> {
         if (ticks.hasListeners(LivingDamageEvent.Post.class)) {
            DamageContainer container = new DamageContainer(source, baseDamage);
            container.setNewDamage(damageTaken);
            bus.post(new LivingDamageEvent.Post(entity, container));
         }
      });
      CommonLifecycleEvents.TAGS_LOADED.register((TagsLoaded)(registries, client) -> bus.post(new TagsUpdatedEvent(registries, client, false)));
      ServerMessageEvents.ALLOW_CHAT_MESSAGE
         .register(
            (AllowChatMessage)(message, sender, params) -> !bus.post(new ServerChatEvent(sender, message.signedContent(), message.decoratedContent()))
               .isCanceled()
         );
      ResourceManagerHelper.get(PackType.SERVER_DATA)
         .registerReloadListener(
            new CompositeReloadListener(
               ResourceLocation.fromNamespaceAndPath("neobridge", "neoforge_server_reload"),
               () -> modListeners(bus)
            )
         );
   }

   private static List<net.minecraft.server.packs.resources.PreparableReloadListener> modListeners(IEventBus bus) {
      List<net.minecraft.server.packs.resources.PreparableReloadListener> all = new ArrayList<>(bus.post(new AddReloadListenerEvent(reloadResources, reloadRegistries)).getListeners());
      // shortcut: os dos mods correm todos depois dos do jogo; um que peca para correr antes de um do jogo so fica antes dos outros mods
      List<net.minecraft.server.packs.resources.PreparableReloadListener> sorted = new ArrayList<>(
         net.neoforged.neoforge.resource.ReloadListenerSort.sort(
            bus.post(new net.neoforged.neoforge.event.AddServerReloadListenersEvent(reloadResources, reloadRegistries))
         )
      );
      sorted.removeAll(reloadResources.listeners());
      all.addAll(sorted);
      giveContext(all, (dev.neobridge.compat.ReloadContextExt)reloadResources);
      return all;
   }

   private static InteractionResult cancelResult(InteractionResult result) {
      return result == InteractionResult.PASS ? InteractionResult.FAIL : result;
   }
}
