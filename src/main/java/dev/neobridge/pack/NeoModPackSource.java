package dev.neobridge.pack;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.loader.LoadedJar;
import dev.neobridge.loader.ScannedJar;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PathPackResources.PathResourcesSupplier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.world.flag.FeatureFlagSet;

public final class NeoModPackSource implements RepositorySource {
   /** O aviso sai uma vez por mod, nao a cada /reload. */
   private static final java.util.Set<String> WARNED = java.util.concurrent.ConcurrentHashMap.newKeySet();

   public void loadPacks(Consumer<Pack> onLoad) {
      for (LoadedJar jar : NeoBridge.jars()) {
         if (jar.scanned().hasResources()) {
            ScannedJar.ModInfo info = jar.scanned().mods().get(0);
            if (jar.scanned().mods().stream().allMatch(m -> NeoModManager.isDisabled(m.modId()))) {
               // dados de um mod desativado (receitas, worldgen...) referem blocos que nao foram registados
               if (WARNED.add(info.modId())) {
                  NeoBridge.LOG.warn("Dados de {} nao carregados: o mod foi desativado", info.modId());
               }

               continue;
            }


            try {
               PackLocationInfo location = new PackLocationInfo(
                  "neobridge/" + info.modId(), Component.literal(info.displayName()), PackSource.BUILT_IN,
                  // sem isto o jogo da os dados do mod por experimentais e avisa cada vez que se abre o mundo
                  Optional.of(new net.minecraft.server.packs.repository.KnownPack("neoforge", "mod/" + info.modId(), info.version()))
               );
               Metadata metadata = new Metadata(
                  Component.literal(info.displayName() + " (NeoForge)"), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()
               );
               PackSelectionConfig selection = new PackSelectionConfig(true, Position.TOP, false);
               onLoad.accept(new Pack(location, new PathResourcesSupplier(jar.root()), metadata, selection));
            } catch (Exception var8) {
               NeoBridge.LOG.error("Falha ao criar resource pack de {}", info.modId(), var8);
            }
         }
      }
   }
}
