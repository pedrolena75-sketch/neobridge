package dev.neobridge.ext;

import net.minecraft.tags.TagEntry;

/** Uma entrada do "remove" de uma etiqueta: tira da etiqueta em vez de por. */
public interface RemovedTag {
   /** A Fabric API mais nova ja tira entradas das etiquetas ("fabric:remove") e fica com a montagem toda: ai e ela que tira. */
   boolean FABRIC_REMOVES = RemovedTag.class.getClassLoader().getResource("net/fabricmc/fabric/api/tag/v1/FabricTagFile.class") != null;

   boolean neobridge$removes();

   TagEntry neobridge$asRemoval();
}
