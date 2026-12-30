package net.neoforged.neoforge.client;

import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.fml.IExtensionPoint;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforgespi.language.IModInfo;

/** Como um mod Forge oferece o seu ecra de configuracao. O IConfigScreenFactory e a versao NeoForge do mesmo. */
public class ConfigScreenHandler {
   public static Optional<BiFunction<Minecraft, Screen, Screen>> getScreenFactoryFor(IModInfo mod) {
      return net.neoforged.fml.ModList.get()
         .getModContainerById(mod.getModId())
         .flatMap(container -> IConfigScreenFactory.neobridge$of(container).map(factory -> (minecraft, parent) -> factory.createScreen(container, parent)));
   }

   public record ConfigScreenFactory(BiFunction<Minecraft, Screen, Screen> screenFunction) implements IExtensionPoint {
      public ConfigScreenFactory(Function<Screen, Screen> screenFunction) {
         this((minecraft, parent) -> screenFunction.apply(parent));
      }
   }
}
