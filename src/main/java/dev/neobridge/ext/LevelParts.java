package dev.neobridge.ext;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import net.neoforged.neoforge.entity.PartEntity;

/** As partes das entidades compostas (cabeca, asas...) que estao neste mundo, pelo id de rede. */
public interface LevelParts {
   Int2ObjectMap<PartEntity<?>> neobridge$parts();
}
