package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;

// Metodos que o NeoForge adiciona a EntityType.Builder
@Mixin(EntityType.Builder.class)
public abstract class EntityTypeBuilderMixin<T extends Entity> {
   @SuppressWarnings("unchecked")
   private EntityType.Builder<T> neobridge$self() {
      return (EntityType.Builder<T>)(Object)this;
   }

   public EntityType.Builder<T> setTrackingRange(int range) {
      return this.neobridge$self().clientTrackingRange(range);
   }

   public EntityType.Builder<T> setUpdateInterval(int interval) {
      return this.neobridge$self().updateInterval(interval);
   }

   @SuppressWarnings("unchecked")
   public EntityType.Builder<T> setShouldReceiveVelocityUpdates(boolean value) {
      return (EntityType.Builder<T>)((net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType.Builder<T>)this.neobridge$self()).alwaysUpdateVelocity(value);
   }
}
