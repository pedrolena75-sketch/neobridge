package dev.neobridge.mixin.ext;

import java.util.function.Supplier;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;

// Item.Properties.component(Supplier, valor): atalho do NeoForge para componentes registrados com DeferredHolder
@Mixin(Item.Properties.class)
public abstract class ItemPropertiesMixin {
   public <T> Item.Properties component(Supplier<? extends DataComponentType<T>> type, T value) {
      return ((Item.Properties)(Object)this).component(type.get(), value);
   }

   // so afeta a reparacao na grelha de crafting; o resto do jogo nao olha para isto
   public Item.Properties setNoCombineRepair() {
      return (Item.Properties)(Object)this;
   }

   public Item.Properties setNoRepair() {
      return (Item.Properties)(Object)this;
   }
}
