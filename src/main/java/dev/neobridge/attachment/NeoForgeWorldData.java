package dev.neobridge.attachment;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.fabric.impl.attachment.AttachmentTargetImpl;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.attachment.AttachmentHolder;

/**
 * Mundos vindos do NeoForge ou do Forge: os dados que os mods penduram em criaturas, blocos, chunks e mundos estao la com
 * outros nomes. So se leem; ao gravar ficam com os nomes do Fabric, que mandam sempre que existam os dois.
 */
public final class NeoForgeWorldData {
   private static final String FABRIC = "fabric:attachments";
   private static final String PERSISTENT = "neobridge:persistent_data";

   private NeoForgeWorldData() {
   }

   /** O mesmo tag se nao houver nada do NeoForge; senao uma copia com os dados tambem debaixo do nome do Fabric. */
   public static CompoundTag translate(CompoundTag tag) {
      CompoundTag found = new CompoundTag();
      for (String key : new String[]{"ForgeData", "NeoForgeData"}) {
         if (tag.contains(key, Tag.TAG_COMPOUND)) {
            found.put(PERSISTENT, tag.getCompound(key));
         }
      }

      putAll(found, tag.getCompound(AttachmentHolder.ATTACHMENTS_NBT_KEY));
      if (found.isEmpty()) {
         return tag;
      }

      putAll(found, tag.getCompound(FABRIC));
      CompoundTag copy = tag.copy();
      copy.put(FABRIC, found);
      return copy;
   }

   /** Nao e o merge, que misturava por dentro os dados velhos com os novos. */
   private static void putAll(CompoundTag to, CompoundTag from) {
      for (String key : from.getAllKeys()) {
         to.put(key, from.get(key));
      }
   }

   /** Os dados do proprio mundo estao num ficheiro a parte. */
   public static void readLevel(ServerLevel level, Path dimension) {
      Path neo = dimension.resolve("data/neoforge_data_attachments.dat");
      // shortcut: so a primeira vez; voltar ao NeoForge e outra vez para aqui nao traz o que la mudou nos dados do mundo
      if (!Files.exists(neo) || Files.exists(dimension.resolve("data/fabric_attachments.dat"))) {
         return;
      }

      try {
         CompoundTag tag = new CompoundTag();
         tag.put(AttachmentHolder.ATTACHMENTS_NBT_KEY, NbtIo.readCompressed(neo, NbtAccounter.unlimitedHeap()).getCompound("data"));
         ((AttachmentTargetImpl)level).fabric_readAttachmentsFromNbt(tag, level.registryAccess());
      } catch (IOException | RuntimeException e) {
         NeoBridge.LOG.error("Dados do NeoForge do mundo {} nao lidos", level.dimension().location(), e);
      }
   }
}
