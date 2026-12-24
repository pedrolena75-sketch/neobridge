package net.neoforged.neoforge.common.data;

public final class SoundDefinition {
   private java.util.List<net.neoforged.neoforge.common.data.SoundDefinition.Sound> sounds;
   private boolean replace;
   private java.lang.String subtitle;
   private SoundDefinition() {
      this.sounds = null;
   }
   public static net.neoforged.neoforge.common.data.SoundDefinition definition() {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, null, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "definition");
   }
   public net.neoforged.neoforge.common.data.SoundDefinition replace(boolean p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "replace");
   }
   public net.neoforged.neoforge.common.data.SoundDefinition subtitle(java.lang.String p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "subtitle");
   }
   public net.neoforged.neoforge.common.data.SoundDefinition with(net.neoforged.neoforge.common.data.SoundDefinition.Sound p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "with");
   }
   public net.neoforged.neoforge.common.data.SoundDefinition with(net.neoforged.neoforge.common.data.SoundDefinition.Sound... p0) {
      return (net.neoforged.neoforge.common.data.SoundDefinition)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "with");
   }
   java.util.List<net.neoforged.neoforge.common.data.SoundDefinition.Sound> soundList() {
      return (java.util.List<net.neoforged.neoforge.common.data.SoundDefinition.Sound>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "soundList");
   }
   com.google.gson.JsonObject serialize() {
      return (com.google.gson.JsonObject)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonObject.class, this, SoundDefinition.class, "net/neoforged/neoforge/common/data/SoundDefinition", "serialize");
   }

   public final static class Sound {
      private static final net.neoforged.neoforge.common.data.SoundDefinition.SoundType DEFAULT_TYPE = null;
      private static final float DEFAULT_VOLUME = 0.0F;
      private static final float DEFAULT_PITCH = 0.0F;
      private static final int DEFAULT_WEIGHT = 0;
      private static final boolean DEFAULT_STREAM = false;
      private static final int DEFAULT_ATTENUATION_DISTANCE = 0;
      private static final boolean DEFAULT_PRELOAD = false;
      private net.minecraft.resources.ResourceLocation name;
      private net.neoforged.neoforge.common.data.SoundDefinition.SoundType type;
      private float volume;
      private float pitch;
      private int weight;
      private boolean stream;
      private int attenuationDistance;
      private boolean preload;
      private Sound(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.common.data.SoundDefinition.SoundType p1) {
         this.name = p0;
         this.type = p1;
      }
      public static net.neoforged.neoforge.common.data.SoundDefinition.Sound sound(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.common.data.SoundDefinition.SoundType p1) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, null, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "sound");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound volume(double p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "volume");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound volume(float p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "volume");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound pitch(double p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "pitch");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound pitch(float p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "pitch");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound weight(int p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "weight");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound stream() {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "stream");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound stream(boolean p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "stream");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound attenuationDistance(int p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "attenuationDistance");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound preload() {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "preload");
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound preload(boolean p0) {
         return (net.neoforged.neoforge.common.data.SoundDefinition.Sound)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.Sound.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "preload");
      }
      net.minecraft.resources.ResourceLocation name() {
         return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "name");
      }
      net.neoforged.neoforge.common.data.SoundDefinition.SoundType type() {
         return (net.neoforged.neoforge.common.data.SoundDefinition.SoundType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.data.SoundDefinition.SoundType.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "type");
      }
      com.google.gson.JsonElement serialize() {
         return (com.google.gson.JsonElement)dev.neobridge.runtime.LateLink.stub(com.google.gson.JsonElement.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "serialize");
      }
      private boolean canBeInShortForm() {
         return false;
      }
      private java.lang.String stripMcPrefix(net.minecraft.resources.ResourceLocation p0) {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, SoundDefinition.Sound.class, "net/neoforged/neoforge/common/data/SoundDefinition$Sound", "stripMcPrefix");
      }
   }

   public enum SoundType {
      SOUND((java.lang.String)null), EVENT((java.lang.String)null);
      private java.lang.String jsonString;
      private SoundType(java.lang.String p0) {
         this.jsonString = p0;
      }
   }
}
