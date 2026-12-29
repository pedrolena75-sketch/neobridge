package dev.neobridge.ext;

import net.minecraft.tags.TagEntry;

/** Uma entrada do "remove" de uma etiqueta: tira da etiqueta em vez de por. */
public interface RemovedTag {
   boolean neobridge$removes();

   TagEntry neobridge$asRemoval();
}
