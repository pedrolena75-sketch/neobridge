package net.neoforged.neoforge.attachment;

import net.minecraft.core.HolderLookup.Provider;

@FunctionalInterface
public interface IAttachmentCopyHandler<T> {
   T copy(T var1, IAttachmentHolder var2, Provider var3);
}
