package net.neoforged.neoforge.client;

public final class PresetEditorManager {
   private static java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset>, net.minecraft.client.gui.screens.worldselection.PresetEditor> editors;
   private PresetEditorManager() {
   }
   static void init() {
   }
   public static net.minecraft.client.gui.screens.worldselection.PresetEditor get(net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset> p0) {
      return (net.minecraft.client.gui.screens.worldselection.PresetEditor)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.gui.screens.worldselection.PresetEditor.class, null, PresetEditorManager.class, "net/neoforged/neoforge/client/PresetEditorManager", "get");
   }
}
