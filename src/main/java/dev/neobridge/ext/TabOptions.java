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
   /** null: a barra de deslocar do jogo. */
   public ResourceLocation scroller;
   /** So para o mod a ler de volta: o NeoForge guarda-a e tambem nao a desenha. */
   public ResourceLocation tabsImage = ResourceLocation.withDefaultNamespace("textures/gui/container/creative_inventory/tabs.png");

   public interface Holder {
      TabOptions neobridge$options();

      void neobridge$options(TabOptions options);

      void neobridge$place(int page, int index);
   }
}
