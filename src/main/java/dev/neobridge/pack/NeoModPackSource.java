package dev.neobridge.pack;

import java.io.IOException;
import java.util.ArrayList;
import net.minecraft.SharedConstants;
import net.minecraft.server.packs.FeatureFlagsMetadataSection;
import net.minecraft.server.packs.OverlayMetadataSection;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.loader.LoadedJar;
import dev.neobridge.loader.ScannedJar;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.fabricmc.fabric.impl.resource.loader.FabricResourcePackProfile;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.neoforged.neoforge.resource.EmptyPackResources;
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

   /** Pastas a mais que so o NeoForge le. */
   public static final MetadataSectionType<OverlayMetadataSection> NEOFORGE_OVERLAYS = new MetadataSectionType<>("neoforge:overlays", OverlayMetadataSection.TYPE.codec());

   private final PackType type;

   public NeoModPackSource(PackType type) {
      this.type = type;
   }

   public void loadPacks(Consumer<Pack> onLoad) {
      // como no NeoForge: no ecra dos pacotes ha uma so linha para todos os mods, e os deles andam atras dela
      // shortcut: ignora o showAsResourcePack/showAsDataPack do mods.toml, ate aparecer um mod que o ligue
      boolean client = this.type == PackType.CLIENT_RESOURCES;
      String parent = client ? "mod_resources" : "mod_data";
      List<Pack> packs = new ArrayList<>();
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
               Pack.ResourcesSupplier resources = new PathResourcesSupplier(jar.root());
               Metadata metadata = this.metadata(location, resources);
               PackSelectionConfig selection = new PackSelectionConfig(true, Position.TOP, false);
               Pack pack = new Pack(location, resources, metadata, selection);
               ((FabricResourcePackProfile)pack).fabric_setParentsPredicate(enabled -> enabled.contains(parent));
               packs.add(pack);
            } catch (Exception var8) {
               NeoBridge.LOG.error("Falha ao criar resource pack de {}", info.modId(), var8);
            }
         }
      }

      if (!packs.isEmpty()) {
         onLoad.accept(Pack.readMetaAndCreate(
            new PackLocationInfo(parent, Component.literal(client ? "Mod Resources" : "Mod Data"), PackSource.DEFAULT, Optional.empty()),
            new EmptyPackResources.EmptyResourcesSupplier(new PackMetadataSection(
               Component.translatable(client ? "fml.resources.modresources" : "fml.resources.moddata", packs.size()),
               SharedConstants.getCurrentVersion().getPackVersion(this.type), Optional.empty()
            )),
            this.type,
            new PackSelectionConfig(true, Position.TOP, false)
         ));
         packs.forEach(onLoad);
      }
   }

   /** O pack.mcmeta de um mod nao e obrigatorio, mas o que la vier conta: funcionalidades do jogo e pastas a mais (overlays). */
   private Metadata metadata(PackLocationInfo location, Pack.ResourcesSupplier resources) throws IOException {
      try (PackResources pack = resources.openPrimary(location)) {
         FeatureFlagsMetadataSection features = pack.getMetadataSection(FeatureFlagsMetadataSection.TYPE);
         int version = SharedConstants.getCurrentVersion().getPackVersion(this.type);
         List<String> overlays = new ArrayList<>();
         for (MetadataSectionType<OverlayMetadataSection> kind : List.of(OverlayMetadataSection.TYPE, NEOFORGE_OVERLAYS)) {
            OverlayMetadataSection section = pack.getMetadataSection(kind);
            if (section != null) {
               overlays.addAll(section.overlaysForVersion(version));
            }
         }

         return new Metadata(
            Component.literal(location.title().getString() + " (NeoForge)"), PackCompatibility.COMPATIBLE, features == null ? FeatureFlagSet.of() : features.flags(), List.copyOf(overlays)
         );
      }
   }
}
