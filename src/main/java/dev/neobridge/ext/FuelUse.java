package dev.neobridge.ext;

import java.util.function.Supplier;
import net.minecraft.world.item.crafting.RecipeType;

/** O tipo de receita de quem pergunta pelo combustivel: o jogo so passa o item. */
public final class FuelUse {
   private static final ThreadLocal<RecipeType<?>> TYPE = new ThreadLocal<>();

   private FuelUse() {
   }

   public static RecipeType<?> current() {
      RecipeType<?> type = TYPE.get();
      return type == null ? RecipeType.SMELTING : type;
   }

   public static <T> T with(RecipeType<?> type, Supplier<T> ask) {
      RecipeType<?> before = TYPE.get();
      TYPE.set(type);
      try {
         return ask.get();
      } finally {
         TYPE.set(before);
      }
   }
}
