package net.neoforged.fml.common.asm.enumextension;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Ponte: marca um enum estendido como coisa que viaja na rede, e de que lado tem de bater certo. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface NetworkedEnum {
   NetworkCheck value();

   enum NetworkCheck {
      CLIENTBOUND,
      SERVERBOUND,
      BIDIRECTIONAL
   }
}
