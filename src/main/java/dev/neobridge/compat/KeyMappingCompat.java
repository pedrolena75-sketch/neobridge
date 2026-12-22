package dev.neobridge.compat;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

public final class KeyMappingCompat {
   private KeyMappingCompat() {
   }

   public static KeyMapping create(String name, IKeyConflictContext context, Type type, int keyCode, String category) {
      return new KeyMapping(name, type, keyCode, category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, Key key, String category) {
      return new KeyMapping(name, key.getType(), key.getValue(), category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, KeyModifier modifier, Type type, int keyCode, String category) {
      return new KeyMapping(name, type, keyCode, category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, KeyModifier modifier, Key key, String category) {
      return new KeyMapping(name, key.getType(), key.getValue(), category);
   }

   public static boolean isActiveAndMatches(KeyMapping mapping, Key key) {
      return key.getType() == Type.MOUSE ? mapping.matchesMouse(key.getValue()) : mapping.matches(key.getValue(), -1);
   }

   public static IKeyConflictContext getKeyConflictContext(KeyMapping mapping) {
      return KeyConflictContext.UNIVERSAL;
   }

   public static void setKeyConflictContext(KeyMapping mapping, IKeyConflictContext context) {
   }

   public static KeyModifier getKeyModifier(KeyMapping mapping) {
      return KeyModifier.NONE;
   }

   public static KeyModifier getDefaultKeyModifier(KeyMapping mapping) {
      return KeyModifier.NONE;
   }

   public static Key getKey(KeyMapping mapping) {
      return InputConstants.getKey(mapping.saveString());
   }
}
