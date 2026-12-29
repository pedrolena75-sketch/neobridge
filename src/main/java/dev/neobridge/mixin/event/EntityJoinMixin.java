package dev.neobridge.mixin.event;

import dev.neobridge.event.BridgeEventBus;
import java.util.stream.Stream;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IItemExtension;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * O EntityJoinLevelEvent tem de ser postado antes de a entidade entrar no mundo, senao cancelar nao faz nada: o
 * ServerEntityEvents.ENTITY_LOAD do Fabric so avisa depois de ela ja la estar, e devolve void. E e aqui que se sabe
 * se a entidade vinha do disco ou se e nova, que antes ia sempre a false.
 *
 * <p>shortcut: os jogadores entram por addPlayer, que nao passa por nenhum destes metodos, e por isso continuam a ser
 * anunciados pelo ENTITY_LOAD do Fabric, sem poderem ser cancelados. Se algum mod precisar de recusar a entrada de um
 * jogador, falta cobrir esse caminho.
 */
@Mixin(ServerLevel.class)
public abstract class EntityJoinMixin {
   private static BridgeEventBus neobridge$bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   /** True se algum listener recusou a entrada desta entidade. */
   private static boolean neobridge$refused(Entity entity, ServerLevel level, boolean fromDisk) {
      return neobridge$replaced(entity, level) || neobridge$cancelled(entity, level, fromDisk);
   }

   /** hasCustomEntity: o item largado no chao e uma entidade do mod em vez da do jogo. */
   private static boolean neobridge$replaced(Entity entity, ServerLevel level) {
      if (entity.getClass() != ItemEntity.class) {
         return false;
      }

      ItemStack stack = ((ItemEntity)entity).getItem();
      IItemExtension item = (IItemExtension)stack.getItem();
      Entity custom = item.hasCustomEntity(stack) ? item.createEntity(level, entity, stack) : null;
      if (custom == null) {
         return false;
      }

      entity.discard();
      level.getServer().schedule(new TickTask(0, () -> level.addFreshEntity(custom)));
      return true;
   }

   private static boolean neobridge$cancelled(Entity entity, ServerLevel level, boolean fromDisk) {
      BridgeEventBus bus = neobridge$bus();
      return bus.hasListeners(EntityJoinLevelEvent.class) && bus.post(new EntityJoinLevelEvent(entity, level, fromDisk)).isCanceled();
   }

   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private void neobridge$joining(Entity entity, CallbackInfoReturnable<Boolean> cir) {
      if (neobridge$refused(entity, (ServerLevel)(Object)this, false)) {
         cir.setReturnValue(false);
      }
   }

   /** Entidades guardadas no chunk: mesmo evento com loadedFromDisk a true, e as recusadas ficam de fora do stream. */
   @ModifyVariable(method = "addLegacyChunkEntities", at = @At("HEAD"), argsOnly = true)
   private Stream<Entity> neobridge$fromDisk(Stream<Entity> entities) {
      return this.neobridge$filter(entities, true);
   }

   /** Entidades criadas pela geracao do mundo: nunca estiveram em disco, por isso vao com a flag a false. */
   @ModifyVariable(method = "addWorldGenChunkEntities", at = @At("HEAD"), argsOnly = true)
   private Stream<Entity> neobridge$fromWorldGen(Stream<Entity> entities) {
      return this.neobridge$filter(entities, false);
   }

   private Stream<Entity> neobridge$filter(Stream<Entity> entities, boolean fromDisk) {
      ServerLevel level = (ServerLevel)(Object)this;
      return entities.filter(entity -> !neobridge$refused(entity, level, fromDisk));
   }
}
