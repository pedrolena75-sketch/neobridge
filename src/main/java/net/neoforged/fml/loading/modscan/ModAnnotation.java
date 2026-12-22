package net.neoforged.fml.loading.modscan;

public final class ModAnnotation {
   private ModAnnotation() {
   }

   public record EnumHolder(String desc, String value) {
      public String getDesc() {
         return this.desc;
      }

      public String getValue() {
         return this.value;
      }
   }
}
