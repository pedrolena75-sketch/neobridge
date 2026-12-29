package dev.neobridge.compat;

import dev.neobridge.loader.EnumExtender;
import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;

/** O que o NeoForge junta ao Rarity. Os mods chegam ca pelo LateLink. */
public interface RarityExt {
   @SuppressWarnings("unchecked")
   default UnaryOperator<Style> getStyleModifier() {
      return EnumExtender.extra(this) instanceof UnaryOperator<?> style ? (UnaryOperator<Style>)style : style -> style.withColor(((Rarity)(Object)this).color());
   }
}
