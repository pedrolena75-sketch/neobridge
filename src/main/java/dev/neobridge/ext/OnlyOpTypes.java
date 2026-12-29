package dev.neobridge.ext;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.world.entity.EntityType;

/** Tipos de criatura marcados com setOnlyOpCanSetNbt. */
public final class OnlyOpTypes {
   public static final Set<EntityType<?>> TYPES = ConcurrentHashMap.newKeySet();

   private OnlyOpTypes() {
   }
}
