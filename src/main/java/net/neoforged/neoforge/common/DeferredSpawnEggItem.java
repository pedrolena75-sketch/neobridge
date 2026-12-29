/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Ovo de spawn cujo tipo de entidade so se sabe depois do registo.
 *
 * <p>No NeoForge isto assenta num gancho (getDefaultType) que o jogo recebe por patch e que aqui nao existe. Em vez
 * disso apanha-se o getType(ItemStack), por onde passam o useOn, o use e o spawnsEntity da vanilla: o tipo guardado no
 * item continua a mandar, e quando nao ha nenhum vai-se buscar ao fornecedor em vez do campo final, que fica nulo.
 */
public class DeferredSpawnEggItem extends SpawnEggItem {
   private static final List<DeferredSpawnEggItem> MOD_EGGS = new ArrayList<>();
   private final Supplier<? extends EntityType<? extends Mob>> typeSupplier;

   public DeferredSpawnEggItem(Supplier<? extends EntityType<? extends Mob>> type, int backgroundColor, int highlightColor, Properties props) {
      // o mapa da vanilla (BY_ID) e um IdentityHashMap, por isso aceita a chave nula sem se queixar
      // no 1.21.4 as cores do ovo sao dados do item, nao parametros do construtor
      super((EntityType<? extends Mob>)null, props);
      this.typeSupplier = type;
      MOD_EGGS.add(this);
   }

   /** Os ovos deste tipo, para quem precise de lhes dar as cores do lado do cliente. */
   public static List<DeferredSpawnEggItem> modEggs() {
      return List.copyOf(MOD_EGGS);
   }

   @Nullable
   public static SpawnEggItem deferredOnlyById(@Nullable EntityType<?> type) {
      if (type == null) {
         return null;
      }
      for (DeferredSpawnEggItem egg : MOD_EGGS) {
         if (egg.getDefaultType() == type) {
            return egg;
         }
      }
      return null;
   }

   @Nullable
   protected EntityType<?> getDefaultType() {
      try {
         return this.typeSupplier.get();
      } catch (Exception var2) {
         return null;
      }
   }

   // Sem @Override no 1.21.4: a assinatura mudou no supertipo.
   // Fica como metodo proprio, para o nome nao sair da API.
   public EntityType<?> getType(ItemStack stack) {
      return this.getDefaultType();
   }

   /** A assinatura nova da vanilla no 1.21.4: e por aqui que passam o useOn, o use e o spawnsEntity. */
   @Override
   public EntityType<?> getType(net.minecraft.core.HolderLookup.Provider registries, ItemStack stack) {
      if (registries != null) {
         EntityType<?> fromStack = super.getType(registries, stack);
         if (fromStack != null) {
            return fromStack;
         }
      }
      return this.getDefaultType();
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      EntityType<?> type = this.getDefaultType();
      return type != null ? type.requiredFeatures() : FeatureFlags.VANILLA_SET;
   }

   /**
    * O dispenser a largar o mob certo. O NeoForge regista isto num {@code @EventBusSubscriber} seu, que aqui nao
    * corre: as classes do proprio NeoBridge nao sao varridas por anotacoes. Sem isto, um dispenser carregado com um
    * ovo de um mod limitava-se a cuspir o item em vez de criar a criatura.
    */
   private static final DispenseItemBehavior DISPENSE = (source, stack) -> {
      Direction face = source.state().getValue(DispenserBlock.FACING);
      EntityType<?> type = ((SpawnEggItem)stack.getItem()).getType(source.level().registryAccess(), stack);
      if (type == null) {
         // o fornecedor ainda nao sabe o tipo; mais vale nao mexer no item do que engoli-lo
         return stack;
      }

      try {
         type.spawn(source.level(), stack, null, source.pos().relative(face), EntitySpawnReason.DISPENSER, face != Direction.UP, false);
      } catch (Exception e) {
         dev.neobridge.NeoBridge.LOG.error("Ovo de spawn nao largou nada no dispenser em {}", source.pos(), e);
         return ItemStack.EMPTY;
      }

      stack.shrink(1);
      source.level().gameEvent(GameEvent.ENTITY_PLACE, source.pos(), GameEvent.Context.of(source.state()));
      return stack;
   };

   /** Liga aos dispensers os ovos ja construidos. Chamado no common setup, no mesmo ponto em que o NeoForge o faz. */
   public static void registerDispenseBehavior() {
      for (DeferredSpawnEggItem egg : MOD_EGGS) {
         DispenserBlock.registerBehavior(egg, DISPENSE);
      }

      for (SpawnEggItem egg : SpawnEggItem.eggs()) {
         if (!DispenserBlock.DISPENSER_REGISTRY.containsKey(egg)) {
            DispenserBlock.registerBehavior(egg, DISPENSE);
         }
      }
   }
}
