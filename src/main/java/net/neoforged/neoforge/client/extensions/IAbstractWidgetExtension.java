package net.neoforged.neoforge.client.extensions;

public interface IAbstractWidgetExtension {
   public default void onClick(double p0, double p1, int p2) {
      ((net.minecraft.client.gui.components.AbstractWidget)this).onClick(p0, p1);
   }
}
