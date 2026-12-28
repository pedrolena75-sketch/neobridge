package dev.neobridge.mixin.event;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.neobridge.compat.EntityHooks;
import dev.neobridge.ext.LevelParts;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMaps;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.entity.PartEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Entidades a entrar e sair do mundo, e as partes das que sao compostas (o Guardiao do Caos do Draconic). */
public final class EntityHookMixins {
   private EntityHookMixins() {
   }

   @Mixin(targets = "net.minecraft.server.level.ServerLevel$EntityCallbacks")
   public abstract static class ServerTracking {
      @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$added(Entity entity, CallbackInfo ci) {
         EntityHooks.added(entity);
      }

      @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$removed(Entity entity, CallbackInfo ci) {
         EntityHooks.removed(entity);
      }
   }

   @Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel$EntityCallbacks")
   public abstract static class ClientTracking {
      @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$added(Entity entity, CallbackInfo ci) {
         EntityHooks.added(entity);
      }

      @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("TAIL"))
      private void neobridge$removed(Entity entity, CallbackInfo ci) {
         EntityHooks.removed(entity);
      }
   }

   @Mixin(ServerLevel.class)
   public abstract static class PartById {
      @ModifyReturnValue(method = "getEntityOrPart", at = @At("RETURN"))
      private Entity neobridge$part(Entity found, int id) {
         return found != null ? found : ((LevelParts)this).neobridge$parts().get(id);
      }
   }

   @Mixin(Level.class)
   public abstract static class Parts implements LevelParts {
      @Unique
      private final Int2ObjectMap<PartEntity<?>> neobridge$parts = Int2ObjectMaps.synchronize(new Int2ObjectOpenHashMap<>());

      @Override
      public Int2ObjectMap<PartEntity<?>> neobridge$parts() {
         return this.neobridge$parts;
      }

      @ModifyReturnValue(
         method = "getEntities(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;",
         at = @At("RETURN")
      )
      private List<Entity> neobridge$withParts(List<Entity> found, Entity except, AABB box, Predicate<? super Entity> filter) {
         if (!this.neobridge$parts.isEmpty()) {
            for (PartEntity<?> part : List.copyOf(this.neobridge$parts.values())) {
               if (part != except && part.getParent() != except && part.getBoundingBox().intersects(box) && (filter == null || filter.test(part))) {
                  found.add(part);
               }
            }
         }

         return found;
      }

      @Inject(
         method = "getEntities(Lnet/minecraft/world/level/entity/EntityTypeTest;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;Ljava/util/List;I)V",
         at = @At("TAIL")
      )
      private <T extends Entity> void neobridge$withTypedParts(
         EntityTypeTest<Entity, T> type, AABB box, Predicate<? super T> filter, List<? super T> found, int max, CallbackInfo ci
      ) {
         if (!this.neobridge$parts.isEmpty()) {
            for (PartEntity<?> part : List.copyOf(this.neobridge$parts.values())) {
               T typed = found.size() < max ? type.tryCast(part) : null;
               if (typed != null && part.getBoundingBox().intersects(box) && filter.test(typed)) {
                  found.add(typed);
               }
            }
         }
      }
   }
}
