package dev.neobridge.ext;

import com.mojang.datafixers.util.Either;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import org.jetbrains.annotations.Nullable;

/** O gerador que esta a criar um bicho neste momento, para o FinalizeSpawnEvent o poder dizer. */
public final class SpawnerOwner {
   private static final ThreadLocal<Either<BlockEntity, Entity>> CURRENT = new ThreadLocal<>();

   private SpawnerOwner() {
   }

   @Nullable
   public static Either<BlockEntity, Entity> current() {
      return CURRENT.get();
   }

   public static <T> T with(@Nullable Either<BlockEntity, Entity> owner, java.util.function.Supplier<T> action) {
      CURRENT.set(owner);
      try {
         return action.get();
      } finally {
         CURRENT.remove();
      }
   }

   /** Com dados proprios no gerador o jogo nao chama o finalizeSpawn, mas o NeoForge avisa os mods na mesma. */
   public static void announce(Mob mob, ServerLevel level, EntitySpawnReason reason, Either<BlockEntity, Entity> owner) {
      if (BridgeEventBus.heard(FinalizeSpawnEvent.class)) {
         FinalizeSpawnEvent event = new FinalizeSpawnEvent(
            mob, level, mob.getX(), mob.getY(), mob.getZ(), level.getCurrentDifficultyAt(mob.blockPosition()), reason, null, owner
         );
         NeoForge.EVENT_BUS.post(event);
         if (event.isSpawnCancelled()) {
            mob.discard();
         }
      }
   }

   public interface Owned {
      void neobridge$owner(Either<BlockEntity, Entity> owner);
   }
}
