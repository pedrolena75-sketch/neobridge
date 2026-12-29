package dev.neobridge.mixin;

import dev.neobridge.pack.NeoModPackSource;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PackRepository.class})
public abstract class PackRepositoryMixin {
   @Shadow
   @Final
   @Mutable
   private Set<RepositorySource> sources;

   public synchronized void addPackFinder(RepositorySource packFinder) {
      this.sources.add(packFinder);
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void neobridge$addNeoModPacks(RepositorySource[] repositorySources, CallbackInfo ci) {
      Set<RepositorySource> withNeoMods = new LinkedHashSet<>(this.sources);
      // AddPackFindersEvent: o tipo do repositorio e deduzido das fontes vanilla (dados do servidor ou recursos do cliente)
      PackType type = null;
      for (RepositorySource source : repositorySources) {
         if (source instanceof BuiltInPackSource builtIn) {
            type = builtIn.packType;
         }
      }

      withNeoMods.add(new NeoModPackSource(type == null ? PackType.SERVER_DATA : type));
      if (type != null && dev.neobridge.NeoModManager.hasMods()) {
         net.neoforged.fml.ModLoader.postEvent(new net.neoforged.neoforge.event.AddPackFindersEvent(type, withNeoMods::add));
      }

      this.sources = withNeoMods;
   }
}
