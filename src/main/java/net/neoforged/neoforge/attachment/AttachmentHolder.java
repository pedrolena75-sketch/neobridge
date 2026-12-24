package net.neoforged.neoforge.attachment;

public abstract class AttachmentHolder implements net.neoforged.neoforge.attachment.IAttachmentHolder {
   public static final java.lang.String ATTACHMENTS_NBT_KEY = null;
   private static final boolean IN_DEV = false;
   private static final org.slf4j.Logger LOGGER = null;
   java.util.Map<net.neoforged.neoforge.attachment.AttachmentType<?>, java.lang.Object> attachments;
   public AttachmentHolder() {
   }
   private void validateAttachmentType(net.neoforged.neoforge.attachment.AttachmentType<?> p0) {
   }
   final java.util.Map<net.neoforged.neoforge.attachment.AttachmentType<?>, java.lang.Object> getAttachmentMap() {
      return (java.util.Map<net.neoforged.neoforge.attachment.AttachmentType<?>, java.lang.Object>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "getAttachmentMap");
   }
   net.neoforged.neoforge.attachment.IAttachmentHolder getExposedHolder() {
      return (net.neoforged.neoforge.attachment.IAttachmentHolder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.attachment.IAttachmentHolder.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "getExposedHolder");
   }
   public final boolean hasAttachments() {
      return false;
   }
   public final boolean hasData(net.neoforged.neoforge.attachment.AttachmentType<?> p0) {
      return false;
   }
   public final <T> T getData(net.neoforged.neoforge.attachment.AttachmentType<T> p0) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "getData");
   }
   public <T> java.util.Optional<T> getExistingData(net.neoforged.neoforge.attachment.AttachmentType<T> p0) {
      return (java.util.Optional<T>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "getExistingData");
   }
   public <T> T setData(net.neoforged.neoforge.attachment.AttachmentType<T> p0, T p1) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "setData");
   }
   public <T> T removeData(net.neoforged.neoforge.attachment.AttachmentType<T> p0) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "removeData");
   }
   public final net.minecraft.nbt.CompoundTag serializeAttachments(net.minecraft.core.HolderLookup.Provider p0) {
      return (net.minecraft.nbt.CompoundTag)dev.neobridge.runtime.LateLink.stub(net.minecraft.nbt.CompoundTag.class, this, AttachmentHolder.class, "net/neoforged/neoforge/attachment/AttachmentHolder", "serializeAttachments");
   }
   protected final void deserializeAttachments(net.minecraft.core.HolderLookup.Provider p0, net.minecraft.nbt.CompoundTag p1) {
   }

   public static class AsField extends net.neoforged.neoforge.attachment.AttachmentHolder {
      private net.neoforged.neoforge.attachment.IAttachmentHolder exposedHolder;
      public AsField(net.neoforged.neoforge.attachment.IAttachmentHolder p0) {
         this.exposedHolder = p0;
      }
      net.neoforged.neoforge.attachment.IAttachmentHolder getExposedHolder() {
         return this.exposedHolder;
      }
      public void deserializeInternal(net.minecraft.core.HolderLookup.Provider p0, net.minecraft.nbt.CompoundTag p1) {
      }
   }
}
