package net.neoforged.neoforge.client;

import dev.neobridge.NeoModManager;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.gui.screens.worldselection.PresetEditor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import net.neoforged.neoforge.client.event.RegisterPresetEditorsEvent;

/** O botao "Personalizar" dos tipos de mundo dos mods. */
public final class PresetEditorManager {
   private static final Map<ResourceKey<WorldPreset>, PresetEditor> EDITORS = new HashMap<>();

   private PresetEditorManager() {
   }

   public static void neobridge$init() {
      NeoModManager.postToAll(c -> new RegisterPresetEditorsEvent(EDITORS), "registrar editores de tipos de mundo");
   }

   public static PresetEditor get(ResourceKey<WorldPreset> key) {
      PresetEditor custom = EDITORS.get(key);
      return custom != null ? custom : PresetEditor.EDITORS.get(Optional.of(key));
   }
}
