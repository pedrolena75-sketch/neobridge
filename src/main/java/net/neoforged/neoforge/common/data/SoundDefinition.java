package net.neoforged.neoforge.common.data;

public final class SoundDefinition {
   private java.util.List<net.neoforged.neoforge.common.data.SoundDefinition.Sound> sounds;
   private boolean replace;
   private java.lang.String subtitle;
   private SoundDefinition() {
      this.sounds = null;
   }
   public static net.neoforged.neoforge.common.data.SoundDefinition definition() {
      return null;
   }
   public net.neoforged.neoforge.common.data.SoundDefinition replace(boolean p0) {
      return null;
   }
   public net.neoforged.neoforge.common.data.SoundDefinition subtitle(java.lang.String p0) {
      return null;
   }
   public net.neoforged.neoforge.common.data.SoundDefinition with(net.neoforged.neoforge.common.data.SoundDefinition.Sound p0) {
      return null;
   }
   public net.neoforged.neoforge.common.data.SoundDefinition with(net.neoforged.neoforge.common.data.SoundDefinition.Sound... p0) {
      return null;
   }
   java.util.List<net.neoforged.neoforge.common.data.SoundDefinition.Sound> soundList() {
      return null;
   }
   com.google.gson.JsonObject serialize() {
      return null;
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
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound volume(double p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound volume(float p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound pitch(double p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound pitch(float p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound weight(int p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound stream() {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound stream(boolean p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound attenuationDistance(int p0) {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound preload() {
         return null;
      }
      public net.neoforged.neoforge.common.data.SoundDefinition.Sound preload(boolean p0) {
         return null;
      }
      net.minecraft.resources.ResourceLocation name() {
         return null;
      }
      net.neoforged.neoforge.common.data.SoundDefinition.SoundType type() {
         return null;
      }
      com.google.gson.JsonElement serialize() {
         return null;
      }
      private boolean canBeInShortForm() {
         return false;
      }
      private java.lang.String stripMcPrefix(net.minecraft.resources.ResourceLocation p0) {
         return null;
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
