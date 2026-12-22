package net.neoforged.neoforge.common.world;

/**
 * Alteracao a uma estrutura vinda de um datapack.
 *
 * <p>O tipo existe para os mods que o declaram (o Mekanism abre-lhe um registo) poderem carregar. O NeoBridge nao
 * chega a aplicar estas alteracoes: nao ha registo de serializadores nem o passo que as corre ao gerar o mundo. Quem
 * so o nomeia fica servido; quem contasse que elas mexessem nas estruturas nao fica.
 */
public interface StructureModifier {
   enum Phase {
      BEFORE_EVERYTHING,
      ADD,
      REMOVE,
      MODIFY,
      AFTER_EVERYTHING;
   }
}
