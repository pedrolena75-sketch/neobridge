package net.neoforged.neoforge.common;

import com.mojang.serialization.Codec;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ItemAbility {
   private static final Map<String, ItemAbility> ABILITIES = new ConcurrentHashMap<>();
   public static final Codec<ItemAbility> CODEC = Codec.STRING.xmap(ItemAbility::get, ItemAbility::name);
   private final String name;

   private ItemAbility(String name) {
      this.name = name;
   }

   public static ItemAbility get(String name) {
      return ABILITIES.computeIfAbsent(name, ItemAbility::new);
   }

   public static java.util.Collection<ItemAbility> getActions() {
      return ABILITIES.values();
   }

   public String name() {
      return this.name;
   }

   @Override
   public String toString() {
      return "ItemAbility[" + this.name + "]";
   }
}
