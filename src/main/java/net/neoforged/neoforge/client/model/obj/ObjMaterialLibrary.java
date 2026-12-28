package net.neoforged.neoforge.client.model.obj;

public class ObjMaterialLibrary {
   public static final net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary EMPTY = new net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary();
   java.util.Map<java.lang.String, net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material> materials;
   private ObjMaterialLibrary() {
      this.materials = new java.util.HashMap<>();
   }
   public ObjMaterialLibrary(net.neoforged.neoforge.client.model.obj.ObjTokenizer p0) {
      this.materials = new java.util.HashMap<>();
   }
   public net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material getMaterial(java.lang.String p0) {
      return (net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material.class, this, ObjMaterialLibrary.class, "net/neoforged/neoforge/client/model/obj/ObjMaterialLibrary", "getMaterial");
   }

   public static class Material {
      public java.lang.String name;
      public org.joml.Vector4f ambientColor = new org.joml.Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
      public java.lang.String ambientColorMap;
      public org.joml.Vector4f diffuseColor = new org.joml.Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
      public java.lang.String diffuseColorMap;
      public org.joml.Vector4f specularColor = new org.joml.Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
      public float specularHighlight;
      public java.lang.String specularColorMap;
      public float dissolve = 1.0F;
      public float transparency;
      public int diffuseTintIndex = -1;
      public Material(java.lang.String p0) {
         this.name = p0;
      }
   }
}
