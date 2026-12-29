package dev.neobridge.ext;

import java.util.function.ToIntFunction;
import net.minecraft.world.level.Level;

/** O menu da mo com o xp que um mod lhe tenha dado (GrindstoneEvent). */
public interface GrindstoneExt {
   /** Entrega o xp e limpa a entrada pelo evento; false se nenhum mod se interessa e o jogo deve seguir como sempre. */
   boolean neobridge$take(ToIntFunction<Level> vanillaXp);
}
