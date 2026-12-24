package net.neoforged.neoforge.gametest;

public class GameTestHooks {
   private static boolean registeredGametests;
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static final org.objectweb.asm.Type GAME_TEST_HOLDER = null;
   public GameTestHooks() {
   }
   public static boolean isGametestEnabled() {
      return false;
   }
   public static boolean isGametestServer() {
      return false;
   }
   public static void registerGametests() {
   }
   private static java.util.Set<java.lang.String> getEnabledNamespaces() {
      return null;
   }
   private static void addGameTestMethods(net.neoforged.neoforgespi.language.ModFileScanData.AnnotationData p0, java.util.Set<java.lang.reflect.Method> p1) {
   }
   public static java.lang.String getTemplateNamespace(java.lang.reflect.Method p0) {
      return null;
   }
   public static boolean prefixGameTestTemplate(java.lang.reflect.Method p0) {
      return false;
   }
}
