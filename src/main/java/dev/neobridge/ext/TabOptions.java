package dev.neobridge.ext;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;

/** O que o NeoForge deixa dizer a mais sobre um separador do inventario criativo. */
public final class TabOptions {
   public final List<ResourceLocation> before = new ArrayList<>();
   public final List<ResourceLocation> after = new ArrayList<>();
   public boolean searchBar;
   public int searchBarWidth = 89;
   public int labelColor = 4210752;
   public int slotColor = -2130706433;

   public interface Holder {
      TabOptions neobridge$options();

      void neobridge$options(TabOptions options);

      void neobridge$place(int page, int index);
   }
}
