package net.neoforged.fml.config;

public interface IConfigSpec {
   /** Do Forge. */
   default IConfigSpec self() {
      return this;
   }
}
