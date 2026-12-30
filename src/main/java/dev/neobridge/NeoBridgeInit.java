package dev.neobridge;

import dev.neobridge.bridge.BiomeModifierBridge;
import dev.neobridge.bridge.CreativeTabBridge;
import dev.neobridge.bridge.GameEventBridge;
import dev.neobridge.compat.CustomIngredientBridge;
import dev.neobridge.ext.PersistentData;
import dev.neobridge.loot.GlobalLootModifiers;
import dev.neobridge.network.NetworkBridge;
import dev.neobridge.registry.DataMapLoader;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.registry.FabricBrewingRecipeRegistryBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
import net.neoforged.fml.event.lifecycle.InterModProcessEvent;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.conditions.NeoForgeConditions;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import net.neoforged.neoforge.event.brewing.RegisterBrewingRecipesEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.fluids.crafting.DataComponentFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.EmptyFluidIngredient;
import net.neoforged.neoforge.fluids.crafting.FluidIngredient;
import net.neoforged.neoforge.fluids.crafting.TagFluidIngredient;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public final class NeoBridgeInit implements ModInitializer {
   public void onInitialize() {
      NeoModManager.createContainers();
      dev.neobridge.ext.MenuBridge.register();
      // dados extra de spawn das entidades dos mods (contraptions do Create...): ver ServerEntityPairingMixin
      net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C()
         .register(net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload.TYPE, net.neoforged.neoforge.network.payload.AdvancedAddEntityPayload.STREAM_CODEC);
      net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C()
         .register(net.neoforged.neoforge.network.payload.RecipeContentPayload.TYPE, net.neoforged.neoforge.network.payload.RecipeContentPayload.STREAM_CODEC);
      net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C()
         .register(net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload.TYPE, net.neoforged.neoforge.network.payload.AuxiliaryLightDataPayload.STREAM_CODEC);
      net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.playS2C()
         .register(net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload.TYPE, net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload.STREAM_CODEC);
      net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback.EVENT
         .register((dispatcher, context, selection) -> dev.neobridge.command.NeoBridgeCommand.register(dispatcher));
      if (NeoModManager.hasMods()) {
         boolean client = net.neoforged.fml.loading.FMLEnvironment.dist.isClient();
         if (client) {
            dev.neobridge.client.EarlyOptions.show();
         }

         PersistentData.init();
         NeoForgeMod.neobridge$init();
         registerBuiltins();
         NeoModManager.constructAll();
         if (client) {
            NeoModManager.restoreGameLanguage();
         }

         NeoModManager.runRegistration();
         NeoModManager.loadConfigs();
         net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents.MODIFY.register(
            context -> NeoModManager.postToAll(c -> new net.neoforged.neoforge.event.ModifyDefaultComponentsEvent(context), "modificar componentes dos itens")
         );
         var addBlocks = new net.neoforged.neoforge.event.BlockEntityTypeAddBlocksEvent();
         NeoModManager.postToAll(c -> addBlocks, "juntar blocos aos block entities");
         NeoModManager.postToAll(c -> new EntityAttributeCreationEvent(), "registrar atributos");
         var addedAttributes = new java.util.HashMap<net.minecraft.world.entity.EntityType<? extends net.minecraft.world.entity.LivingEntity>, net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder>();
         var attributeModification = new net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent(addedAttributes);
         NeoModManager.postToAll(c -> attributeModification, "juntar atributos");
         net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent.apply(addedAttributes);
         NeoModManager.postToAll(c -> new RegisterSpawnPlacementsEvent(), "registrar spawn placements");
         if (client) {
            dev.neobridge.client.EarlyOptions.hide();
         } else {
            commonSetup();
         }

         NetworkBridge.install();
         dev.neobridge.network.ConfigurationBridge.install();
         GameEventBridge.install();
         dev.neobridge.event.ForgeTickBridge.install();
         net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents.SERVER_STARTED.register(server -> {
            for (net.minecraft.server.level.ServerLevel level : server.getAllLevels()) {
               var forced = level.getDataStorage().get(net.minecraft.world.level.ForcedChunksSavedData.factory(), "chunks");
               if (forced != null) {
                  ForcedChunkManager.reinstatePersistentChunks(level, forced);
               }
            }

            int[] links = dev.neobridge.runtime.LateLink.stats();
            if (links[0] + links[1] > 0) {
               NeoBridge.LOG.info(
                  "Tempo real: {} chamada(s) ligada(s) a metodos/campos existentes (Fabric API, outros mods), {} com valor seguro",
                  links[0], links[1]
               );
            }
         });
         CreativeTabBridge.install();
         DataMapLoader.install();
         dev.neobridge.ext.ElytraBridge.install();
         GlobalLootModifiers.install();
         BiomeModifierBridge.install();
         FabricBrewingRecipeRegistryBuilder.BUILD.register(builder -> {
            var server = ServerLifecycleHooks.getCurrentServer();
            RegistryAccess access = server != null ? server.registryAccess() : RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
            NeoForge.EVENT_BUS.post(new RegisterBrewingRecipesEvent(builder, access));
         });
      }
   }

   /**
    * Do common setup ao IMC. No cliente so corre na primeira recarga, antes do setup do cliente, como no NeoForge:
    * o Immersive Railroading le la os seus ficheiros, e aqui o gestor de recursos ainda nem existe.
    */
   public static void commonSetup() {
      NeoModManager.postToAll(FMLCommonSetupEvent::new, "common setup");
      net.neoforged.neoforge.common.DeferredSpawnEggItem.registerDispenseBehavior();
      dev.neobridge.FireBridge.install();
      dev.neobridge.bridge.DispenserBridge.install();
      NeoModManager.postToAll(c -> new RegisterCapabilitiesEvent(), "registrar capabilities");
      if (NeoForgeMod.MILK.isBound()) {
         new RegisterCapabilitiesEvent().registerItem(
            net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.ITEM,
            (stack, context) -> new net.neoforged.neoforge.fluids.capability.wrappers.FluidBucketWrapper(stack), net.minecraft.world.item.Items.MILK_BUCKET
         );
      }

      // as capabilities do Forge: o evento dele, e depois os blocos e itens dos mods Forge expostos as do NeoForge
      NeoModManager.postToAll(c -> new net.neoforged.neoforge.common.capabilities.RegisterCapabilitiesEvent(), "registrar capabilities (Forge)");
      dev.neobridge.capability.ForgeCapExports.install(new RegisterCapabilitiesEvent(), NeoModManager.forgeModIds());
      dev.neobridge.capability.FabricExports.install();
      NeoModManager.postToAll(c -> new RegisterDataMapTypesEvent(), "registrar data maps");
      ForcedChunkManager.init();
      NeoModManager.postToAll(InterModEnqueueEvent::new, "enviar IMC");
      NeoModManager.postToAll(InterModProcessEvent::new, "processar IMC");
   }

   /** Condicoes, ingredientes e ingredientes de fluido que o proprio NeoForge registra. */
   private static void registerBuiltins() {
      NeoForgeConditions.register();
      CustomIngredientBridge.registerBuiltins();
      fluidIngredient("simple", net.neoforged.neoforge.fluids.crafting.SimpleFluidIngredient.Tipo.INSTANCE);
      fluidIngredient("tag", TagFluidIngredient.TYPE);
      fluidIngredient("empty", EmptyFluidIngredient.TYPE);
      fluidIngredient("compound", net.neoforged.neoforge.fluids.crafting.CompoundFluidIngredient.TYPE);
      fluidIngredient("components", DataComponentFluidIngredient.TYPE);
      fluidIngredient("difference", net.neoforged.neoforge.fluids.crafting.DifferenceFluidIngredient.TYPE);
      fluidIngredient("intersection", net.neoforged.neoforge.fluids.crafting.IntersectionFluidIngredient.TYPE);
      fluidIngredient("custom_display", net.neoforged.neoforge.fluids.crafting.CustomDisplayFluidIngredient.TYPE);
      slotDisplay("fluid", net.neoforged.neoforge.fluids.crafting.display.FluidSlotDisplay.TYPE);
      slotDisplay("fluid_stack", net.neoforged.neoforge.fluids.crafting.display.FluidStackSlotDisplay.TYPE);
      slotDisplay("fluid_tag", net.neoforged.neoforge.fluids.crafting.display.FluidTagSlotDisplay.TYPE);
      register(NeoForgeRegistries.GLOBAL_LOOT_MODIFIER_SERIALIZERS, "add_table", net.neoforged.neoforge.common.loot.AddTableLootModifier.CODEC);
      register(NeoForgeRegistries.HOLDER_SET_TYPES, "any", net.neoforged.neoforge.registries.holdersets.AnyHolderSet.TYPE);
      register(BuiltInRegistries.LOOT_CONDITION_TYPE, "can_item_perform_ability", net.neoforged.neoforge.common.loot.CanItemPerformAbility.LOOT_CONDITION_TYPE);
      register(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE, "piglin_neutral_armor", net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate.CODEC);
      register(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE, "snow_boots", net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate.CODEC);
      register(BuiltInRegistries.ENTITY_SUB_PREDICATE_TYPE, "is_trident", net.neoforged.neoforge.common.advancements.critereon.TridentEntityPredicate.CODEC);
      register(BuiltInRegistries.ITEM_SUB_PREDICATE_TYPE, "item_ability", net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate.TYPE);
      register(BuiltInRegistries.ITEM_SUB_PREDICATE_TYPE, "piglin_currency", net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate.TYPE);
      register(NeoForgeRegistries.HOLDER_SET_TYPES, "and", net.neoforged.neoforge.registries.holdersets.AndHolderSet.TYPE);
      register(NeoForgeRegistries.HOLDER_SET_TYPES, "or", net.neoforged.neoforge.registries.holdersets.OrHolderSet.TYPE);
      register(NeoForgeRegistries.HOLDER_SET_TYPES, "not", net.neoforged.neoforge.registries.holdersets.NotHolderSet.TYPE);
   }

   private static void slotDisplay(String name, net.minecraft.world.item.crafting.display.SlotDisplay.Type<?> type) {
      Registry.register(BuiltInRegistries.SLOT_DISPLAY, ResourceLocation.fromNamespaceAndPath("neoforge", name), type);
   }

   private static void fluidIngredient(String name, net.neoforged.neoforge.fluids.crafting.FluidIngredientType<?> type) {
      register(NeoForgeRegistries.FLUID_INGREDIENT_TYPES, name, type);
   }

   private static <T> void register(Registry<T> registry, String name, T value) {
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("neoforge", name);
      if (!registry.containsKey(id)) {
         Registry.register(registry, id, value);
      }
   }
}
