package net.neoforged.neoforge.common.extensions;

public interface IAdvancementBuilderExtension {
   public default net.minecraft.advancements.AdvancementHolder save(java.util.function.Consumer<net.minecraft.advancements.AdvancementHolder> p0, net.minecraft.resources.ResourceLocation p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      return null;
   }
}
