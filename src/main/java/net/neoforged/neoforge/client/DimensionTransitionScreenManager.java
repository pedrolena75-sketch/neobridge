package net.neoforged.neoforge.client;

import com.mojang.datafixers.util.Pair;
import dev.neobridge.NeoModManager;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.RegisterDimensionTransitionScreenEvent;

/** O ecra que um mod quer mostrar ao mudar de dimensao: primeiro o do par, depois o da chegada, depois o da saida. */
public class DimensionTransitionScreenManager {
   private static final Map<Pair<ResourceKey<Level>, ResourceKey<Level>>, ReceivingLevelScreenFactory> PAIRS = new HashMap<>();
   private static final Map<ResourceKey<Level>, ReceivingLevelScreenFactory> INCOMING = new HashMap<>();
   private static final Map<ResourceKey<Level>, ReceivingLevelScreenFactory> OUTGOING = new HashMap<>();

   public static void neobridge$init() {
      NeoModManager.postToAll(c -> new RegisterDimensionTransitionScreenEvent(PAIRS, INCOMING, OUTGOING), "registrar ecras de mudanca de dimensao");
   }

   /** null se nenhum mod pediu um ecra proprio. */
   public static ReceivingLevelScreenFactory neobridge$find(ResourceKey<Level> to, ResourceKey<Level> from) {
      ReceivingLevelScreenFactory factory = PAIRS.get(Pair.of(to, from));
      if (factory == null) {
         factory = INCOMING.get(to);
      }

      return factory == null ? OUTGOING.get(from) : factory;
   }

   public static ReceivingLevelScreenFactory getScreenFromLevel(Level to, Level from) {
      return getScreen(to == null ? null : to.dimension(), from == null ? null : from.dimension());
   }

   public static ReceivingLevelScreenFactory getScreen(ResourceKey<Level> to, ResourceKey<Level> from) {
      ReceivingLevelScreenFactory factory = neobridge$find(to, from);
      return factory == null ? ReceivingLevelScreen::new : factory;
   }

   public interface ReceivingLevelScreenFactory {
      ReceivingLevelScreen create(BooleanSupplier levelReceived, ReceivingLevelScreen.Reason reason);
   }
}
