package net.neoforged.neoforge.common.world;

import com.mojang.serialization.MapCodec;

/** Os modificadores de bioma em JSON sao traduzidos para BiomeModifications do Fabric (ver BiomeModifierBridge). */
public interface BiomeModifier {
   MapCodec<? extends BiomeModifier> codec();
}
