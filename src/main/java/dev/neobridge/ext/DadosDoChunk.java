package dev.neobridge.ext;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;

/**
 * O 1.21.4 trocou o ChunkSerializer (dois metodos estaticos que recebiam tudo) pelo SerializableChunkData, um
 * record onde o read() e o write() sao de INSTANCIA e ja nao recebem a tag nem o chunk: esses entram pelo
 * parse(..., CompoundTag) e pelo copyOf(ServerLevel, ChunkAccess).
 *
 * <p>Os eventos do NeoForge precisam da tag, do nivel e do chunk, por isso guardam-se na propria instancia quando
 * ela nasce, e leem-se no read/write (ChunkEventsMixins.Data). Esta fora do pacote dos mixins porque o Mixin nao deixa
 * o codigo do jogo referir classes de la.
 */
public interface DadosDoChunk {
   void neobridge$guarda(CompoundTag tag, ServerLevel level, ChunkAccess chunk);

   CompoundTag neobridge$tag();

   ServerLevel neobridge$level();

   ChunkAccess neobridge$chunk();
}
