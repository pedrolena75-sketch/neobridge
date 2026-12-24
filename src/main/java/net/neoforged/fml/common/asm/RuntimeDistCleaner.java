package net.neoforged.fml.common.asm;

/**
 * Ponte: o FML usa isto para limpar do bytecode o que e so de um lado (cliente/servidor). No NeoBridge esse
 * trabalho e do JarPatcher e do proprio Fabric.
 */
public final class RuntimeDistCleaner {
   private RuntimeDistCleaner() {}
}
