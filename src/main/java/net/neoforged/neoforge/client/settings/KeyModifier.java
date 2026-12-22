package net.neoforged.neoforge.client.settings;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public enum KeyModifier {
   CONTROL(341, 345),
   SHIFT(340, 344),
   ALT(342, 346),
   NONE();

   public static final KeyModifier[] MODIFIER_VALUES = new KeyModifier[]{SHIFT, CONTROL, ALT};
   private final int[] keys;

   private KeyModifier(int... keys) {
      this.keys = keys;
   }

   public static KeyModifier getActiveModifier() {
      for (KeyModifier m : MODIFIER_VALUES) {
         if (m.isActive(null)) {
            return m;
         }
      }

      return NONE;
   }

   public static List<KeyModifier> getActiveModifiers() {
      List<KeyModifier> out = new ArrayList<>();

      for (KeyModifier m : MODIFIER_VALUES) {
         if (m.isActive(null)) {
            out.add(m);
         }
      }

      return out;
   }

   public static KeyModifier getKeyModifier(Key key) {
      for (KeyModifier m : MODIFIER_VALUES) {
         if (m.matches(key)) {
            return m;
         }
      }

      return NONE;
   }

   public static boolean isKeyCodeModifier(Key key) {
      return getKeyModifier(key) != NONE;
   }

   public static KeyModifier valueFromString(String name) {
      try {
         return valueOf(name);
      } catch (NullPointerException | IllegalArgumentException var2) {
         return NONE;
      }
   }

   public boolean matches(Key key) {
      if (key.getType() != Type.KEYSYM) {
         return false;
      } else {
         for (int k : this.keys) {
            if (k == key.getValue()) {
               return true;
            }
         }

         return false;
      }
   }

   public boolean isActive(IKeyConflictContext context) {
      if (this == NONE) {
         return true;
      } else {
         long window = Minecraft.getInstance().getWindow().getWindow();

         for (int k : this.keys) {
            if (InputConstants.isKeyDown(window, k)) {
               return true;
            }
         }

         return false;
      }
   }

   public Component getCombinedName(Key key, Supplier<Component> defaultLogic) {
      return defaultLogic.get();
   }

   public Key[] codes() {
      Key[] out = new Key[this.keys.length];

      for (int i = 0; i < this.keys.length; i++) {
         out[i] = Type.KEYSYM.getOrCreate(this.keys[i]);
      }

      return out;
   }
}
