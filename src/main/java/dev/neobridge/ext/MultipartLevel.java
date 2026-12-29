package dev.neobridge.ext;

import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import net.neoforged.neoforge.entity.PartEntity;

/** As partes das entidades compostas dos mods, que o jogo so conhece no dragao. */
public interface MultipartLevel {
   void neobridge$parts(PartEntity<?>[] parts, boolean add);

   PartEntity<?> neobridge$part(int id);

   static void track(Object level, Entity entity, boolean add) {
      IEntityExtension extension = (IEntityExtension)entity;
      if (extension.isMultipartEntity() && extension.getParts() != null) {
         ((MultipartLevel)level).neobridge$parts(extension.getParts(), add);
      }
   }
}
