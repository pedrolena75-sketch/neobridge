package dev.neobridge.ext;

/** Enquanto esta ligado, as criaturas que saem de um convertTo ficam por juntar ao mundo (MobSplitEvent). */
public interface HoldSpawn {
   void neobridge$holdSpawn(boolean hold);
}
