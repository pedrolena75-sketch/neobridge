package net.neoforged.neoforge.client.model.obj;

public class ObjMaterialLibrary {
   public static final net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary EMPTY = null;
   java.util.Map<java.lang.String, net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material> materials;
   private ObjMaterialLibrary() {
      this.materials = null;
   }
   public ObjMaterialLibrary(net.neoforged.neoforge.client.model.obj.ObjTokenizer p0) {
      this.materials = null;
   }
   public net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material getMaterial(java.lang.String p0) {
      return (net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.obj.ObjMaterialLibrary.Material.class, this, ObjMaterialLibrary.class, "net/neoforged/neoforge/client/model/obj/ObjMaterialLibrary", "getMaterial");
   }

   public static class Material {
      public java.lang.String name;
      public org.joml.Vector4f ambientColor;
      public java.lang.String ambientColorMap;
      public org.joml.Vector4f diffuseColor;
      public java.lang.String diffuseColorMap;
      public org.joml.Vector4f specularColor;
      public float specularHighlight;
      public java.lang.String specularColorMap;
      public float dissolve;
      public float transparency;
      public int diffuseTintIndex;
      public Material(java.lang.String p0) {
         this.name = p0;
      }
   }
}
