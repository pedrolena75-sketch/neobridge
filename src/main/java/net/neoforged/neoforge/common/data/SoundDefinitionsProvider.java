package net.neoforged.neoforge.common.data;

public abstract class SoundDefinitionsProvider implements net.minecraft.data.DataProvider {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private net.minecraft.data.PackOutput output;
   private java.lang.String modId;
   private net.neoforged.neoforge.common.data.ExistingFileHelper helper;
   private java.util.Map<java.lang.String, net.neoforged.neoforge.common.data.SoundDefinition> sounds;
   protected SoundDefinitionsProvider(net.minecraft.data.PackOutput p0, java.lang.String p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      this.output = p0;
      this.modId = p1;
      this.helper = p2;
      this.sounds = null;
   }
   public abstract void registerSounds();
   public java.util.concurrent.CompletableFuture<?> run(net.minecraft.data.CachedOutput p0) {
      return (java.util.concurrent.CompletableFuture<?>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "run");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "getName");
   }
   protected static net.neoforged.neoforge.common.data.SoundDefinition definition() {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, null, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "definition");
   }
   protected static net.neoforged.neoforge.common.data.SoundDefinition.Sound sound(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.common.data.SoundDefinition.SoundType p1) {
      return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, null, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "sound");
   }
   protected static net.neoforged.neoforge.common.data.SoundDefinition.Sound sound(net.minecraft.resources.ResourceLocation p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, null, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "sound");
   }
   protected static net.neoforged.neoforge.common.data.SoundDefinition.Sound sound(java.lang.String p0, net.neoforged.neoforge.common.data.SoundDefinition.SoundType p1) {
      return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, null, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "sound");
   }
   protected static net.neoforged.neoforge.common.data.SoundDefinition.Sound sound(java.lang.String p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, null, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "sound");
   }
   protected void add(java.util.function.Supplier<net.minecraft.sounds.SoundEvent> p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
   }
   protected void add(net.minecraft.sounds.SoundEvent p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
   }
   protected void add(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
   }
   protected void add(java.lang.String p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
   }
   private void addSounds(java.lang.String p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
   }
   private void validate() {
   }
   private boolean validate(java.lang.String p0, net.neoforged.neoforge.common.data.SoundDefinition p1) {
      return false;
   }
   private boolean validate(java.lang.String p0, net.neoforged.neoforge.common.data.SoundDefinition.Sound p1) {
      return false;
   }
   private boolean validateSound(java.lang.String p0, net.minecraft.resources.ResourceLocation p1) {
      return false;
   }
   private boolean validateEvent(java.lang.String p0, net.minecraft.resources.ResourceLocation p1) {
      return false;
   }
   private java.util.concurrent.CompletableFuture<?> save(net.minecraft.data.CachedOutput p0, java.nio.file.Path p1) {
      return (java.util.concurrent.CompletableFuture<?>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "save");
   }
   private com.google.gson.JsonObject mapToJson(java.util.Map<java.lang.String, net.neoforged.neoforge.common.data.SoundDefinition> p0) {
      return (com.google.gson.JsonObject)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonObject.class, this, SoundDefinitionsProvider.class, "net/neoforged/neoforge/common/data/SoundDefinitionsProvider", "mapToJson");
   }
}
