package dev.neobridge.compat;

import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.extensions.IKeyMappingExtension;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;

public final class KeyMappingCompat {
   private KeyMappingCompat() {
   }

   /** O que o KeyMappingMixins da as teclas, alem do que o NeoForge mostra aos mods. */
   public interface Extended {
      void neobridge$click();

      void neobridge$init(IKeyConflictContext context, KeyModifier modifier);

      void neobridge$compareIn(IKeyConflictContext context);

      IKeyConflictContext neobridge$comparedContext();
   }

   public static KeyMapping create(String name, IKeyConflictContext context, Type type, int keyCode, String category) {
      return create(name, context, KeyModifier.NONE, type, keyCode, category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, Key key, String category) {
      return create(name, context, KeyModifier.NONE, key.getType(), key.getValue(), category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, KeyModifier modifier, Key key, String category) {
      return create(name, context, modifier, key.getType(), key.getValue(), category);
   }

   public static KeyMapping create(String name, IKeyConflictContext context, KeyModifier modifier, Type type, int keyCode, String category) {
      KeyMapping mapping = new KeyMapping(name, type, keyCode, category);
      init(mapping, context, modifier);
      return mapping;
   }

   /** Tambem depois do super(...) das subclasses dos mods (ver JarPatcher.adaptKeyMappingSuper). */
   public static void init(KeyMapping mapping, IKeyConflictContext context, KeyModifier modifier) {
      ((Extended)mapping).neobridge$init(context, modifier);
   }

   public static boolean isActiveAndMatches(KeyMapping mapping, Key key) {
      return ((IKeyMappingExtension)mapping).isActiveAndMatches(key);
   }

   public static IKeyConflictContext getKeyConflictContext(KeyMapping mapping) {
      return ((IKeyMappingExtension)mapping).getKeyConflictContext();
   }

   public static void setKeyConflictContext(KeyMapping mapping, IKeyConflictContext context) {
      ((IKeyMappingExtension)mapping).setKeyConflictContext(context);
   }

   public static KeyModifier getKeyModifier(KeyMapping mapping) {
      return ((IKeyMappingExtension)mapping).getKeyModifier();
   }

   public static KeyModifier getDefaultKeyModifier(KeyMapping mapping) {
      return ((IKeyMappingExtension)mapping).getDefaultKeyModifier();
   }

   public static Key getKey(KeyMapping mapping) {
      return ((IKeyMappingExtension)mapping).getKey();
   }
}
