package dev.neobridge.loader;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Nomes do Forge (net.minecraftforge) para os do NeoForge (net.neoforged), que o NeoBridge ja emula. O NeoForge nasceu
 * do Forge no 1.20.1: no 1.21.4 as duas APIs ainda sao quase a mesma, so com outro pacote e alguns nomes trocados. Com
 * esta tabela um mod Forge passa a ser, para o resto do NeoBridge, um mod NeoForge normal.
 *
 * <p>A tabela foi feita comparando as 1201 classes do Forge 1.21.1 com as do NeoForge 21.1 uma a uma. O que nao tem
 * equivalente (as capabilities do Forge) cai no pacote generico e fica sem emulacao: o mod carrega na mesma e essas
 * chamadas sao resolvidas em tempo real com valores seguros, como ja acontece com as APIs NeoForge que faltam.
 *
 * <p>A rede do Forge nao tem equivalente no NeoForge, mas tem implementacao propria: o {@code ChannelBuilder}, o
 * {@code SimpleChannel}, o {@code EventNetworkChannel} e o {@code NetworkRegistry} estao escritos no pacote de destino,
 * por cima da rede do Fabric.
 */
public final class ForgeNames {
   public static final String FORGE = "net/minecraftforge/";
   /** Classes com outro nome no NeoForge (as internas, "$X", acompanham a de fora). */
   private static final Map<String, String> EXACT = new LinkedHashMap<>();
   /** Pacotes, dos mais especificos para os mais gerais. */
   private static final String[][] PACKAGES = {
      {"net/minecraftforge/eventbus/api/", "net/neoforged/bus/api/"},
      {"net/minecraftforge/forgespi/", "net/neoforged/neoforgespi/"},
      {"net/minecraftforge/api/", "net/neoforged/api/"},
      {"net/minecraftforge/fml/", "net/neoforged/fml/"},
      // o NeoForge arrumou estes dois noutros pacotes (as capabilities do Forge ficam no seu proprio pacote: a API do
      // NeoForge tem os mesmos nomes mas outros metodos, e troca-las faria os mods implementar metodos que ninguem chama)
      {"net/minecraftforge/common/crafting/conditions/", "net/neoforged/neoforge/common/conditions/"},
      {"net/minecraftforge/common/crafting/ingredients/", "net/neoforged/neoforge/common/crafting/"},
      // common, event, client, registries, items, fluids, energy, network, server, entity, data, resource, ...
      {"net/minecraftforge/", "net/neoforged/neoforge/"}
   };

   static {
      // o @Mod.EventBusSubscriber do Forge e uma anotacao dentro do @Mod; no NeoForge esta a parte
      EXACT.put("net/minecraftforge/fml/common/Mod$EventBusSubscriber", "net/neoforged/fml/common/EventBusSubscriber");
      EXACT.put("net/minecraftforge/common/MinecraftForge", "net/neoforged/neoforge/common/NeoForge");
      EXACT.put("net/minecraftforge/common/ForgeMod", "net/neoforged/neoforge/common/NeoForgeMod");
      EXACT.put("net/minecraftforge/common/ForgeConfig", "net/neoforged/neoforge/common/NeoForgeConfig");
      EXACT.put("net/minecraftforge/common/ForgeConfigSpec", "net/neoforged/neoforge/common/ModConfigSpec");
      EXACT.put("net/minecraftforge/common/ForgeHooks", "net/neoforged/neoforge/common/CommonHooks");
      EXACT.put("net/minecraftforge/common/ForgeTier", "net/neoforged/neoforge/common/SimpleTier");
      EXACT.put("net/minecraftforge/common/ForgeSpawnEggItem", "net/neoforged/neoforge/common/DeferredSpawnEggItem");
      EXACT.put("net/minecraftforge/common/IForgeShearable", "net/neoforged/neoforge/common/IShearable");
      // as "acoes de ferramenta" do Forge sao as "capacidades de item" do NeoForge
      EXACT.put("net/minecraftforge/common/ToolAction", "net/neoforged/neoforge/common/ItemAbility");
      EXACT.put("net/minecraftforge/common/ToolActions", "net/neoforged/neoforge/common/ItemAbilities");
      EXACT.put("net/minecraftforge/common/world/ForgeBiomeModifiers", "net/neoforged/neoforge/common/world/BiomeModifiers");
      EXACT.put("net/minecraftforge/common/loot/CanToolPerformAction", "net/neoforged/neoforge/common/loot/CanItemPerformAbility");
      EXACT.put("net/minecraftforge/event/ForgeEventFactory", "net/neoforged/neoforge/event/EventHooks");
      EXACT.put("net/minecraftforge/event/entity/living/LivingAttackEvent", "net/neoforged/neoforge/event/entity/living/LivingIncomingDamageEvent");
      EXACT.put("net/minecraftforge/event/entity/living/ShieldBlockEvent", "net/neoforged/neoforge/event/entity/living/LivingShieldBlockEvent");
      EXACT.put("net/minecraftforge/event/brewing/BrewingRecipeRegisterEvent", "net/neoforged/neoforge/event/brewing/RegisterBrewingRecipesEvent");
      EXACT.put("net/minecraftforge/event/entity/SpawnPlacementRegisterEvent", "net/neoforged/neoforge/event/entity/RegisterSpawnPlacementsEvent");
      EXACT.put("net/minecraftforge/event/entity/living/LivingPackSizeEvent", "net/neoforged/neoforge/event/entity/living/SpawnClusterSizeEvent");
      EXACT.put("net/minecraftforge/client/model/ForgeFaceData", "net/neoforged/neoforge/client/model/ExtraFaceData");
      EXACT.put("net/minecraftforge/fluids/ForgeFlowingFluid", "net/neoforged/neoforge/fluids/BaseFlowingFluid");
      EXACT.put("net/minecraftforge/client/gui/widget/ForgeSlider", "net/neoforged/neoforge/client/gui/widget/ExtendedSlider");
      EXACT.put("net/minecraftforge/items/wrapper/EmptyHandler", "net/neoforged/neoforge/items/wrapper/EmptyItemHandler");
      EXACT.put("net/minecraftforge/common/crafting/conditions/TrueCondition", "net/neoforged/neoforge/common/conditions/AlwaysCondition");
      EXACT.put("net/minecraftforge/common/crafting/conditions/FalseCondition", "net/neoforged/neoforge/common/conditions/NeverCondition");
      EXACT.put("net/minecraftforge/common/util/ForgeSoundType", "net/neoforged/neoforge/common/util/DeferredSoundType");
      EXACT.put("net/minecraftforge/client/event/RenderNameTagEvent", "net/neoforged/neoforge/client/event/ForgeRenderNameTagEvent");
      EXACT.put("net/minecraftforge/common/util/MavenVersionStringHelper", "net/neoforged/fml/i18n/MavenVersionTranslator");
      EXACT.put("net/minecraftforge/common/util/ClearableLazy", "net/neoforged/neoforge/common/util/Lazy");
      EXACT.put("net/minecraftforge/registries/RegistryObject", "net/neoforged/neoforge/registries/DeferredHolder");
      EXACT.put("net/minecraftforge/versions/forge/ForgeVersion", "net/neoforged/fml/loading/FMLLoader");
      EXACT.put("net/minecraftforge/gametest/ForgeGameTestHooks", "net/neoforged/neoforge/gametest/GameTestHooks");
      EXACT.put("net/minecraftforge/network/ConnectionType", "net/neoforged/neoforge/network/connection/ConnectionType");
      // os dois PacketDistributor nao sao a mesma coisa: o do Forge e um objeto com constantes e um with(...), o do
      // NeoForge sao metodos estaticos. Com o mesmo nome, um mod Forge ia dar de caras com a API errada.
      EXACT.put("net/minecraftforge/network/PacketDistributor", "net/neoforged/neoforge/network/ForgePacketDistributor");
      // eventos que o NeoForge mudou de sitio ou de forma
      EXACT.put("net/minecraftforge/event/entity/living/LivingDamageEvent", "net/neoforged/neoforge/event/entity/living/ForgeLivingDamageEvent");
      EXACT.put("net/minecraftforge/event/entity/living/MobSpawnEvent$FinalizeSpawn", "net/neoforged/neoforge/event/entity/living/FinalizeSpawnEvent");
      EXACT.put("net/minecraftforge/event/level/BlockEvent$CropGrowEvent", "net/neoforged/neoforge/event/level/block/CropGrowEvent");
      EXACT.put("net/minecraftforge/event/level/SaplingGrowTreeEvent", "net/neoforged/neoforge/event/level/BlockGrowFeatureEvent");
      EXACT.put("net/minecraftforge/client/event/TextureStitchEvent", "net/neoforged/neoforge/client/event/TextureAtlasStitchedEvent");
      EXACT.put("net/minecraftforge/client/event/TextureStitchEvent$Post", "net/neoforged/neoforge/client/event/TextureAtlasStitchedEvent");
      EXACT.put("net/minecraftforge/client/event/CustomizeGuiOverlayEvent$DebugText", "net/neoforged/neoforge/client/event/ForgeDebugTextEvent");
      EXACT.put("net/minecraftforge/registries/DeferredRegister$RegistryHolder", "net/neoforged/neoforge/registries/ForgeRegistryHolder");
      // cliente
      EXACT.put("net/minecraftforge/client/ForgeHooksClient", "net/neoforged/neoforge/client/ClientHooks");
      EXACT.put("net/minecraftforge/client/event/ForgeEventFactoryClient", "net/neoforged/neoforge/client/ClientHooks");
      EXACT.put("net/minecraftforge/client/ForgeRenderTypes", "net/neoforged/neoforge/client/NeoForgeRenderTypes");
      EXACT.put("net/minecraftforge/client/loading/ForgeLoadingOverlay", "net/neoforged/neoforge/client/loading/NeoForgeLoadingOverlay");
      EXACT.put("net/minecraftforge/client/extensions/IForgeBlockAndTintGetter", "net/neoforged/neoforge/common/extensions/IBlockAndTintGetterExtension");
      EXACT.put("net/minecraftforge/server/command/ForgeCommand", "net/neoforged/neoforge/server/command/NeoForgeCommand");
   }

   private ForgeNames() {
   }

   /** O nome interno equivalente no NeoForge, ou o proprio se nao for do Forge. */
   public static String map(String internalName) {
      if (internalName == null || !internalName.startsWith(FORGE)) {
         return internalName;
      }

      // a classe de fora decide: Mod$EventBusSubscriber$Bus segue o Mod$EventBusSubscriber, nao o Mod
      String inner = "";
      String probe = internalName;
      while (true) {
         String mapped = EXACT.get(probe);
         if (mapped != null) {
            return mapped + inner;
         }

         int dollar = probe.lastIndexOf('$');
         if (dollar < 0) {
            break;
         }

         inner = probe.substring(dollar) + inner;
         probe = probe.substring(0, dollar);
      }

      String outer = extensions(probe);
      for (String[] pkg : PACKAGES) {
         if (outer.startsWith(pkg[0])) {
            return pkg[1] + outer.substring(pkg[0].length()) + inner;
         }
      }

      return internalName;
   }

   /**
    * As interfaces que o Forge poe nas classes do jogo (IForgeBlock, IForgeItemStack, ...) chamam-se IBlockExtension,
    * IItemStackExtension e assim por diante no NeoForge, que e o que o NeoBridge ja emula nos seus mixins. Sao perto de
    * 30 e seguem todas a mesma regra.
    */
   private static String extensions(String name) {
      int slash = name.lastIndexOf('/');
      if (slash < 0) {
         return name;
      }

      String pkg = name.substring(0, slash + 1);
      String simple = name.substring(slash + 1);
      if (!pkg.endsWith("/extensions/") || !simple.startsWith("IForge") || simple.length() <= 6) {
         return name;
      }

      return pkg + "I" + simple.substring(6) + "Extension";
   }

   /** O mesmo para nomes com pontos (mixins.json, META-INF/services, ...). */
   public static String mapDotted(String dotted) {
      return map(dotted.replace('.', '/')).replace('/', '.');
   }
}
