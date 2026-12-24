package net.neoforged.neoforge.client.extensions;

public interface IKeyMappingExtension {
   public abstract com.mojang.blaze3d.platform.InputConstants.Key getKey();
   public default boolean isActiveAndMatches(com.mojang.blaze3d.platform.InputConstants.Key p0) {
      return false;
   }
   public default void setToDefault() {
   }
   public abstract void setKeyConflictContext(net.neoforged.neoforge.client.settings.IKeyConflictContext p0);
   public abstract net.neoforged.neoforge.client.settings.IKeyConflictContext getKeyConflictContext();
   public abstract net.neoforged.neoforge.client.settings.KeyModifier getDefaultKeyModifier();
   public abstract net.neoforged.neoforge.client.settings.KeyModifier getKeyModifier();
   public abstract void setKeyModifierAndCode(net.neoforged.neoforge.client.settings.KeyModifier p0, com.mojang.blaze3d.platform.InputConstants.Key p1);
   public default boolean isConflictContextAndModifierActive() {
      return false;
   }
   public default boolean hasKeyModifierConflict(net.minecraft.client.KeyMapping p0) {
      return false;
   }
}
