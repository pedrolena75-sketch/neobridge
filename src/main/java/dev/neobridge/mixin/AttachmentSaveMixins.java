package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.attachment.AttachmentBridge;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.impl.attachment.AttachmentSerializingImpl;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.EndTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** O que a Fabric faz com os attachments e o NeoForge faz de outra maneira: nao gravar alguns, e copiar em vez de partilhar. */
public final class AttachmentSaveMixins {
   private AttachmentSaveMixins() {
   }

   @Mixin(value = AttachmentSerializingImpl.class, remap = false)
   public abstract static class Save {
      @WrapOperation(
         method = "serializeAttachmentData",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/nbt/CompoundTag;put(Ljava/lang/String;Lnet/minecraft/nbt/Tag;)Lnet/minecraft/nbt/Tag;", remap = true)
      )
      private static Tag neobridge$leaveOut(CompoundTag root, String key, Tag all, Operation<Tag> original) {
         CompoundTag tag = (CompoundTag)all;
         tag.getAllKeys().removeIf(id -> tag.get(id) == EndTag.INSTANCE);
         return original.call(root, key, all);
      }
   }

   @Mixin(value = AttachmentTargetImpl.class, remap = false)
   public interface Copy {
      @WrapOperation(
         method = "transfer",
         at = @At(value = "INVOKE", target = "Lnet/fabricmc/fabric/api/attachment/v1/AttachmentTarget;setAttached(Lnet/fabricmc/fabric/api/attachment/v1/AttachmentType;Ljava/lang/Object;)Ljava/lang/Object;")
      )
      private static Object neobridge$copy(AttachmentTarget to, AttachmentType<?> type, Object value, Operation<Object> original) {
         Object copy = AttachmentBridge.copy(type, value, to);
         return copy == null ? null : original.call(to, type, copy);
      }
   }
}
