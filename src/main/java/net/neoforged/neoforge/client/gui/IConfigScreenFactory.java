package net.neoforged.neoforge.client.gui;

import java.util.Optional;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.IExtensionPoint;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforgespi.language.IModInfo;

@FunctionalInterface
public interface IConfigScreenFactory extends IExtensionPoint {
   Screen createScreen(ModContainer var1, Screen var2);

   static Optional<IConfigScreenFactory> getForMod(IModInfo mod) {
      return ModList.get().getModContainerById(mod.getModId()).flatMap(IConfigScreenFactory::neobridge$of);
   }

   /** O do mod, ou o que um mod Forge registou a maneira dele. */
   static Optional<IConfigScreenFactory> neobridge$of(ModContainer container) {
      return container.getCustomExtension(IConfigScreenFactory.class)
         .or(
            () -> container.getCustomExtension(net.neoforged.neoforge.client.ConfigScreenHandler.ConfigScreenFactory.class)
               .map(forge -> (mod, parent) -> forge.screenFunction().apply(net.minecraft.client.Minecraft.getInstance(), parent))
         );
   }
}
