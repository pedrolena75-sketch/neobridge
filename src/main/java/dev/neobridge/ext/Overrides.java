package dev.neobridge.ext;

/** Se a classe de um mod redefine um metodo de uma interface de extensao: os caminhos quentes so desviam para essas. */
public final class Overrides extends ClassValue<Boolean> {
   private final Class<?> owner;
   private final String method;
   private final Class<?>[] parameters;

   public Overrides(Class<?> owner, String method, Class<?>... parameters) {
      this.owner = owner;
      this.method = method;
      this.parameters = parameters;
   }

   public boolean in(Object target) {
      return this.get(target.getClass());
   }

   @Override
   protected Boolean computeValue(Class<?> type) {
      try {
         return type.getMethod(this.method, this.parameters).getDeclaringClass() != this.owner;
      } catch (ReflectiveOperationException | LinkageError e) {
         return false;
      }
   }
}
