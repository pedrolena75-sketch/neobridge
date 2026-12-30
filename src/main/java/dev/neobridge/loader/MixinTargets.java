package dev.neobridge.loader;

import dev.neobridge.NeoBridge;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Alvos dos mixins de mods NeoForge. O NeoForge recompila o Minecraft a partir do codigo descompilado e patcheado, por
 * isso os lambdas tem outra numeracao: o {@code lambda$new$8} do NeoForge e o {@code lambda$new$6} da Mojang
 * ({@code method_53522} no Fabric). Os seletores passam para o nome da Mojang (o remapeador trata do resto); a tabela
 * {@code neoforge-lambdas.tsv} vem da comparacao do Minecraft do NeoForge 21.4 com o vanilla.
 *
 * <p>Uma injecao cujo alvo nao existe sem o NeoForge (metodo, lambda ou chamada acrescentados por ele) deixa de ser
 * obrigatoria: com {@code require = 0} o Mixin salta-a em vez de parar o jogo, e fica um aviso no log.
 */
final class MixinTargets {
   private static final String MIXIN = "Lorg/spongepowered/asm/mixin/Mixin;";
   private static final Set<String> INJECTORS = Set.of(
      "Lorg/spongepowered/asm/mixin/injection/Inject;",
      "Lorg/spongepowered/asm/mixin/injection/Redirect;",
      "Lorg/spongepowered/asm/mixin/injection/ModifyArg;",
      "Lorg/spongepowered/asm/mixin/injection/ModifyArgs;",
      "Lorg/spongepowered/asm/mixin/injection/ModifyVariable;",
      "Lorg/spongepowered/asm/mixin/injection/ModifyConstant;",
      "Lcom/llamalad7/mixinextras/injector/ModifyExpressionValue;",
      "Lcom/llamalad7/mixinextras/injector/ModifyReceiver;",
      "Lcom/llamalad7/mixinextras/injector/ModifyReturnValue;",
      "Lcom/llamalad7/mixinextras/injector/WrapWithCondition;",
      "Lcom/llamalad7/mixinextras/injector/v2/WrapWithCondition;",
      "Lcom/llamalad7/mixinextras/injector/wrapoperation/WrapOperation;",
      "Lcom/llamalad7/mixinextras/injector/wrapmethod/WrapMethod;"
   );
   private static final String INJECT = "Lorg/spongepowered/asm/mixin/injection/Inject;";
   /** CallbackInfo e CallbackInfoReturnable. */
   private static final String CALLBACK = "Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo";
   private static final String SHADOW = "Lorg/spongepowered/asm/mixin/Shadow;";
   private static final String ACCESSOR = "Lorg/spongepowered/asm/mixin/gen/Accessor;";
   private static final String INVOKER = "Lorg/spongepowered/asm/mixin/gen/Invoker;";
   /**
    * Campos a que o NeoForge mudou o tipo: o @Accessor passa a @Invoker de um metodo que o NeoBridge acrescenta e que
    * devolve o tipo do NeoForge (ex.: ParticleEngine.providers e Int2ObjectMap no vanilla, Map por id no NeoForge).
    */
   private static final Map<String, String> ADAPTERS = Map.of(
      "net/minecraft/client/particle/ParticleEngine.providers:Ljava/util/Map;", "neobridge$providersByKey",
      "net/minecraft/client/color/block/BlockColors.blockColors:Ljava/util/Map;", "neobridge$colorsByBlock"
   );
   /**
    * Metodos (e construtores) a que o NeoForge junta argumentos e para onde muda o corpo: os mixins dos mods apontam para
    * eles, mas no vanilla o codigo esta no que tem menos argumentos. As lambdas nesse caso descobrem-se sozinhas.
    */
   private static final Map<String, String> WIDENED = Map.of(
      "net/minecraft/server/packs/repository/Pack.<init>(Lnet/minecraft/server/packs/PackLocationInfo;Lnet/minecraft/server/packs/repository/Pack$ResourcesSupplier;Lnet/minecraft/server/packs/repository/Pack$Metadata;Lnet/minecraft/server/packs/PackSelectionConfig;Ljava/util/List;)V",
      "(Lnet/minecraft/server/packs/PackLocationInfo;Lnet/minecraft/server/packs/repository/Pack$ResourcesSupplier;Lnet/minecraft/server/packs/repository/Pack$Metadata;Lnet/minecraft/server/packs/PackSelectionConfig;)V"
   );
   /** dono + "." + lambda NeoForge -> lambda Mojang, ou "-" se so existe no NeoForge. */
   private static volatile Map<String, String> lambdas;
   private static final Map<String, Optional<ClassNode>> VANILLA = new ConcurrentHashMap<>();
   /** Mod do jar que esta a ser traduzido (null em bibliotecas embutidas). */
   static final ThreadLocal<String> MOD = new ThreadLocal<>();
   static final ThreadLocal<int[]> RENAMED = ThreadLocal.withInitial(() -> new int[1]);
   static final ThreadLocal<int[]> GUARDED = ThreadLocal.withInitial(() -> new int[1]);
   static final ThreadLocal<List<String>> RELAXED = ThreadLocal.withInitial(ArrayList::new);

   private MixinTargets() {
   }

   static boolean isMixin(byte[] bytes) {
      return new String(bytes, StandardCharsets.ISO_8859_1).contains(MIXIN);
   }

   static void clear() {
      VANILLA.clear();
   }

   static byte[] fix(byte[] bytes) {
      ClassNode node = new ClassNode();
      new ClassReader(bytes).accept(node, 0);
      boolean[] renamedTarget = new boolean[1];
      List<String> targets = targets(node, renamedTarget);
      if (targets.isEmpty()) {
         return bytes;
      }

      boolean changed = renamedTarget[0];
      changed |= fixSuperclass(node, targets);
      changed |= fixOuterShadow(node, targets);
      Map<String, String> ownMethods = new HashMap<>();
      changed |= ownMissingShadows(node, targets, ownMethods);
      List<MethodNode> bridges = new ArrayList<>();
      for (MethodNode handler : node.methods) {
         for (List<AnnotationNode> list : java.util.Arrays.asList(handler.visibleAnnotations, handler.invisibleAnnotations)) {
            if (list != null) {
               for (AnnotationNode a : List.copyOf(list)) {
                  if (INJECTORS.contains(a.desc)) {
                     changed |= fixInjector(node, handler, a, targets);
                     MethodNode bridge = argumentBridge(node, handler, a, list, targets);
                     bridge = bridge != null ? bridge : localsBridge(node, handler, a, list, targets);
                     bridge = bridge != null ? bridge : slotTooltipBridge(node, handler, a, list);
                     if (bridge != null) {
                        bridges.add(bridge);
                        RELAXED.get().removeIf(warning -> warning.startsWith(node.name.replace('/', '.') + "." + handler.name + ":"));
                        changed = true;
                     }

                     changed |= guard(handler, a.desc);
                  } else if ((ACCESSOR.equals(a.desc) || INVOKER.equals(a.desc)) && fixAccessor(node, handler, a, targets)) {
                     if (!ACCESSOR.equals(a.desc) && !INVOKER.equals(a.desc)) {
                        list.remove(a);
                     }

                     changed = true;
                  }
               }
            }
         }
      }

      if (!changed) {
         return bytes;
      }

      node.methods.addAll(bridges);
      // mudam anotacoes e entram codigos sem saltos: as frames que ja existiam ficam como estavam
      ClassWriter writer = new ClassWriter(0);
      String self = node.name;
      node.accept(new ClassRemapper(writer, new Remapper() {
         @Override
         public String mapMethodName(String owner, String name, String descriptor) {
            return owner.equals(self) ? ownMethods.getOrDefault(name + descriptor, name) : name;
         }
      }));
      return writer.toByteArray();
   }

   /**
    * No NeoForge ha classes do jogo com outra mae (o MappedRegistry estende o BaseMappedRegistry) e o mixin estende-a para
    * lhe ver os membros. Aqui essa mae nao esta na hierarquia e o Mixin recusava-o: passa a ter a mae que o alvo tem.
    */
   private static boolean fixSuperclass(ClassNode mixin, List<String> targets) {
      ClassNode target = mixin.superName != null && mixin.superName.startsWith(Relocation.NEOFORGE) ? vanilla(targets.get(0)) : null;
      if (target == null) {
         return false;
      }

      for (MethodNode m : mixin.methods) {
         for (org.objectweb.asm.tree.AbstractInsnNode insn : m.instructions) {
            if (insn.getOpcode() == Opcodes.INVOKESPECIAL && insn instanceof org.objectweb.asm.tree.MethodInsnNode call && call.owner.equals(mixin.superName)) {
               call.owner = target.superName;
            }
         }
      }

      mixin.superName = target.superName;
      mixin.signature = null;
      return true;
   }

   /**
    * Um {@code @Shadow} de um campo ou metodo que so existe no Minecraft do NeoForge para o jogo inteiro. O campo passa a ser
    * do proprio mixin (comeca a zero, e so os mixins o veem); o metodo chama o verdadeiro em tempo real, se alguem o tiver.
    *
    * @param ownMethods recebe nome+descritor -> nome novo, para o metodo nao tapar o que a classe herde com o mesmo nome
    */
   private static boolean ownMissingShadows(ClassNode mixin, List<String> targets, Map<String, String> ownMethods) {
      if (targets.size() != 1 || !isVanilla(targets.get(0)) || (mixin.access & Opcodes.ACC_INTERFACE) != 0) {
         return false;
      }

      String owner = targets.get(0);
      Set<String> members = ApiIndex.members(owner);
      if (members == null) {
         return false;
      }

      boolean redirected = false;
      List<String> missing = new ArrayList<>();
      for (FieldNode f : List.copyOf(mixin.fields)) {
         AnnotationNode shadow = annotation(SHADOW, f.visibleAnnotations, f.invisibleAnnotations);
         if (shadow != null && !f.name.startsWith("this$") && !shadowExists(shadow, f.name, ":" + f.desc, members)) {
            if (JarPatcher.FIELD_REDIRECTS.containsKey(new JarPatcher.Target(owner, f.name, f.desc))) {
               // o NeoBridge tem o valor verdadeiro: o acesso passa a ser ao campo da classe alvo, que o JarPatcher ja sabe traduzir
               mixin.fields.remove(f);
               for (MethodNode m : mixin.methods) {
                  for (AbstractInsnNode insn : m.instructions) {
                     if (insn instanceof FieldInsnNode access && access.owner.equals(mixin.name) && access.name.equals(f.name)) {
                        access.owner = owner;
                     }
                  }
               }

               redirected = true;
               continue;
            }

            dropShadow(f.visibleAnnotations, f.invisibleAnnotations);
            missing.add(f.name);
         }
      }

      for (MethodNode m : mixin.methods) {
         AnnotationNode shadow = annotation(SHADOW, m.visibleAnnotations, m.invisibleAnnotations);
         if (shadow != null && !shadowExists(shadow, m.name, m.desc, members)) {
            dropShadow(m.visibleAnnotations, m.invisibleAnnotations);
            boolean isStatic = (m.access & Opcodes.ACC_STATIC) != 0;
            String name = m.name.substring(shadowPrefix(shadow, m.name).length());
            lateLinkBody(m, owner, name, isStatic ? 0 : 1, isStatic);
            ownMethods.put(m.name + m.desc, "neobridge$" + name);
            missing.add(name + "()");
         }
      }

      for (String name : missing) {
         RELAXED.get().add(mixin.name.replace('/', '.') + ": " + owner.replace('/', '.') + "." + name
            + " nao existe no Minecraft sem NeoForge; o mixin fica com um seu em vez de parar o jogo");
      }

      return redirected || !missing.isEmpty();
   }

   private static String shadowPrefix(AnnotationNode shadow, String name) {
      String prefix = value(shadow, "prefix") instanceof String s ? s : "shadow$";
      return name.startsWith(prefix) ? prefix : "";
   }

   private static boolean shadowExists(AnnotationNode shadow, String name, String desc, Set<String> members) {
      return members.contains(name.substring(shadowPrefix(shadow, name).length()) + desc)
         // o this$0 nao vem na lista de membros: quem o encontra e o fixOuterShadow
         || value(shadow, "aliases") instanceof List<?> aliases && aliases.stream().anyMatch(a -> "this$0".equals(a) || members.contains(a + desc));
   }

   private static void dropShadow(List<AnnotationNode> visible, List<AnnotationNode> invisible) {
      for (List<AnnotationNode> list : java.util.Arrays.asList(visible, invisible)) {
         if (list != null) {
            list.removeIf(a -> a.desc.equals(SHADOW) || a.desc.equals("Lorg/spongepowered/asm/mixin/Final;") || a.desc.equals("Lorg/spongepowered/asm/mixin/Mutable;"));
         }
      }
   }

   /**
    * O campo por onde um mixin de uma classe interna chega a classe de fora chama-se {@code this$0} no NeoForge, mas no
    * Fabric tem nome mapeado: no {@code Font$StringRenderOutput} e {@code field_24240}, porque os mapeamentos oficiais
    * nao dao nome a campos sinteticos e fica o do intermediary. Um {@code @Shadow} de {@code this$0} nao encontrava
    * campo nenhum e o mixin do mod rebentava a aplicar, levando o jogo todo atras (e o caso do Jade). Em vez de mexer no
    * campo, poe-se o nome verdadeiro como alias do {@code @Shadow}: o Mixin resolve-o por ai e trata ele das referencias.
    */
   private static boolean fixOuterShadow(ClassNode mixin, List<String> targets) {
      if (mixin.fields == null) {
         return false;
      }

      boolean changed = false;
      for (FieldNode field : mixin.fields) {
         AnnotationNode shadow = annotation(SHADOW, field.visibleAnnotations, field.invisibleAnnotations);
         // ha quem lhe de outro nome no mixin e ponha o this$0 como alias (o SuperMartijn642's Core Lib)
         if (shadow == null || !"this$0".equals(field.name) && !(value(shadow, "aliases") instanceof List<?> names && names.contains("this$0"))) {
            continue;
         }

         if (!"this$0".equals(field.name)) {
            // o remapeador so traduz o nome do campo, nao os alias: passa a chamar-se como o verdadeiro
            for (MethodNode m : mixin.methods) {
               for (AbstractInsnNode insn : m.instructions) {
                  if (insn instanceof FieldInsnNode use && use.owner.equals(mixin.name) && use.name.equals(field.name) && use.desc.equals(field.desc)) {
                     use.name = "this$0";
                  }
               }
            }

            field.name = "this$0";
            changed = true;
         }

         String real = outerField(targets);
         if (real == null || "this$0".equals(real)) {
            continue;
         }

         List<String> aliases = new ArrayList<>();
         Object existing = value(shadow, "aliases");
         if (existing instanceof List<?> list) {
            for (Object o : list) {
               aliases.add(String.valueOf(o));
            }
         }

         if (!aliases.contains(real)) {
            aliases.add(real);
            set(shadow, "aliases", aliases);
            changed = true;
            NeoBridge.LOG.info("Mixin {}: o this$0 passa a aceitar tambem {}, que e como se chama no Fabric", mixin.name, real);
         }
      }

      return changed;
   }

   /** O nome do campo que guarda a instancia de fora, lido da propria classe alvo (serve em qualquer mapeamento). */
   private static String outerField(List<String> targets) {
      for (String target : targets) {
         int dollar = target.lastIndexOf('$');
         if (dollar < 0) {
            continue;
         }

         ClassNode node = vanilla(target);
         if (node == null || node.fields == null) {
            continue;
         }

         // o nome vem da classe que foi mesmo lida, nao do seletor do mod: os dois podem estar em mapeamentos diferentes
         int own = node.name.lastIndexOf('$');
         if (own < 0) {
            continue;
         }

         String outerDesc = "L" + node.name.substring(0, own) + ";";
         for (FieldNode f : node.fields) {
            if (outerDesc.equals(f.desc) && (f.access & Opcodes.ACC_STATIC) == 0) {
               return f.name;
            }
         }
      }

      return null;
   }

   private static AnnotationNode annotation(String desc, List<AnnotationNode> visible, List<AnnotationNode> invisible) {
      for (List<AnnotationNode> list : java.util.Arrays.asList(visible, invisible)) {
         if (list != null) {
            for (AnnotationNode a : list) {
               if (desc.equals(a.desc)) {
                  return a;
               }
            }
         }
      }

      return null;
   }

   private static List<String> targets(ClassNode node, boolean[] renamed) {
      List<String> out = new ArrayList<>();
      for (List<AnnotationNode> list : java.util.Arrays.asList(node.invisibleAnnotations, node.visibleAnnotations)) {
         if (list == null) {
            continue;
         }

         for (AnnotationNode a : list) {
            if (MIXIN.equals(a.desc)) {
               if (value(a, "value") instanceof List<?> types) {
                  types.forEach(t -> out.add(((Type)t).getInternalName()));
               }

               if (value(a, "targets") instanceof List<?> names) {
                  List<Object> fixed = new ArrayList<>();
                  for (Object n : names) {
                     String target = innerClass(((String)n).replace('.', '/'));
                     out.add(target);
                     fixed.add(target.replace('/', '.'));
                     renamed[0] |= target.indexOf('$') >= 0 && ((String)n).indexOf('$') < 0;
                  }

                  // ex.: o Flywheel escreve "SkyLightSectionStorage.SkyDataLayerStorageMap"; a classe e "...$SkyDataLayerStorageMap"
                  set(a, "targets", fixed);
               }
            }
         }
      }

      return out;
   }

   /** Classe interna escrita com "." (Pai.Interna): se nao existir assim mas existir Pai$Interna, usa essa. */
   private static String innerClass(String name) {
      if (!isVanilla(name) || name.indexOf('$') >= 0 || JarPatcher.gameClassBytes(name) != null) {
         return name;
      }

      String candidate = name;
      for (int slash = candidate.lastIndexOf('/'); slash > 0; slash = candidate.lastIndexOf('/')) {
         candidate = candidate.substring(0, slash) + "$" + candidate.substring(slash + 1);
         if (JarPatcher.gameClassBytes(candidate) != null) {
            return candidate;
         }

         if (Character.isLowerCase(candidate.charAt(candidate.lastIndexOf('/') + 1))) {
            break;
         }
      }

      return name;
   }

   private static boolean fixInjector(ClassNode mixin, MethodNode handler, AnnotationNode a, List<String> targets) {
      if (!(value(a, "method") instanceof List<?> raw) || raw.isEmpty()) {
         return false;
      }

      boolean changed = false;
      boolean resolved = false;
      List<String> missing = new ArrayList<>();
      List<MethodNode> found = new ArrayList<>();
      List<Object> selectors = new ArrayList<>();
      for (Object o : raw) {
         String text = (String)o;
         Selector sel = Selector.parse(text);
         if (sel == null) {
            // curingas, expressoes regulares, seletores com nome: nao da para verificar aqui
            selectors.add(text);
            resolved = true;
            continue;
         }

         for (String target : targets) {
            String owner = sel.owner() != null ? sel.owner() : target;
            String renamed = sel.name().startsWith("lambda$") && isVanilla(owner) ? lambda(owner, sel.name()) : null;
            if (renamed != null && !renamed.equals("-") && !renamed.equals(sel.name())) {
               String desc = sel.desc() != null && takesNoTargetArgs(handler, a) ? narrowedDesc(owner, renamed, sel.desc()) : null;
               sel = new Selector(sel.owner(), renamed, desc != null ? desc : sel.desc());
               RENAMED.get()[0]++;
               changed = true;
               break;
            }

            String narrowed = sel.desc() != null && takesNoTargetArgs(handler, a) ? narrowedDesc(owner, sel.name(), sel.desc()) : null;
            if (narrowed != null) {
               sel = new Selector(sel.owner(), sel.name(), narrowed);
               changed = true;
               break;
            }
         }

         selectors.add(sel.format());
         Boolean exists = exists(targets, sel, found);
         if (exists == null || exists) {
            resolved = true;
         } else {
            missing.add(text);
         }
      }

      if (changed) {
         set(a, "method", selectors);
      }

      String reason = null;
      if (!resolved) {
         reason = "o alvo " + String.join(", ", missing) + " nao existe no Minecraft sem NeoForge";
         // Um seletor com dono ("Lnet/minecraft/...;metodo(...)") que nao existe nao e remapeado e fica com o nome Mojang
         // da classe: o Mixin compara-o com o nome de execucao e falha com erro grave mesmo com require=0 (o
         // ServerEntityMixin do Draconic impedia o jogador de entrar no mundo). Sem dono so nao encontra nada.
         List<Object> ownerless = new ArrayList<>();
         for (Object o : selectors) {
            Selector sel = o instanceof String text ? Selector.parse(text) : null;
            ownerless.add(sel != null && sel.owner() != null ? new Selector(null, sel.name(), sel.desc()).format() : o);
         }

         if (!ownerless.equals(selectors)) {
            set(a, "method", ownerless);
            changed = true;
         }
      } else if (!found.isEmpty()) {
         String at = missingInjectionPoint(a, found);
         if (at != null && moveInjectionPoint(a, at) && missingInjectionPoint(a, found) == null) {
            at = null;
            changed = true;
         }

         if (at != null && moveBody(a, targets, found.get(0).name, at)) {
            at = null;
            changed = true;
         }

         if (at != null) {
            reason = "a chamada/campo " + at + " nao aparece em " + found.get(0).name + " no Minecraft sem NeoForge";
         }
      }

      if (reason == null && targets.stream().anyMatch(t -> t.startsWith("net/neoforged/"))) {
         reason = "o alvo e uma classe do NeoForge, que aqui tem o corpo do NeoBridge";
      }

      if (reason != null && !(value(a, "require") instanceof Integer r && r == 0)) {
         set(a, "require", 0);
         RELAXED.get().add(mixin.name.replace('/', '.') + "." + handler.name + ": " + reason);
         changed = true;
      }

      return changed;
   }

   /** Descritor vanilla de um metodo a que o NeoForge so juntou argumentos, ou null se nao for esse o caso. */
   private static String narrowedDesc(String owner, String name, String neoDesc) {
      String known = WIDENED.get(owner + "." + name + neoDesc);
      ClassNode cls = known == null && isVanilla(owner) ? vanilla(owner) : null;
      if (cls == null) {
         return known;
      }

      String narrowed = null;
      for (MethodNode m : cls.methods) {
         if (m.name.equals(name)) {
            List<Type> extra = new ArrayList<>(List.of(Type.getArgumentTypes(neoDesc)));
            boolean subset = Type.getReturnType(m.desc).equals(Type.getReturnType(neoDesc));
            for (Type t : Type.getArgumentTypes(m.desc)) {
               subset &= extra.remove(t);
            }

            // existe tal e qual, ou ha dois que serviam: nao se adivinha
            if (m.desc.equals(neoDesc) || subset && narrowed != null) {
               return null;
            }

            narrowed = subset ? m.desc : narrowed;
         }
      }

      return narrowed;
   }

   /** O handler nao recebe os argumentos do metodo alvo, por isso serve-lhe qualquer descritor. */
   private static boolean takesNoTargetArgs(MethodNode handler, AnnotationNode a) {
      Type[] args = Type.getArgumentTypes(handler.desc);
      return INJECT.equals(a.desc) ? args.length > 0 && args[0].getDescriptor().startsWith(CALLBACK)
         : a.desc.endsWith("/ModifyArg;") ? args.length == 1
         : a.desc.endsWith("/WrapOperation;") && targetArgsAfterOperation(handler, args) == 0;
   }

   /** Argumentos sem anotacao (@Local e afins) a seguir ao Operation: sao os do metodo alvo. */
   private static int targetArgsAfterOperation(MethodNode handler, Type[] args) {
      int n = -1;
      for (int i = 0; i < args.length; i++) {
         if (n >= 0 && !annotated(handler.visibleParameterAnnotations, i) && !annotated(handler.invisibleParameterAnnotations, i)) {
            n++;
         } else if (args[i].getDescriptor().endsWith("/wrapoperation/Operation;")) {
            n = 0;
         }
      }

      return n;
   }

   private static boolean annotated(List<AnnotationNode>[] parameters, int i) {
      return parameters != null && i < parameters.length && parameters[i] != null && !parameters[i].isEmpty();
   }

   /**
    * @Inject num metodo a que o NeoForge juntou argumentos, com um handler que os recebe (o Fusion na lambda que le as
    * texturas): o Mixin recusava-o. A anotacao passa para uma ponte com os argumentos do vanilla, que chama o original
    * com os que faltam vazios. Devolve a ponte para juntar a classe, ou null se nao for este caso.
    */
   private static MethodNode argumentBridge(ClassNode mixin, MethodNode handler, AnnotationNode a, List<AnnotationNode> list, List<String> targets) {
      if (!INJECT.equals(a.desc) || targets.size() != 1 || !(value(a, "method") instanceof List<?> selectors) || selectors.size() != 1
         || handler.visibleParameterAnnotations != null || handler.invisibleParameterAnnotations != null) {
         return null;
      }

      Selector sel = Selector.parse(String.valueOf(selectors.get(0)));
      if (sel != null && sel.desc() == null) {
         String name = sel.name();
         // so o nome: os argumentos do metodo do NeoForge sao os que o handler recebe antes do CallbackInfo
         ClassNode cls = isVanilla(targets.get(0)) ? vanilla(targets.get(0)) : null;
         List<MethodNode> named = cls == null ? List.of() : cls.methods.stream().filter(m -> m.name.equals(name)).toList();
         List<Type> before = java.util.Arrays.stream(Type.getArgumentTypes(handler.desc)).takeWhile(t -> !t.getDescriptor().startsWith(CALLBACK)).toList();
         if (named.size() == 1 && !before.isEmpty()) {
            sel = new Selector(sel.owner(), sel.name(), Type.getMethodDescriptor(Type.getReturnType(named.get(0).desc), before.toArray(Type[]::new)));
         }
      }

      String vanillaDesc = sel == null || sel.desc() == null ? null : narrowedDesc(targets.get(0), sel.name(), sel.desc());
      if (vanillaDesc == null) {
         return null;
      }

      Type[] neo = Type.getArgumentTypes(sel.desc());
      List<Type> vanilla = List.of(Type.getArgumentTypes(vanillaDesc));
      List<Type> args = List.of(Type.getArgumentTypes(handler.desc));
      if (args.size() <= neo.length || !args.subList(0, neo.length).equals(List.of(neo)) || !args.get(neo.length).getDescriptor().startsWith(CALLBACK)) {
         return null;
      }

      List<Type> given = new ArrayList<>(vanilla);
      given.addAll(args.subList(neo.length, args.size()));
      if (Type.getReturnType(vanillaDesc) == Type.VOID_TYPE) {
         // no Forge o metodo devolve alguma coisa e na vanilla nao (renderBlockEntities): o CallbackInfo e o simples
         given.replaceAll(t -> t.getInternalName().equals("org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable") ? Type.getObjectType("org/spongepowered/asm/mixin/injection/callback/CallbackInfo") : t);
      }

      boolean[] used = new boolean[vanilla.size()];
      int[] from = new int[args.size()];
      for (int i = 0; i < from.length; i++) {
         from[i] = i < neo.length ? -1 : vanilla.size() + i - neo.length;
         for (int v = 0; i < neo.length && from[i] < 0 && v < used.length; v++) {
            if (!used[v] && given.get(v).equals(args.get(i))) {
               used[v] = true;
               from[i] = v;
            }
         }
      }

      set(a, "method", new ArrayList<>(List.of(new Selector(sel.owner(), sel.name(), vanillaDesc).format())));
      RENAMED.get()[0]++;
      return bridge(mixin, handler, a, list, given, from);
   }

   /**
    * @Inject que captura as variaveis do metodo, com uma que so o corpo do NeoForge tem (o evento da caixa de dicas, no
    * Iceberg): as outras vem pela mesma ordem, por isso a ponte recebe-as sem essa e o handler leva-a vazia.
    */
   private static MethodNode localsBridge(ClassNode mixin, MethodNode handler, AnnotationNode a, List<AnnotationNode> list, List<String> targets) {
      if (!INJECT.equals(a.desc) || value(a, "locals") == null || targets.stream().noneMatch(MixinTargets::isVanilla) || hasPlainTwin(mixin, handler)) {
         return null;
      }

      List<Type> args = List.of(Type.getArgumentTypes(handler.desc));
      List<Type> given = new ArrayList<>();
      int[] from = new int[args.size()];
      boolean locals = false;
      for (int i = 0; i < from.length; i++) {
         boolean neo = locals && args.get(i).getDescriptor().startsWith("Lnet/neoforged/");
         from[i] = neo ? -1 : given.size();
         if (!neo) {
            given.add(args.get(i));
         }

         locals |= args.get(i).getDescriptor().startsWith(CALLBACK);
      }

      return given.size() == from.length ? null : bridge(mixin, handler, a, list, given, from);
   }

   /** A caixa de dicas de um espaco: no Forge a chamada nao leva o estilo no fim, e o handler dele (ShulkerBoxTooltip) tambem nao. */
   private static MethodNode slotTooltipBridge(ClassNode mixin, MethodNode handler, AnnotationNode a, List<AnnotationNode> list) {
      String forge = "(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;II)V";
      if (!a.desc.endsWith("/injection/Redirect;") || !handler.desc.equals(forge)) {
         return null;
      }

      List<Type> given = new ArrayList<>(List.of(Type.getArgumentTypes(handler.desc)));
      given.add(Type.getObjectType("net/minecraft/resources/ResourceLocation"));
      return bridge(mixin, handler, a, list, given, new int[]{0, 1, 2, 3, 4, 5, 6});
   }

   private static String group(MethodNode m) {
      for (List<AnnotationNode> list : java.util.Arrays.asList(m.visibleAnnotations, m.invisibleAnnotations)) {
         for (AnnotationNode a : list == null ? List.<AnnotationNode>of() : list) {
            if (a.desc.endsWith("/injection/Group;")) {
               return String.valueOf(value(a, "name"));
            }
         }
      }

      return null;
   }

   private static final ThreadLocal<java.util.Set<String>> BRIDGED = ThreadLocal.withInitial(java.util.HashSet::new);

   /** Outro handler do mesmo @Group ja serve o corpo da vanilla (o Iceberg para Forge): adaptar este ligava os dois. */
   private static boolean hasPlainTwin(ClassNode mixin, MethodNode handler) {
      String group = group(handler);
      if (group == null) {
         return false;
      }

      // nenhum serve tal como esta (um leva o evento, o outro o tipo base dele): adapta-se so o primeiro
      int own = mixin.methods.indexOf(handler);
      for (int i = 0; i < mixin.methods.size(); i++) {
         MethodNode m = mixin.methods.get(i);
         if (i != own && (i < own || !m.desc.contains("Lnet/neoforged/")) && (group.equals(group(m)) || i < own && BRIDGED.get().contains(mixin.name + ":" + group))) {
            return true;
         }
      }

      BRIDGED.get().add(mixin.name + ":" + group);
      return false;
   }

   /** Metodo com os argumentos dados que chama o handler (from: qual serve a cada um; -1 = vazio) e lhe fica com a anotacao. */
   private static MethodNode bridge(ClassNode mixin, MethodNode handler, AnnotationNode a, List<AnnotationNode> list, List<Type> given, int[] from) {
      List<Type> args = List.of(Type.getArgumentTypes(handler.desc));
      boolean isStatic = (handler.access & Opcodes.ACC_STATIC) != 0;
      int[] slots = new int[given.size()];
      int local = isStatic ? 0 : 1;
      for (int i = 0; i < slots.length; i++) {
         slots[i] = local;
         local += given.get(i).getSize();
      }

      org.objectweb.asm.tree.InsnList code = new org.objectweb.asm.tree.InsnList();
      if (!isStatic) {
         code.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, 0));
      }

      for (int i = 0; i < from.length; i++) {
         Type t = args.get(i);
         if (from[i] < 0 && t.getInternalName().equals("net/minecraft/client/player/AbstractClientPlayer")) {
            // PlayerRenderer.renderRightHand/renderLeftHand: o braco na primeira pessoa e sempre o do proprio jogador
            code.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "net/minecraft/client/Minecraft", "getInstance", "()Lnet/minecraft/client/Minecraft;"));
            code.add(new FieldInsnNode(Opcodes.GETFIELD, "net/minecraft/client/Minecraft", "player", "Lnet/minecraft/client/player/LocalPlayer;"));
            continue;
         }

         if (from[i] >= 0 && t.getInternalName().equals("org/spongepowered/asm/mixin/injection/callback/CallbackInfoReturnable") && !given.get(from[i]).equals(t)) {
            // shortcut: o handler ganha um so para ele, e cancelar por la nao tem efeito; ligar os dois quando um mod o fizer
            code.add(new org.objectweb.asm.tree.TypeInsnNode(Opcodes.NEW, t.getInternalName()));
            code.add(new org.objectweb.asm.tree.InsnNode(Opcodes.DUP));
            code.add(new org.objectweb.asm.tree.LdcInsnNode(handler.name));
            code.add(new org.objectweb.asm.tree.InsnNode(Opcodes.ICONST_1));
            code.add(new MethodInsnNode(Opcodes.INVOKESPECIAL, t.getInternalName(), "<init>", "(Ljava/lang/String;Z)V", false));
            continue;
         }

         code.add(from[i] >= 0 ? new org.objectweb.asm.tree.VarInsnNode(t.getOpcode(Opcodes.ILOAD), slots[from[i]]) : switch (t.getSort()) {
            case Type.LONG -> new org.objectweb.asm.tree.InsnNode(Opcodes.LCONST_0);
            case Type.FLOAT -> new org.objectweb.asm.tree.InsnNode(Opcodes.FCONST_0);
            case Type.DOUBLE -> new org.objectweb.asm.tree.InsnNode(Opcodes.DCONST_0);
            case Type.OBJECT, Type.ARRAY -> new org.objectweb.asm.tree.InsnNode(Opcodes.ACONST_NULL);
            default -> new org.objectweb.asm.tree.InsnNode(Opcodes.ICONST_0);
         });
      }

      int call = isStatic ? Opcodes.INVOKESTATIC : (handler.access & Opcodes.ACC_PRIVATE) != 0 ? Opcodes.INVOKESPECIAL : Opcodes.INVOKEVIRTUAL;
      code.add(new MethodInsnNode(call, mixin.name, handler.name, handler.desc, (mixin.access & Opcodes.ACC_INTERFACE) != 0));
      code.add(new org.objectweb.asm.tree.InsnNode(Opcodes.RETURN));
      MethodNode bridge = new MethodNode(
         Opcodes.ACC_PRIVATE | handler.access & Opcodes.ACC_STATIC, "neobridge$" + handler.name, Type.getMethodDescriptor(Type.VOID_TYPE, given.toArray(Type[]::new)), null, null
      );
      bridge.instructions = code;
      bridge.maxLocals = local;
      bridge.maxStack = 5 + 2 * from.length;
      list.remove(a);
      if (list == handler.visibleAnnotations) {
         bridge.visibleAnnotations = new ArrayList<>(List.of(a));
      } else {
         bridge.invisibleAnnotations = new ArrayList<>(List.of(a));
      }

      // o @Group conta as injecoes do metodo que as faz: vai com ela
      for (List<AnnotationNode> rest : java.util.Arrays.asList(handler.visibleAnnotations, handler.invisibleAnnotations)) {
         AnnotationNode group = rest == null ? null : rest.stream().filter(g -> g.desc.endsWith("/injection/Group;")).findFirst().orElse(null);
         if (group != null) {
            rest.remove(group);
            if (rest == handler.visibleAnnotations) {
               bridge.visibleAnnotations = bridge.visibleAnnotations == null ? new ArrayList<>() : bridge.visibleAnnotations;
               bridge.visibleAnnotations.add(group);
            } else {
               bridge.invisibleAnnotations = bridge.invisibleAnnotations == null ? new ArrayList<>() : bridge.invisibleAnnotations;
               bridge.invisibleAnnotations.add(group);
            }
         }
      }

      return bridge;
   }

   /**
    * Um mod que falha ao arrancar (ex.: o AE2 no cliente sem o GuideME) fica desativado e sem dados, mas os mixins dele
    * ja estao aplicados: o do AE2 no MinecraftServer procura a dimensao ae2:spatial_storage e parava a criacao do
    * mundo. Cada handler passa a comecar por "se o mod esta desativado, nao faz nada": @Inject sai, os @Modify*
    * devolvem o valor original e @WrapWithCondition deixa a chamada acontecer. @Redirect/@WrapOperation ficam como estao.
    */
   private static boolean guard(MethodNode handler, String injector) {
      String mod = MOD.get();
      if (mod == null || handler.instructions == null || handler.instructions.size() == 0 || (handler.access & Opcodes.ACC_ABSTRACT) != 0) {
         return false;
      }

      Type type = Type.getMethodType(handler.desc);
      Type ret = type.getReturnType();
      Type[] args = type.getArgumentTypes();
      boolean isStatic = (handler.access & Opcodes.ACC_STATIC) != 0;
      org.objectweb.asm.tree.InsnList off = new org.objectweb.asm.tree.InsnList();
      String simple = injector.substring(injector.lastIndexOf('/') + 1, injector.length() - 1);
      switch (simple) {
         case "Inject", "ModifyArgs" -> {
            if (ret.getSort() != Type.VOID) {
               return false;
            }

            off.add(new org.objectweb.asm.tree.InsnNode(Opcodes.RETURN));
         }
         case "ModifyArg", "ModifyVariable", "ModifyConstant", "ModifyExpressionValue", "ModifyReturnValue", "ModifyReceiver" -> {
            if (args.length == 0 || !args[0].equals(ret)) {
               return false;
            }

            off.add(new org.objectweb.asm.tree.VarInsnNode(ret.getOpcode(Opcodes.ILOAD), isStatic ? 0 : 1));
            off.add(new org.objectweb.asm.tree.InsnNode(ret.getOpcode(Opcodes.IRETURN)));
         }
         case "WrapWithCondition" -> {
            if (ret.getSort() != Type.BOOLEAN) {
               return false;
            }

            off.add(new org.objectweb.asm.tree.InsnNode(Opcodes.ICONST_1));
            off.add(new org.objectweb.asm.tree.InsnNode(Opcodes.IRETURN));
         }
         default -> {
            return false;
         }
      }

      org.objectweb.asm.tree.LabelNode run = new org.objectweb.asm.tree.LabelNode();
      org.objectweb.asm.tree.InsnList head = new org.objectweb.asm.tree.InsnList();
      head.add(new org.objectweb.asm.tree.LdcInsnNode(mod));
      head.add(new MethodInsnNode(Opcodes.INVOKESTATIC, "dev/neobridge/NeoModManager", "isDisabled", "(Ljava/lang/String;)Z", false));
      head.add(new org.objectweb.asm.tree.JumpInsnNode(Opcodes.IFEQ, run));
      head.add(off);
      head.add(run);
      // a frame do salto: os mesmos locais do inicio do metodo e pilha vazia; o NOP impede que fique no mesmo
      // offset que uma frame que o metodo ja tenha na primeira instrucao
      head.add(new org.objectweb.asm.tree.FrameNode(Opcodes.F_SAME, 0, null, 0, null));
      head.add(new org.objectweb.asm.tree.InsnNode(Opcodes.NOP));
      handler.instructions.insert(head);
      handler.maxStack = Math.max(handler.maxStack, 2);
      GUARDED.get()[0]++;
      return true;
   }

   /**
    * @Accessor/@Invoker cujo alvo nao existe no Minecraft sem NeoForge. Para os casos conhecidos passa a invoker de um
    * adaptador do NeoBridge; nos outros o metodo ganha um corpo que liga o membro em tempo real (LateLink): se existir
    * em execucao (acrescentado por outro mixin) usa-o, senao valor seguro. Sem isto o Mixin para o jogo no arranque.
    * Quando a anotacao deve sair, muda-lhe o desc para "" e devolve true.
    */
   private static boolean fixAccessor(ClassNode mixin, MethodNode m, AnnotationNode a, List<String> targets) {
      if (targets.size() != 1 || !isVanilla(targets.get(0))) {
         return false;
      }

      String owner = targets.get(0);
      Set<String> members = ApiIndex.members(owner);
      if (members == null) {
         return false;
      }

      boolean accessor = ACCESSOR.equals(a.desc);
      boolean isStatic = (m.access & Opcodes.ACC_STATIC) != 0;
      Type type = Type.getMethodType(m.desc);
      String explicit = value(a, "value") instanceof String s && !s.isEmpty() ? s : null;
      int kind;
      String name;
      if (accessor) {
         boolean setter = type.getArgumentTypes().length == 1;
         name = explicit != null ? explicit : memberName(m.name, "get", "is", "set");
         String field = name + ":" + (setter ? type.getArgumentTypes()[0] : type.getReturnType()).getDescriptor();
         if (members.contains(field)) {
            return false;
         }

         String adapter = ADAPTERS.get(owner + "." + field);
         if (adapter != null && !setter) {
            a.desc = INVOKER;
            a.values = new ArrayList<>(List.of("value", adapter));
            RELAXED.get().add(mixin.name.replace('/', '.') + "." + m.name + ": o campo " + name + " tem outro tipo sem o NeoForge; usa a vista do NeoBridge");
            return true;
         }

         kind = isStatic ? (setter ? 6 : 5) : (setter ? 4 : 3);
      } else {
         name = explicit != null ? explicit : memberName(m.name, "call", "invoke");
         if (name.equals("<init>") || members.contains(name + m.desc)) {
            return false;
         }

         kind = isStatic ? 0 : 1;
      }

      lateLinkBody(m, owner, name, kind, isStatic);
      // uma interface de @Accessor com um metodo normal so pode ter interfaces por alvo; os sinteticos nao contam
      m.access |= Opcodes.ACC_SYNTHETIC;
      a.desc = "";
      RELAXED.get().add(mixin.name.replace('/', '.') + "." + m.name + ": " + owner.replace('/', '.') + "." + name
         + " nao existe no Minecraft sem NeoForge; passa a ser resolvido em tempo real");
      return true;
   }

   /** Regra do Mixin: tira o prefixo; minuscula a primeira letra, exceto em nomes de constantes (TODO_MAIUSCULAS). */
   private static String memberName(String method, String... prefixes) {
      for (String p : prefixes) {
         if (method.startsWith(p) && method.length() > p.length() && Character.isUpperCase(method.charAt(p.length()))) {
            String rest = method.substring(p.length());
            return rest.equals(rest.toUpperCase(java.util.Locale.ROOT)) ? rest : Character.toLowerCase(rest.charAt(0)) + rest.substring(1);
         }
      }

      return method;
   }

   /** Corpo: [this como dono] + argumentos -> invokedynamic LateLink (mesmo formato que o JarPatcher usa nas chamadas). */
   private static void lateLinkBody(MethodNode m, String owner, String name, int kind, boolean isStatic) {
      Type type = Type.getMethodType(m.desc);
      org.objectweb.asm.tree.InsnList code = new org.objectweb.asm.tree.InsnList();
      int local = 0;
      String indyDesc = m.desc;
      if (!isStatic) {
         code.add(new org.objectweb.asm.tree.VarInsnNode(Opcodes.ALOAD, 0));
         code.add(new TypeInsnNode(Opcodes.CHECKCAST, owner));
         indyDesc = "(L" + owner + ";" + m.desc.substring(1);
         local = 1;
      }

      for (Type arg : type.getArgumentTypes()) {
         code.add(new org.objectweb.asm.tree.VarInsnNode(arg.getOpcode(Opcodes.ILOAD), local));
         local += arg.getSize();
      }

      code.add(new org.objectweb.asm.tree.InvokeDynamicInsnNode(name, indyDesc, JarPatcher.LATE_LINK_BSM, kind, Type.getObjectType(owner)));
      code.add(new org.objectweb.asm.tree.InsnNode(type.getReturnType().getOpcode(Opcodes.IRETURN)));
      m.instructions = code;
      m.tryCatchBlocks = new ArrayList<>();
      m.localVariables = null;
      m.access &= ~Opcodes.ACC_ABSTRACT;
      m.maxLocals = local;
      m.maxStack = Math.max(local, type.getReturnType().getSize());
   }

   /** true/false se deu para verificar em algum alvo vanilla ou do NeoForge emulado; null se nao (alvos de mods). */
   private static Boolean exists(List<String> targets, Selector sel, List<MethodNode> found) {
      Boolean result = null;
      for (String target : targets) {
         String owner = sel.owner() != null ? sel.owner() : target;
         if (isVanilla(owner)) {
            ClassNode cls = vanilla(owner);
            if (cls == null) {
               continue;
            }

            boolean any = false;
            for (MethodNode m : cls.methods) {
               if (m.name.equals(sel.name()) && (sel.desc() == null || m.desc.equals(sel.desc()))) {
                  found.add(m);
                  any = true;
               }
            }

            result = Boolean.TRUE.equals(result) || any;
         } else if (owner.startsWith("net/neoforged/")) {
            Set<String> members = ApiIndex.members(owner);
            if (members == null) {
               continue;
            }

            boolean any = members.stream().anyMatch(m -> m.startsWith(sel.name() + "(") && (sel.desc() == null || m.equals(sel.name() + sel.desc())));
            result = Boolean.TRUE.equals(result) || any;
         }
      }

      return result;
   }

   /** Chamadas que so existem no jogo do NeoForge, e a chamada da vanilla que esta no mesmo sitio. */
   private static final Map<String, String> INJECTION_POINTS = Map.of(
      // no construtor do Minecraft os mods carregam-se logo antes de se escolherem os pacotes de recursos
      "ClientBootstrap;bootstrap", "Lnet/minecraft/client/Options;loadSelectedResourcePacks(Lnet/minecraft/server/packs/repository/PackRepository;)V",
      "UnbakedModelParser;parse(Ljava/io/Reader;)", "Lnet/minecraft/client/renderer/block/model/BlockModel;fromStream(Ljava/io/Reader;)Lnet/minecraft/client/renderer/block/model/BlockModel;",
      // aqui o bloco sai antes de se saber se e criativo: um so sitio para as duas chamadas do NeoForge (Just Hammers)
      "ServerPlayerGameMode;removeBlock(", "Lnet/minecraft/server/level/ServerLevel;removeBlock(Lnet/minecraft/core/BlockPos;Z)Z",
      "GuiLayerManager;render(", "Lnet/minecraft/client/gui/LayeredDraw;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
      // o NeoForge so lhe junta o isHidden no fim
      "Pack$Metadata;<init>(Lnet/minecraft/network/chat/Component;", "Lnet/minecraft/server/packs/repository/Pack$Metadata;<init>(Lnet/minecraft/network/chat/Component;Lnet/minecraft/server/packs/repository/PackCompatibility;Lnet/minecraft/world/flag/FeatureFlagSet;Ljava/util/List;)V"
   );

   /** alvo.metodo + ponto que so o corpo do NeoForge tem -> {metodo do NeoBridge que o tem, ponto la}. */
   private static final Map<String, String[]> MOVED_BODIES = Map.of(
      "net/minecraft/client/particle/ParticleEngine.makeParticle Lnet/minecraft/core/Registry;getKey(Ljava/lang/Object;)",
      new String[]{"neobridge$particleKey", null},
      "net/minecraft/client/renderer/GameRenderer.render Lnet/neoforged/neoforge/client/ClientHooks;drawScreen(",
      new String[]{"neobridge$drawScreen", null},
      "net/minecraft/client/gui/screens/inventory/AbstractContainerScreen.renderTooltip Lnet/minecraft/client/gui/GuiGraphics;renderTooltip(Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;",
      new String[]{"neobridge$slotTooltip", "Ldev/neobridge/compat/client/ModelExt;slotTooltip(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;Ljava/util/List;Ljava/util/Optional;Lnet/minecraft/world/item/ItemStack;IILnet/minecraft/resources/ResourceLocation;)V"}
   );

   private static boolean moveBody(AnnotationNode injector, List<String> targets, String method, String missing) {
      for (Map.Entry<String, String[]> body : MOVED_BODIES.entrySet()) {
         if (targets.size() == 1 && (targets.get(0) + "." + method + " " + missing).startsWith(body.getKey())) {
            set(injector, "method", new ArrayList<>(List.of(body.getValue()[0])));
            Object at = value(injector, "at");
            for (Object o : at instanceof List<?> list ? list : List.of(at)) {
               if (body.getValue()[1] != null && missing.equals(value((AnnotationNode)o, "target"))) {
                  set((AnnotationNode)o, "target", body.getValue()[1]);
               }
            }

            return true;
         }
      }

      return false;
   }

   private static boolean moveInjectionPoint(AnnotationNode injector, String missing) {
      for (Map.Entry<String, String> point : INJECTION_POINTS.entrySet()) {
         if (missing.contains(point.getKey())) {
            Object at = value(injector, "at");
            for (Object o : at instanceof List<?> list ? list : List.of(at)) {
               if (missing.equals(value((AnnotationNode)o, "target"))) {
                  set((AnnotationNode)o, "target", point.getValue());
                  return true;
               }
            }
         }
      }

      return false;
   }

   /** Primeiro @At (INVOKE, FIELD, NEW) que nao aparece em nenhum dos metodos alvo, ou null se esta tudo bem. */
   private static String missingInjectionPoint(AnnotationNode injector, List<MethodNode> methods) {
      List<AnnotationNode> points = new ArrayList<>();
      Object at = value(injector, "at");
      if (at instanceof AnnotationNode single) {
         points.add(single);
      } else if (at instanceof List<?> list) {
         list.forEach(o -> points.add((AnnotationNode)o));
      }

      String firstMissing = null;
      for (AnnotationNode point : points) {
         String kind = String.valueOf(value(point, "value"));
         if (!(value(point, "target") instanceof String target) || target.isEmpty()) {
            return null;
         }

         boolean invoke = kind.equals("INVOKE") || kind.equals("INVOKE_ASSIGN");
         if (!invoke && !kind.equals("FIELD") && !kind.equals("NEW")) {
            return null;
         }

         Member member = Member.parse(target, kind.equals("NEW"));
         if (member == null) {
            return null;
         }

         for (MethodNode m : methods) {
            if (m.instructions == null) {
               return null;
            }

            for (AbstractInsnNode insn = m.instructions.getFirst(); insn != null; insn = insn.getNext()) {
               if (invoke && insn instanceof MethodInsnNode mi && member.matches(mi.owner, mi.name, mi.desc)
                  || kind.equals("FIELD") && insn instanceof FieldInsnNode fi && member.matches(fi.owner, fi.name, fi.desc)
                  || kind.equals("NEW") && insn.getOpcode() == Opcodes.NEW && insn instanceof TypeInsnNode ti && ti.desc.equals(member.owner())) {
                  return null;
               }
            }
         }

         if (firstMissing == null) {
            firstMissing = target;
         }
      }

      // basta um ponto de injecao que exista (os outros podem ser alternativas)
      return firstMissing;
   }

   /** Classes do jogo (as bibliotecas com/mojang/* que nao estao no jar do jogo ficam sem veredicto). */
   private static boolean isVanilla(String owner) {
      return owner.startsWith("net/minecraft/") || owner.startsWith("com/mojang/");
   }

   private static String lambda(String owner, String name) {
      Map<String, String> table = lambdas;
      if (table == null) {
         table = loadTable();
      }

      return table.get(owner + "." + name);
   }

   private static synchronized Map<String, String> loadTable() {
      if (lambdas != null) {
         return lambdas;
      }

      Map<String, String> table = new HashMap<>();
      try (InputStream in = MixinTargets.class.getResourceAsStream("/neobridge/neoforge-lambdas.tsv")) {
         if (in != null) {
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            for (String line = reader.readLine(); line != null; line = reader.readLine()) {
               String[] cols = line.split("\t");
               if (cols.length == 4) {
                  table.put(cols[0] + "." + cols[1], cols[3]);
               }
            }
         }
      } catch (IOException e) {
         NeoBridge.LOG.warn("Tabela de lambdas do NeoForge ilegivel: {}", e.toString());
      }

      lambdas = table;
      return table;
   }

   private static ClassNode vanilla(String owner) {
      return VANILLA.computeIfAbsent(owner, n -> {
         byte[] bytes = JarPatcher.gameClassBytes(n);
         if (bytes == null) {
            return Optional.empty();
         }

         ClassNode node = new ClassNode();
         new ClassReader(bytes).accept(node, ClassReader.SKIP_DEBUG | ClassReader.SKIP_FRAMES);
         return Optional.of(node);
      }).orElse(null);
   }

   private static Object value(AnnotationNode a, String key) {
      if (a.values != null) {
         for (int i = 0; i + 1 < a.values.size(); i += 2) {
            if (key.equals(a.values.get(i))) {
               return a.values.get(i + 1);
            }
         }
      }

      return null;
   }

   private static void set(AnnotationNode a, String key, Object value) {
      if (a.values == null) {
         a.values = new ArrayList<>();
      }

      for (int i = 0; i + 1 < a.values.size(); i += 2) {
         if (key.equals(a.values.get(i))) {
            a.values.set(i + 1, value);
            return;
         }
      }

      a.values.add(key);
      a.values.add(value);
   }

   /** Seletor de metodo do Mixin: [Ldono;]nome[(descritor)retorno]. */
   record Selector(String owner, String name, String desc) {
      static Selector parse(String text) {
         if (text.isEmpty() || text.indexOf('*') >= 0 || text.indexOf('{') >= 0 || text.startsWith("/") || text.startsWith("@") || text.indexOf(' ') >= 0) {
            return null;
         }

         String owner = null;
         String rest = text;
         int semi = rest.indexOf(';');
         int paren = rest.indexOf('(');
         if (rest.startsWith("L") && semi > 0 && (paren < 0 || semi < paren)) {
            owner = rest.substring(1, semi);
            rest = rest.substring(semi + 1);
         }

         paren = rest.indexOf('(');
         String name = paren >= 0 ? rest.substring(0, paren) : rest;
         String desc = paren >= 0 ? rest.substring(paren) : null;
         return name.isEmpty() || name.indexOf(':') >= 0 ? null : new Selector(owner, name, desc);
      }

      String format() {
         return (this.owner != null ? "L" + this.owner + ";" : "") + this.name + (this.desc != null ? this.desc : "");
      }
   }

   /** Alvo de um @At: Ldono;nome(desc)ret, Ldono;nome:desc ou (NEW) a classe. */
   record Member(String owner, String name, String desc) {
      static Member parse(String text, boolean isNew) {
         if (isNew && !text.contains("(")) {
            String cls = text.startsWith("L") && text.endsWith(";") ? text.substring(1, text.length() - 1) : text;
            return new Member(cls.replace('.', '/'), null, null);
         }

         int semi = text.indexOf(';');
         if (!text.startsWith("L") || semi < 0) {
            return null;
         }

         String owner = text.substring(1, semi);
         String rest = text.substring(semi + 1);
         int colon = rest.indexOf(':');
         int paren = rest.indexOf('(');
         if (colon >= 0) {
            return new Member(owner, rest.substring(0, colon), rest.substring(colon + 1));
         }

         return paren >= 0 ? new Member(owner, rest.substring(0, paren), rest.substring(paren)) : new Member(owner, rest, null);
      }

      boolean matches(String owner, String name, String desc) {
         return this.owner.equals(owner) && (this.name == null || this.name.isEmpty() || this.name.equals(name)) && (this.desc == null || this.desc.equals(desc));
      }
   }
}
