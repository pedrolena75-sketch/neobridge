package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(Entity.class)
public abstract class EntityExtensionMixin implements IEntityExtension {
   /** So e verdade entre a entrada e a saida do mundo: no construtor a entidade ainda esta a meio. */
   @Unique
   private boolean neobridge$addedToLevel;

   @Override
   public boolean isAddedToLevel() {
      return this.neobridge$addedToLevel;
   }

   @Override
   public void onAddedToLevel() {
      this.neobridge$addedToLevel = true;
   }

   @Override
   public void onRemovedFromLevel() {
      this.neobridge$addedToLevel = false;
   }
}
