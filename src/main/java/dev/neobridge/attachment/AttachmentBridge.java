package dev.neobridge.attachment;

import dev.neobridge.NeoBridge;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry.Builder;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public final class AttachmentBridge {
   private static final Map<AttachmentType<?>, net.fabricmc.fabric.api.attachment.v1.AttachmentType<?>> FABRIC_TYPES = new ConcurrentHashMap<>();

   private AttachmentBridge() {
   }

   public static void registerAll() {
      for (AttachmentType<?> type : NeoForgeRegistries.ATTACHMENT_TYPES) {
         fabric(type);
      }
   }

   static <T> net.fabricmc.fabric.api.attachment.v1.AttachmentType<T> fabric(AttachmentType<T> type) {
      return (net.fabricmc.fabric.api.attachment.v1.AttachmentType<T>)FABRIC_TYPES.computeIfAbsent(type, t -> {
         ResourceLocation id = NeoForgeRegistries.ATTACHMENT_TYPES.getKey(t);
         if (id == null) {
            throw new IllegalStateException("AttachmentType usado sem estar registrado em NeoForgeRegistries.Keys.ATTACHMENT_TYPES");
         } else {
            Builder<T> builder = AttachmentRegistry.builder();
            if (type.neobridge$codec() != null) {
               builder.persistent(type.neobridge$codec());
            }

            if (type.neobridge$copyOnDeath()) {
               builder.copyOnDeath();
            }

            NeoBridge.LOG.debug("Attachment {} traduzido para o Fabric", id);
            return builder.buildAndRegister(id);
         }
      });
   }

   private static AttachmentTarget target(Object holder) {
      if (holder instanceof AttachmentTarget t) {
         return t;
      } else {
         throw new UnsupportedOperationException(
            "Data attachments em "
               + holder.getClass().getSimpleName()
               + " nao sao suportados pelo NeoBridge (no Fabric so existem no lado do servidor para Level)"
         );
      }
   }

   public static boolean hasAttachments(Object holder) {
      if (holder instanceof AttachmentTarget t) {
         for (net.fabricmc.fabric.api.attachment.v1.AttachmentType<?> type : FABRIC_TYPES.values()) {
            if (t.hasAttached(type)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static boolean hasData(Object holder, AttachmentType<?> type) {
      return holder instanceof AttachmentTarget t && t.hasAttached(fabric(type));
   }

   public static <T> T getData(Object holder, AttachmentType<T> type) {
      return (T)target(holder).getAttachedOrCreate(fabric(type), () -> type.neobridge$createDefault((IAttachmentHolder)holder));
   }

   public static <T> T setData(Object holder, AttachmentType<T> type, T data) {
      return (T)target(holder).setAttached(fabric(type), data);
   }

   public static <T> T removeData(Object holder, AttachmentType<T> type) {
      return (T)target(holder).removeAttached(fabric(type));
   }
}
