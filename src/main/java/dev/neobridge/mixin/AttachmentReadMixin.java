package dev.neobridge.mixin;

import dev.neobridge.attachment.NbtSerializableCodec;
import dev.neobridge.attachment.NeoForgeWorldData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.neoforge.attachment.IAttachmentHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Diz ao NbtSerializableCodec de quem sao os attachments que o Fabric esta a ler do save. O codec do Fabric nao recebe o
 * dono, mas o NeoForge passa-o ao construtor e ao serializer do mod.
 *
 * <p>Os alvos sao as quatro classes onde o AttachmentTargetsMixin da Fabric poe mesmo este metodo. Na interface
 * AttachmentTargetImpl ele existe, mas o corpo e so {@code throw new UnsupportedOperationException("Implemented via
 * mixin")} e nunca corre: um mixin nela nao servia de nada. A prioridade tem de ficar acima da da Fabric (1000) para o
 * metodo ja la estar quando estes injectors entram.
 *
 * <p>Isto entra em codigo da Fabric API, por isso os injectors levam require = 0: se um dia o metodo mudar de nome,
 * volta-se a entregar null (o que acontecia antes desta correcao) em vez de o jogo parar a arrancar. Em troca, se nao
 * aplicar nao ha erro nenhum a dizer-nos, so o dono a chegar null outra vez.
 *
 * <p>shortcut: um dono de cada vez por fio, que chega porque a leitura nao e reentrante; se rebentar a meio, o dono
 * velho fica la mas o HEAD da leitura seguinte poe o certo antes de qualquer codec correr.
 */
@Mixin(value = {BlockEntity.class, Entity.class, Level.class, ChunkAccess.class}, priority = 1500)
public abstract class AttachmentReadMixin {
   @ModifyVariable(method = "fabric_readAttachmentsFromNbt", at = @At("HEAD"), argsOnly = true, remap = false)
   private CompoundTag neobridge$fromNeoForge(CompoundTag tag) {
      return NeoForgeWorldData.translate(tag);
   }

   @Inject(method = "fabric_readAttachmentsFromNbt", at = @At("HEAD"), require = 0, remap = false)
   private void neobridge$holderIn(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
      NbtSerializableCodec.reading(this instanceof IAttachmentHolder holder ? holder : null);
   }

   @Inject(method = "fabric_readAttachmentsFromNbt", at = @At("RETURN"), require = 0, remap = false)
   private void neobridge$holderOut(CompoundTag tag, HolderLookup.Provider registries, CallbackInfo ci) {
      NbtSerializableCodec.reading(null);
   }
}
