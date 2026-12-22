package dev.neobridge.ext;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

/** getPersistentData() do NeoForge guardado como attachment persistente do Fabric. */
public final class PersistentData {
   public static final String PLAYER_PERSISTED = "PlayerPersisted";
   private static final AttachmentType<CompoundTag> TYPE = AttachmentRegistry.<CompoundTag>builder()
      .initializer(CompoundTag::new)
      .persistent(CompoundTag.CODEC)
      .buildAndRegister(ResourceLocation.fromNamespaceAndPath("neobridge", "persistent_data"));

   private PersistentData() {
   }

   public static void init() {
   }

   public static CompoundTag of(Object holder) {
      if (holder instanceof AttachmentTarget target) {
         return target.getAttachedOrCreate(TYPE);
      }

      return new CompoundTag();
   }

   // O NeoForge so preserva a sub-tag "PlayerPersisted" quando o jogador morre ou volta do End.
   public static void copyPlayerPersisted(ServerPlayer oldPlayer, ServerPlayer newPlayer) {
      CompoundTag old = ((AttachmentTarget)oldPlayer).getAttached(TYPE);
      if (old != null && old.contains(PLAYER_PERSISTED)) {
         of(newPlayer).put(PLAYER_PERSISTED, old.getCompound(PLAYER_PERSISTED).copy());
      }
   }
}
