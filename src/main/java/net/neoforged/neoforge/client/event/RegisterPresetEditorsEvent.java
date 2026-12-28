package net.neoforged.neoforge.client.event;

public class RegisterPresetEditorsEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset>, net.minecraft.client.gui.screens.worldselection.PresetEditor> editors;
   public RegisterPresetEditorsEvent(java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset>, net.minecraft.client.gui.screens.worldselection.PresetEditor> p0) {
      this.editors = p0;
   }
   public void register(net.minecraft.resources.ResourceKey<net.minecraft.world.level.levelgen.presets.WorldPreset> p0, net.minecraft.client.gui.screens.worldselection.PresetEditor p1) {
      this.editors.put(p0, p1);
   }
}
