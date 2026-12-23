package dev.neobridge.mixin;

import dev.neobridge.bridge.ModPacks;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.ServerPacksSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Junta ao repositorio de packs do jogo os packs que os mods trazem (ver ModPacks).
 *
 * Atalho: o jogo ja nao diz se um repositorio e de texturas ou de dados, e por isso o tipo e adivinhado pela
 * companhia: so os repositorios de dados levam um ServerPacksSource. E assim desde que a Mojang tirou o PackType
 * do PackRepository, e na pratica nao falha.
 */
@Mixin(PackRepository.class)
public abstract class PackFindersMixin {
   @Shadow
   @Final
   @Mutable
   private Set<RepositorySource> sources;

   @Inject(method = "<init>", at = @At("RETURN"))
   private void neobridge$modPacks(RepositorySource[] given, CallbackInfo ci) {
      List<RepositorySource> extra = ModPacks.sources(neobridge$type(given));
      if (!extra.isEmpty()) {
         Set<RepositorySource> all = new LinkedHashSet<>(this.sources);
         all.addAll(extra);
         this.sources = Set.copyOf(all);
      }
   }

   private static PackType neobridge$type(RepositorySource[] given) {
      for (RepositorySource source : given) {
         if (source instanceof ServerPacksSource) {
            return PackType.SERVER_DATA;
         }
      }

      return PackType.CLIENT_RESOURCES;
   }
}
