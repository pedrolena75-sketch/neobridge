package net.neoforged.neoforge.event.entity.player;

public abstract class AdvancementEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.advancements.AdvancementHolder advancement;
   public AdvancementEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.advancements.AdvancementHolder p1) {
      super((net.minecraft.world.entity.player.Player)null);
      this.advancement = p1;
   }
   public net.minecraft.advancements.AdvancementHolder getAdvancement() {
      return this.advancement;
   }

   public static class AdvancementEarnEvent extends net.neoforged.neoforge.event.entity.player.AdvancementEvent {
      public AdvancementEarnEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.advancements.AdvancementHolder p1) {
         super((net.minecraft.world.entity.player.Player)null, (net.minecraft.advancements.AdvancementHolder)null);
      }
   }

   public static class AdvancementProgressEvent extends net.neoforged.neoforge.event.entity.player.AdvancementEvent {
      private net.minecraft.advancements.AdvancementProgress advancementProgress;
      private java.lang.String criterionName;
      private net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent.ProgressType progressType;
      public AdvancementProgressEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.advancements.AdvancementHolder p1, net.minecraft.advancements.AdvancementProgress p2, java.lang.String p3, net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent.ProgressType p4) {
         super((net.minecraft.world.entity.player.Player)null, (net.minecraft.advancements.AdvancementHolder)null);
         this.advancementProgress = p2;
         this.criterionName = p3;
         this.progressType = p4;
      }
      public net.minecraft.advancements.AdvancementProgress getAdvancementProgress() {
         return this.advancementProgress;
      }
      public java.lang.String getCriterionName() {
         return this.criterionName;
      }
      public net.neoforged.neoforge.event.entity.player.AdvancementEvent.AdvancementProgressEvent.ProgressType getProgressType() {
         return this.progressType;
      }

      public enum ProgressType {
         GRANT, REVOKE;
         private ProgressType() {
         }
      }
   }
}
