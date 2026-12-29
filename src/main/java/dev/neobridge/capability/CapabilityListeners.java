package dev.neobridge.capability;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;

/** Quem quer saber quando muda o que um bloco oferece. So no fio do servidor; as referencias sao fracas, como no NeoForge. */
public final class CapabilityListeners {
   private final Long2ObjectMap<Map<BlockPos, List<WeakReference<ICapabilityInvalidationListener>>>> byChunk = new Long2ObjectOpenHashMap<>();

   public void add(BlockPos pos, ICapabilityInvalidationListener listener) {
      List<WeakReference<ICapabilityInvalidationListener>> here = this.byChunk
         .computeIfAbsent(ChunkPos.asLong(pos), k -> new HashMap<>())
         .computeIfAbsent(pos.immutable(), k -> new ArrayList<>());
      // shortcut: as mortas saem aqui e nos avisos; se houver muitas posicoes largadas, varrer tambem de tempos a tempos
      here.removeIf(ref -> ref.get() == null || ref.get() == listener);
      here.add(new WeakReference<>(listener));
   }

   public void invalidate(BlockPos pos) {
      if (!this.byChunk.isEmpty()) {
         Map<BlockPos, ?> chunk = this.byChunk.get(ChunkPos.asLong(pos));
         if (chunk != null) {
            this.tell(ChunkPos.asLong(pos), pos);
         }
      }
   }

   public void invalidate(ChunkPos pos) {
      Map<BlockPos, ?> chunk = this.byChunk.get(pos.toLong());
      if (chunk != null) {
         for (BlockPos block : List.copyOf(chunk.keySet())) {
            this.tell(pos.toLong(), block);
         }
      }
   }

   /** Quem responde false ja nao quer saber. Durante o aviso podem entrar outros, que ficam para o seguinte. */
   private void tell(long chunkKey, BlockPos pos) {
      Map<BlockPos, List<WeakReference<ICapabilityInvalidationListener>>> chunk = this.byChunk.get(chunkKey);
      List<WeakReference<ICapabilityInvalidationListener>> here = chunk == null ? null : chunk.get(pos);
      if (here == null) {
         return;
      }

      for (WeakReference<ICapabilityInvalidationListener> ref : List.copyOf(here)) {
         ICapabilityInvalidationListener listener = ref.get();
         if (listener == null || !listener.onInvalidate()) {
            here.remove(ref);
         }
      }

      if (here.isEmpty() && chunk.remove(pos, here) && chunk.isEmpty()) {
         this.byChunk.remove(chunkKey);
      }
   }
}
