package net.neoforged.neoforge.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.resources.ResourceLocation;

/** As camadas de um "render_type" do JSON: a dos blocos e as das entidades e itens. */
public record RenderTypeGroup(RenderType block, RenderType entity, RenderType entityFabulous) {
   public static final RenderTypeGroup EMPTY = new RenderTypeGroup(null, null, null);

   public RenderTypeGroup(RenderType block, RenderType entity) {
      this(block, entity, entity);
   }

   public boolean isEmpty() {
      return this.block == null;
   }

   /** NamedRenderTypeManager do NeoForge, para os nomes do vanilla. */
   public static RenderTypeGroup named(ResourceLocation name) {
      RenderTypeGroup own = NamedRenderTypeManager.NEOBRIDGE$NAMED.get(name);
      if (own != null) {
         return own;
      }

      return switch (name.getPath()) {
         case "solid" -> new RenderTypeGroup(RenderType.solid(), Sheets.solidBlockSheet());
         case "cutout" -> new RenderTypeGroup(RenderType.cutout(), Sheets.cutoutBlockSheet());
         case "cutout_mipped" -> new RenderTypeGroup(RenderType.cutoutMipped(), Sheets.cutoutBlockSheet());
         case "cutout_mipped_all" -> new RenderTypeGroup(RenderType.cutoutMipped(), Sheets.cutoutBlockSheet());
         case "translucent" -> new RenderTypeGroup(RenderType.translucent(), Sheets.translucentItemSheet());
         case "tripwire" -> new RenderTypeGroup(RenderType.tripwire(), Sheets.translucentItemSheet());
         default -> EMPTY;
      };
   }
}
