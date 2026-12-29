package dev.neobridge.bridge;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier;
import net.minecraft.util.Unit;
import net.minecraft.util.profiling.ProfilerFiller;

public final class CompositeReloadListener implements IdentifiableResourceReloadListener {
   private final ResourceLocation id;
   private final Supplier<List<PreparableReloadListener>> listeners;

   public CompositeReloadListener(ResourceLocation id, Supplier<List<PreparableReloadListener>> listeners) {
      this.id = id;
      this.listeners = listeners;
   }

   public ResourceLocation getFabricId() {
      return this.id;
   }

   public CompletableFuture<Void> reload(
      PreparationBarrier barrier, ResourceManager manager, ProfilerFiller prepProfiler, ProfilerFiller reloadProfiler, Executor background, Executor game
   ) {
      List<PreparableReloadListener> current = this.listeners.get();
      if (current.isEmpty()) {
         return barrier.wait(Unit.INSTANCE).thenRun(() -> {});
      } else {
         final CompletableFuture<Void> allPrepared = new CompletableFuture<>();
         final AtomicInteger remaining = new AtomicInteger(current.size());
         final CompletableFuture<Unit> outer = allPrepared.thenCompose(v -> barrier.wait(Unit.INSTANCE));
         // como no jogo: cada um so aplica depois de o anterior acabar, que ha mods que contam com os dados do anterior
         CompletableFuture<?> last = CompletableFuture.completedFuture(null);

         for (PreparableReloadListener listener : current) {
            CompletableFuture<?> previous = last;
            last = listener.reload(new PreparationBarrier() {
               public <T> CompletableFuture<T> wait(T value) {
                  if (remaining.decrementAndGet() == 0) {
                     allPrepared.complete(null);
                  }

                  return outer.thenCombine(previous, (u, o) -> value);
               }
            }, manager, prepProfiler, reloadProfiler, background, game);
            // um que falhe a preparar nunca chega a barreira: sem isto os outros ficavam a espera dele para sempre
            last.whenComplete((r, error) -> {
               if (error != null) {
                  allPrepared.completeExceptionally(error);
               }
            });
         }

         return last.thenRun(() -> {});
      }
   }

   public String getName() {
      return this.id.toString();
   }
}
