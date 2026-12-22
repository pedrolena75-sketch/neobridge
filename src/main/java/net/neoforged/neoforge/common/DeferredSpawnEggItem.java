package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;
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
      super((EntityType<? extends Mob>)null, backgroundColor, highlightColor, props);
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

   @Override
   public EntityType<?> getType(ItemStack stack) {
      EntityType<?> noItem = null;
      try {
         noItem = super.getType(stack);
      } catch (Exception var4) {
         // o campo da vanilla esta nulo de proposito; se ela tropecar nele, segue-se para o fornecedor
      }
      return noItem != null ? noItem : this.getDefaultType();
   }

   @Override
   public FeatureFlagSet requiredFeatures() {
      EntityType<?> type = this.getDefaultType();
      return type != null ? type.requiredFeatures() : FeatureFlags.VANILLA_SET;
   }
}
