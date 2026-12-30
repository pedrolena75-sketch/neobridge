package dev.neobridge.bridge;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;

/**
 * onLoad e onChunkUnloaded do NeoForge para os blocos dos mods NeoForge (um por lado: servidor e cliente).
 * O NeoForge chama o onLoad no inicio do tick seguinte (Level.addFreshBlockEntities), nunca a meio do carregamento do
 * chunk: um bloco que no onLoad pede um chunk ao mundo ficava a espera do chunk que estava a carregar e o servidor
 * parava (o Waystones encravava o jogo mais de um minuto). E so para mods NeoForge: os multiloader de Fabric
 * (o Waystones, pelo Balm) tem um onLoad para o NeoForge que no Fabric ninguem lhes deve chamar.
 */
public final class BlockEntityLoads {
   private static final ClassValue<Boolean> FROM_NEOFORGE_MOD = new ClassValue<>() {
      @Override
      protected Boolean computeValue(Class<?> cls) {
         for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            if (NeoModManager.modIdOf(c) != null) {
               return true;
            }
         }

         return false;
      }
   };
   private final Queue<BlockEntity> pending = new ConcurrentLinkedQueue<>();

   public void loaded(BlockEntity blockEntity) {
      if (blockEntity.getLevel() instanceof dev.neobridge.ext.FreshBlockEntities level) {
         level.addFreshBlockEntities(java.util.List.of(blockEntity));
      }

      if (FROM_NEOFORGE_MOD.get(blockEntity.getClass())) {
         this.pending.add(blockEntity);
      }
   }

   public void unloaded(BlockEntity blockEntity) {
      if (FROM_NEOFORGE_MOD.get(blockEntity.getClass())) {
         ((IBlockEntityExtension)blockEntity).onChunkUnloaded();
      }
   }

   /** No inicio do tick: os que entretanto sairam do mundo ficam de fora; os que o onLoad carregar ficam para o seguinte. */
   public void tick() {
      for (int n = this.pending.size(); n > 0; n--) {
         BlockEntity blockEntity = this.pending.poll();
         if (blockEntity == null) {
            return;
         }

         Level level = blockEntity.getLevel();
         if (!blockEntity.isRemoved() && level != null && level.isLoaded(blockEntity.getBlockPos())) {
            try {
               ((IBlockEntityExtension)blockEntity).onLoad();
            } catch (RuntimeException e) {
               NeoBridge.LOG.error("onLoad de {} em {} falhou", blockEntity.getClass().getName(), blockEntity.getBlockPos(), e);
            }
         }
      }
   }

   /** O mundo fechou: os que esperavam eram desse mundo. */
   public void clear() {
      this.pending.clear();
   }
}
