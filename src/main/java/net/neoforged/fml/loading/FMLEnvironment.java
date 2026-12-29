package net.neoforged.fml.loading;

import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.api.distmarker.Dist;

public final class FMLEnvironment {
   public static final Dist dist = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT ? Dist.CLIENT : Dist.DEDICATED_SERVER;
   /** Sempre: os mods NeoForge chegam ca em jar acabado, e com false ha os que param o jogo por uma traducao em falta (Jade). */
   public static final boolean production = true;

   private FMLEnvironment() {
   }
}
