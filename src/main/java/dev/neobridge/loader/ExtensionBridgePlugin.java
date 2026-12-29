package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;
import org.spongepowered.asm.mixin.transformer.ClassInfo;

/**
 * Os mixins de extensao do NeoBridge poem as interfaces do NeoForge (IItemExtension...) nas classes vanilla, com
 * metodos default. Mods Fabric que imitam a API do NeoForge fazem o mesmo: o port Fabric do SophisticatedCore poe
 * SophisticatedItem no Item, com o mesmo shouldCauseReequipAnimation. Dois default com a mesma assinatura e o Java
 * para com "Conflicting default methods" na primeira chamada (o jogo crashava ao segurar certos itens).
 *
 * <p>Depois de aplicar cada um desses mixins, a classe ganha um metodo concreto por cada default da interface, que so
 * chama o default do NeoBridge. Um metodo da classe ganha sempre aos default das interfaces, por isso o conflito
 * desaparece; os overrides dos mods continuam a valer exatamente como antes.
 */
public final class ExtensionBridgePlugin implements IMixinConfigPlugin {
   private int bridges;
   private final Map<String, Map<MethodNode, Integer>> widened = new HashMap<>();

   @Override
   public void onLoad(String mixinPackage) {
   }

   @Override
   public String getRefMapperConfig() {
      return null;
   }

   @Override
   public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
      return true;
   }

   @Override
   public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
   }

   @Override
   public List<String> getMixins() {
      return null;
   }

   /**
    * Metodos privados que um access transformer alargou: o no da classe vem public, mas o ClassInfo do Mixin le a classe
    * sem o Access Widener e ve-os privados. Um @ModifyVariable noutro mod nao encontrava o metodo e o Mixin parava a
    * classe inteira (renderHitOutline do LevelRenderer, alargado pelo Mekanism: "Could not locate method metadata").
    * Enquanto os mixins correm ficam privados como o Mixin espera; no fim voltam ao acesso alargado. Corre antes de
    * todos os mixins da classe, por isso basta um mixin do NeoBridge nela (LevelRendererAccessMixin).
    */
   @Override
   public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      if (mixinClassName.endsWith(".ContextAwareListenerMixin")) {
         changeSuperclass(targetClass, Relocation.relocate("net/neoforged/neoforge/resource/ContextAwareReloadListener"));
      }

      if (this.widened.containsKey(targetClass.name)) {
         return;
      }

      EnumExtender.transform(targetClass);
      ClassInfo info = ClassInfo.forName(targetClass.name);
      Map<MethodNode, Integer> saved = new HashMap<>();
      if (info != null) {
         for (MethodNode m : targetClass.methods) {
            if ((m.access & Opcodes.ACC_PRIVATE) == 0) {
               ClassInfo.Method raw = info.findMethod(m.name, m.desc, ClassInfo.INCLUDE_ALL);
               if (raw != null && raw.isPrivate() && raw.getOwner() == info) {
                  saved.put(m, m.access);
                  m.access = m.access & ~(Opcodes.ACC_PUBLIC | Opcodes.ACC_PROTECTED) | Opcodes.ACC_PRIVATE;
               }
            }
         }
      }

      this.widened.put(targetClass.name, saved);
   }

   private static void changeSuperclass(ClassNode target, String parent) {
      for (MethodNode m : target.methods) {
         if (m.name.equals("<init>")) {
            for (org.objectweb.asm.tree.AbstractInsnNode insn : m.instructions) {
               if (insn instanceof MethodInsnNode call && call.getOpcode() == Opcodes.INVOKESPECIAL && call.name.equals("<init>") && call.owner.equals(target.superName)) {
                  call.owner = parent;
               }
            }
         }
      }

      target.superName = parent;
   }

   private void restoreWidened(ClassNode targetClass) {
      Map<MethodNode, Integer> saved = this.widened.remove(targetClass.name);
      if (saved != null) {
         saved.forEach((m, access) -> m.access = access);
      }
   }

   @Override
   public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
      this.restoreWidened(targetClass);
      if ((targetClass.access & Opcodes.ACC_INTERFACE) != 0) {
         return;
      }

      try {
         for (String itf : mixinInfo.getClassNode(ClassReader.SKIP_CODE).interfaces) {
            // no jar de producao as interfaces NeoForge do NeoBridge estao relocadas (dev/neobridge/nf/net/neoforged/...)
            if (Relocation.original(itf).startsWith(Relocation.NEOFORGE) && targetClass.interfaces.contains(itf)) {
               int added = bridge(targetClass, itf);
               if (added > 0) {
                  this.bridges += added;
                  NeoBridge.LOG.debug("{}: {} metodo(s) de {} passam a ser da propria classe", targetClassName, added, itf);
               }
            }
         }
      } catch (RuntimeException e) {
         NeoBridge.LOG.warn("Pontes de {} em {} nao criadas: {}", mixinClassName, targetClassName, e.toString());
      }
   }

   /**
    * Um metodo concreto (so delega) por cada default publico declarado na propria interface. As super-interfaces ficam
    * de fora: o ILivingEntityExtension estende o IEntityExtension, cujos metodos ja tem ponte no Entity; repeti-los no
    * LivingEntity saltaria por cima de um override concreto que o Entity tenha.
    */
   private static int bridge(ClassNode target, String itf) {
      ClassNode node = read(itf);
      if (node == null) {
         return 0;
      }

      Set<String> declared = new HashSet<>();
      target.methods.forEach(m -> declared.add(m.name + m.desc));
      int added = 0;
      for (MethodNode m : node.methods) {
         boolean isDefault = (m.access & Opcodes.ACC_PUBLIC) != 0
            && (m.access & (Opcodes.ACC_ABSTRACT | Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE | Opcodes.ACC_SYNTHETIC)) == 0
            && !m.name.startsWith("<");
         if (isDefault && declared.add(m.name + m.desc)) {
            target.methods.add(delegate(itf, m));
            added++;
         }
      }

      return added;
   }

   /** this.metodo(args) -> invokespecial Interface.metodo(args): o default do NeoBridge, escolhido explicitamente. */
   private static MethodNode delegate(String itf, MethodNode m) {
      MethodNode out = new MethodNode(Opcodes.ACC_PUBLIC, m.name, m.desc, null, m.exceptions == null ? null : m.exceptions.toArray(String[]::new));
      out.instructions.add(new VarInsnNode(Opcodes.ALOAD, 0));
      int slot = 1;
      for (Type arg : Type.getArgumentTypes(m.desc)) {
         out.instructions.add(new VarInsnNode(arg.getOpcode(Opcodes.ILOAD), slot));
         slot += arg.getSize();
      }

      out.instructions.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, itf, m.name, m.desc, true));
      Type ret = Type.getReturnType(m.desc);
      out.instructions.add(new InsnNode(ret.getOpcode(Opcodes.IRETURN)));
      out.maxLocals = slot;
      out.maxStack = Math.max(slot, ret.getSize());
      return out;
   }

   private static ClassNode read(String name) {
      try (InputStream in = ExtensionBridgePlugin.class.getClassLoader().getResourceAsStream(name + ".class")) {
         if (in == null) {
            return null;
         }

         ClassNode node = new ClassNode();
         new ClassReader(in.readAllBytes()).accept(node, ClassReader.SKIP_CODE | ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
         return node;
      } catch (IOException e) {
         return null;
      }
   }
}
