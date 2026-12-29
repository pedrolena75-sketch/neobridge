package dev.neobridge.mixin;

import dev.neobridge.attachment.AttachmentBridge;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({Entity.class, BlockEntity.class, ChunkAccess.class, Level.class})
public abstract class AttachmentHolderMixin implements IAttachmentHolder {
   @Override
   public boolean hasAttachments() {
      return AttachmentBridge.hasAttachments(this);
   }

   @Override
   public boolean hasData(AttachmentType<?> type) {
      return AttachmentBridge.hasData(this, type);
   }

   @Override
   public <T> T getData(AttachmentType<T> type) {
      return AttachmentBridge.getData(this, type);
   }

   @Override
   public <T> java.util.Optional<T> getExistingData(AttachmentType<T> type) {
      return this.hasData(type) ? java.util.Optional.of(this.getData(type)) : java.util.Optional.empty();
   }

   @Override
   public <T> T setData(AttachmentType<T> type, T data) {
      return AttachmentBridge.setData(this, type, data);
   }

   @Override
   public <T> T removeData(AttachmentType<T> type) {
      return AttachmentBridge.removeData(this, type);
   }
}
