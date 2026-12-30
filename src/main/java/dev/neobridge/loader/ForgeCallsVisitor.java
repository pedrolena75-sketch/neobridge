package dev.neobridge.loader;

import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

/** Aponta para o ForgeCalls as chamadas que no NeoForge respondem outro tipo. Recebe a classe ja com os nomes trocados. */
final class ForgeCallsVisitor extends ClassVisitor {
   private static final String CALLS = "dev/neobridge/compat/ForgeCalls";
   private static final String BUS = "net/neoforged/bus/api/IEventBus";
   private static final String EVENT = "Lnet/neoforged/bus/api/Event;";
   private static final String RESULT = "Lnet/neoforged/bus/api/Event$Result;";
   private static final String CONTEXT = "Lnet/neoforged/neoforge/common/conditions/ICondition$IContext;";
   private static final String OLD_TEST = "(" + CONTEXT + "Lcom/mojang/serialization/DynamicOps;)Z";
   private static final String NEW_TEST = "(" + CONTEXT + ")Z";
   private static final String STAGE = "net/neoforged/neoforge/client/event/RenderLevelStageEvent";
   private String name;
   private boolean isInterface;
   private boolean oldTest;
   private boolean newTest;

   ForgeCallsVisitor(ClassVisitor next) {
      super(Opcodes.ASM9, next);
   }

   @Override
   public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
      this.name = name;
      this.isInterface = (access & Opcodes.ACC_INTERFACE) != 0;
      super.visit(version, access, name, signature, superName, interfaces);
   }

   @Override
   public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
      if (name.equals("test") && (access & (Opcodes.ACC_STATIC | Opcodes.ACC_ABSTRACT)) == 0) {
         this.oldTest |= desc.equals(OLD_TEST);
         this.newTest |= desc.equals(NEW_TEST);
      }

      return new MethodVisitor(Opcodes.ASM9, super.visitMethod(access, name, desc, signature, exceptions)) {
         @Override
         public void visitMethodInsn(int opcode, String owner, String name, String desc, boolean itf) {
            if (opcode == Opcodes.INVOKEINTERFACE && owner.equals(BUS) && name.equals("post") && desc.equals("(" + EVENT + ")Z")) {
               super.visitMethodInsn(Opcodes.INVOKESTATIC, CALLS, "post", "(L" + BUS + ";" + EVENT + ")Z", false);
            } else if (opcode == Opcodes.INVOKEVIRTUAL && name.equals("getResult") && desc.equals("()" + RESULT)) {
               super.visitMethodInsn(Opcodes.INVOKESTATIC, CALLS, "getResult", "(" + EVENT + ")" + RESULT, false);
            } else if (opcode == Opcodes.INVOKEVIRTUAL && name.equals("setResult") && desc.equals("(" + RESULT + ")V")) {
               super.visitMethodInsn(Opcodes.INVOKESTATIC, CALLS, "setResult", "(" + EVENT + RESULT + ")V", false);
            } else if (owner.equals(STAGE) && name.equals("getPoseStack") && desc.equals("()Lorg/joml/Matrix4f;")) {
               super.visitMethodInsn(opcode, owner, "getModelViewMatrix", desc, itf);
            } else if (owner.equals(STAGE) && name.equals("getPartialTick") && desc.equals("()F")) {
               super.visitMethodInsn(opcode, owner, "neobridge$partialTick", desc, itf);
            } else if (owner.equals("net/neoforged/neoforge/fluids/FluidUtil") && name.equals("getFluidHandler") && desc.endsWith("/LazyOptional;")) {
               super.visitMethodInsn(opcode, owner, "neobridge$lazyFluidHandler", desc, itf);
            } else {
               super.visitMethodInsn(opcode, owner, name, desc, itf);
            }
         }
      };
   }

   /** Uma condicao do Forge so traz o test de dois argumentos: ganha o de um, que e o que o NeoBridge chama. */
   @Override
   public void visitEnd() {
      if (this.oldTest && !this.newTest) {
         MethodVisitor mv = super.visitMethod(Opcodes.ACC_PUBLIC, "test", NEW_TEST, null, null);
         mv.visitCode();
         mv.visitVarInsn(Opcodes.ALOAD, 0);
         mv.visitVarInsn(Opcodes.ALOAD, 1);
         mv.visitFieldInsn(Opcodes.GETSTATIC, "com/mojang/serialization/JsonOps", "INSTANCE", "Lcom/mojang/serialization/JsonOps;");
         mv.visitMethodInsn(this.isInterface ? Opcodes.INVOKEINTERFACE : Opcodes.INVOKEVIRTUAL, this.name, "test", OLD_TEST, this.isInterface);
         mv.visitInsn(Opcodes.IRETURN);
         mv.visitMaxs(3, 2);
         mv.visitEnd();
      }

      super.visitEnd();
   }
}
