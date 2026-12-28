package dev.neobridge.compat;

import dev.neobridge.ext.LevelParts;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.entity.PartEntity;

/** Entidades a entrar e sair do mundo, comum ao servidor e ao cliente. */
public final class EntityHooks {
   private EntityHooks() {
   }

   public static void added(Entity entity) {
      IEntityExtension ext = (IEntityExtension)entity;
      ext.onAddedToLevel();
      if (ext.isMultipartEntity() && ext.getParts() != null) {
         for (PartEntity<?> part : ext.getParts()) {
            ((LevelParts)entity.level()).neobridge$parts().put(part.getId(), part);
         }
      }
   }

   public static void removed(Entity entity) {
      IEntityExtension ext = (IEntityExtension)entity;
      ext.onRemovedFromLevel();
      if (ext.isMultipartEntity() && ext.getParts() != null) {
         for (PartEntity<?> part : ext.getParts()) {
            ((LevelParts)entity.level()).neobridge$parts().remove(part.getId(), part);
         }
      }
   }
}
