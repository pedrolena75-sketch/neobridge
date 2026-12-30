package net.neoforged.fml;

import net.neoforged.neoforgespi.language.IModInfo;

public class ModLoadingWarning {
   private final IModInfo mod;
   private final String message;
   private final Object[] context;

   public ModLoadingWarning(IModInfo mod, ModLoadingStage stage, String message, Object... context) {
      this.mod = mod;
      this.message = message;
      this.context = context;
   }

   public String formatToString() {
      return (this.mod == null ? "" : this.mod.getModId() + ": ") + this.message + (this.context.length == 0 ? "" : " " + java.util.Arrays.toString(this.context));
   }
}
