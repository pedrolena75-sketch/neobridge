package net.neoforged.neoforge.client.event;

public class SelectMusicEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.sounds.Music music;
   private net.minecraft.sounds.Music originalMusic;
   private net.minecraft.client.resources.sounds.SoundInstance playingMusic;
   public SelectMusicEvent(net.minecraft.sounds.Music p0, net.minecraft.client.resources.sounds.SoundInstance p1) {
      this.originalMusic = p0;
      this.playingMusic = p1;
      this.music = p0;
   }
   public net.minecraft.sounds.Music getOriginalMusic() {
      return this.originalMusic;
   }
   public net.minecraft.client.resources.sounds.SoundInstance getPlayingMusic() {
      return this.playingMusic;
   }
   public net.minecraft.sounds.Music getMusic() {
      return this.music;
   }
   public void setMusic(net.minecraft.sounds.Music p0) {
      this.music = p0;
   }
   public void overrideMusic(net.minecraft.sounds.Music p0) {
      this.music = p0;
      this.setCanceled(true);
   }
}
