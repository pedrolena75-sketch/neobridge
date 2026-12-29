package dev.neobridge.compat;

import dev.neobridge.NeoBridge;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Arrays;
import net.neoforged.fml.ModContainer;

/**
 * O que o carregador do Kotlin for Forge faz no NeoForge: a classe do mod pode ser um object do Kotlin, e o MOD_BUS dele
 * so aceita um KotlinModContainer. O construtor desse precisa dos modulos do FML, que aqui nao existem.
 */
public final class KotlinMods {
   private static final String KFF = "thedarkcolour.kotlinforforge.neoforge.";

   private KotlinMods() {
   }

   /** O mesmo contentor (partilha o bus, as configs e as extensoes) como KotlinModContainer; ou o proprio, se o mod nao e Kotlin. */
   public static ModContainer container(ModContainer container, String modClass, ClassLoader loader) {
      try {
         if (!isKotlin(Class.forName(modClass, false, loader))) {
            return container;
         }

         Class<?> type = Class.forName(KFF + "KotlinModContainer", true, loader);
         Constructor<?> blank = sun.reflect.ReflectionFactory.getReflectionFactory().newConstructorForSerialization(type, Object.class.getDeclaredConstructor());
         ModContainer kotlin = (ModContainer)blank.newInstance();
         for (Field field : ModContainer.class.getDeclaredFields()) {
            if (!Modifier.isStatic(field.getModifiers())) {
               field.setAccessible(true);
               field.set(kotlin, field.get(container));
            }
         }

         // shortcut: so o KotlinModContainer do NeoForge; juntar o do pacote sem "neoforge" quando houver mods Forge em Kotlin na 1.21.4
         set(type, kotlin, "eventBus", container.getEventBus());
         set(type, kotlin, "context", Class.forName(KFF + "KotlinModLoadingContext", true, loader).getConstructor(type).newInstance(kotlin));
         return kotlin;
      } catch (ReflectiveOperationException | LinkageError e) {
         // sem o Kotlin for Forge o mod falha ao construir, e e essa mensagem que diz o que falta
         NeoBridge.LOG.debug("{}: sem contentor Kotlin", container.getModId(), e);
         return container;
      }
   }

   /** A instancia de um object do Kotlin, ou null se a classe se constroi como as outras. */
   public static Object objectOf(Class<?> cls) throws ReflectiveOperationException {
      if (!isKotlin(cls) || cls.getConstructors().length > 0) {
         return null;
      }

      for (Field field : cls.getDeclaredFields()) {
         if (field.getName().equals("INSTANCE") && field.getType() == cls && Modifier.isStatic(field.getModifiers())) {
            field.setAccessible(true);
            return field.get(null);
         }
      }

      return null;
   }

   private static boolean isKotlin(Class<?> cls) {
      return Arrays.stream(cls.getAnnotations()).anyMatch(a -> a.annotationType().getName().equals("kotlin.Metadata"));
   }

   private static void set(Class<?> type, Object target, String name, Object value) throws ReflectiveOperationException {
      Field field = type.getDeclaredField(name);
      field.setAccessible(true);
      field.set(target, value);
   }
}
