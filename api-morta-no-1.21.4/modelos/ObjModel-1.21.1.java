package net.neoforged.neoforge.client.model.obj;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import net.neoforged.neoforge.client.model.pipeline.QuadBakingVertexConsumer;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * O carregador "neoforge:obj": modelos Wavefront .obj com os materiais do .mtl, como o ObjModel do NeoForge. O Create
 * desenha assim as rodas trituradoras, as rodas de agua, os carris dos comboios, o queimador blaze...; sem isto ficavam
 * invisiveis. Faces de 3 ou 4 vertices, texturas "#nome" do JSON e corte automatico das faces encostadas ao bloco. As
 * partes ("g"/"o") escondem-se pelo isComponentVisible: e assim que o Mekanism monta os tubos e a MekaSuit.
 */
public class ObjModel implements IUnbakedGeometry<ObjModel> {
   private static final Vec2[] DEFAULT_COORDS = {new Vec2(0.0F, 0.0F), new Vec2(0.0F, 1.0F), new Vec2(1.0F, 1.0F), new Vec2(1.0F, 0.0F)};
   private static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
   private final List<Vector3f> positions = new ArrayList<>();
   private final List<Vec2> texCoords = new ArrayList<>();
   private final List<Vector3f> normals = new ArrayList<>();
   private final List<Vector4f> colors = new ArrayList<>();
   private final List<Face> faces = new ArrayList<>();
   private final Set<String> parts = new LinkedHashSet<>();
   private final Set<String> components = new LinkedHashSet<>();
   public final boolean automaticCulling;
   public final boolean shadeQuads;
   public final boolean flipV;
   public final boolean emissiveAmbient;
   @Nullable
   public final String mtlOverride;
   public final ResourceLocation modelLocation;

   private ObjModel(ObjModel.ModelSettings settings) {
      this.modelLocation = settings.modelLocation();
      this.automaticCulling = settings.automaticCulling();
      this.shadeQuads = settings.shadeQuads();
      this.flipV = settings.flipV();
      this.emissiveAmbient = settings.emissiveAmbient();
      this.mtlOverride = settings.mtlOverride();
   }

   public record ModelSettings(
      ResourceLocation modelLocation, boolean automaticCulling, boolean shadeQuads, boolean flipV, boolean emissiveAmbient, @Nullable String mtlOverride
   ) {
   }

   /** Uma face com o material que estava em uso ("usemtl") quando foi declarada; sem material nao se desenha. */
   private record Face(@Nullable ObjMaterial material, int[][] vertices, String group, @Nullable String object) {
   }

   /** O que o NeoForge usa de um material do .mtl. */
   private static final class ObjMaterial {
      Vector4f ambient = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
      Vector4f diffuse = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
      @Nullable
      String texture;
      int tintIndex;
   }

   static ObjModel read(ObjModel.ModelSettings settings) {
      ObjModel model = new ObjModel(settings);
      try {
         model.parse(settings.modelLocation(), settings.mtlOverride() == null ? null : ResourceLocation.parse(settings.mtlOverride()));
      } catch (IOException | RuntimeException e) {
         throw new JsonParseException("Nao foi possivel ler o modelo " + settings.modelLocation() + ": " + e.getMessage(), e);
      }

      return model;
   }

   public Set<String> getRootComponentNames() {
      return Collections.unmodifiableSet(this.parts);
   }

   @Override
   public Set<String> getConfigurableComponentNames() {
      return Collections.unmodifiableSet(this.components);
   }

   private void parse(ResourceLocation model, @Nullable ResourceLocation mtlOverride) throws IOException {
      Map<String, ObjMaterial> library = mtlOverride != null ? materials(mtlOverride) : Map.of();
      ObjMaterial current = null;
      String group = null;
      String object = null;
      boolean objAboveGroup = false;
      try (BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(model)) {
         String[] line;
         while ((line = nextLine(reader)) != null) {
            switch (line[0]) {
               case "mtllib":
                  if (mtlOverride == null) {
                     library = materials(relative(model, line[line.length - 1]));
                  }
                  break;
               case "usemtl":
                  current = library.get(String.join(" ", Arrays.copyOfRange(line, 1, line.length)));
                  break;
               case "v":
                  Vector4f v = vector4(line);
                  this.positions.add(new Vector3f(v.x() / v.w(), v.y() / v.w(), v.z() / v.w()));
                  break;
               case "vt":
                  this.texCoords.add(new Vec2(line.length > 1 ? Float.parseFloat(line[1]) : 0.0F, line.length > 2 ? Float.parseFloat(line[2]) : 0.0F));
                  break;
               case "vn":
                  Vector4f n = vector4(line);
                  this.normals.add(new Vector3f(n.x(), n.y(), n.z()));
                  break;
               case "vc":
                  this.colors.add(vector4(line));
                  break;
               case "f":
                  if (group == null) {
                     group = "";
                     this.parts.add(group);
                  }

                  this.faces.add(new Face(current, this.face(line), group, object));
                  break;
               case "g":
                  if (objAboveGroup) {
                     object = group + "/" + line[1];
                     this.components.add(object);
                  } else {
                     group = line[1];
                     object = null;
                     this.parts.add(group);
                     this.components.add(group);
                  }

                  break;
               case "o":
                  if (!objAboveGroup && group != null) {
                     object = group + "/" + line[1];
                     this.components.add(object);
                  } else {
                     objAboveGroup = true;
                     group = line[1];
                     object = null;
                     this.parts.add(group);
                     this.components.add(group);
                  }

                  // "s" so separa malhas; "l" sao linhas, que nao se desenham
            }
         }
      }
   }

   /** Ficheiros do .mtl ao lado do .obj, como no NeoForge: "nome.mtl" ou um id completo "mod:caminho". */
   private static ResourceLocation relative(ResourceLocation model, String lib) {
      if (lib.contains(":")) {
         return ResourceLocation.parse(lib);
      }

      String path = model.getPath();
      int slash = path.lastIndexOf('/');
      return ResourceLocation.fromNamespaceAndPath(model.getNamespace(), (slash >= 0 ? path.substring(0, slash + 1) : "") + lib);
   }

   private static Map<String, ObjMaterial> materials(ResourceLocation location) throws IOException {
      Map<String, ObjMaterial> out = new HashMap<>();
      ObjMaterial current = null;
      try (BufferedReader reader = Minecraft.getInstance().getResourceManager().openAsReader(location)) {
         String[] line;
         while ((line = nextLine(reader)) != null) {
            if (line[0].equals("newmtl")) {
               current = new ObjMaterial();
               out.put(String.join(" ", Arrays.copyOfRange(line, 1, line.length)), current);
            } else if (current != null) {
               switch (line[0]) {
                  case "Ka" -> current.ambient = vector4(line);
                  case "Kd" -> current.diffuse = vector4(line);
                  case "map_Kd" -> current.texture = line[line.length - 1];
                  case "forge_TintIndex", "neoforge_TintIndex" -> current.tintIndex = Integer.parseInt(line[1]);
               }
            }
         }
      }

      return out;
   }

   /** Linha seguinte ja partida, sem comentarios ("#" so no inicio: "map_Kd #textura" e uma textura do JSON). */
   @Nullable
   private static String[] nextLine(BufferedReader reader) throws IOException {
      String line;
      while ((line = reader.readLine()) != null) {
         if (line.startsWith("#")) {
            continue;
         }

         StringBuilder text = new StringBuilder();
         while (line != null && line.endsWith("\\")) {
            text.append(line, 0, line.length() - 1).append(' ');
            line = reader.readLine();
            if (line != null && line.startsWith("#")) {
               line = null;
            }
         }

         if (line != null) {
            text.append(line);
         }

         String[] parts = Arrays.stream(text.toString().split("[\t ]+")).filter(s -> !s.isEmpty()).toArray(String[]::new);
         if (parts.length > 0) {
            return parts;
         }
      }

      return null;
   }

   private static Vector4f vector4(String[] line) {
      return new Vector4f(
         line.length > 1 ? Float.parseFloat(line[1]) : 0.0F,
         line.length > 2 ? Float.parseFloat(line[2]) : 0.0F,
         line.length > 3 ? Float.parseFloat(line[3]) : 0.0F,
         line.length > 4 ? Float.parseFloat(line[4]) : 1.0F
      );
   }

   /** "f v/vt/vn ...": indices a comecar em 1, ou negativos a contar do fim; vazios ficam -1. */
   private int[][] face(String[] line) {
      List<?>[] lists = {this.positions, this.texCoords, this.normals, this.colors};
      int[][] vertices = new int[line.length - 1][];
      for (int i = 0; i < vertices.length; i++) {
         String[] parts = line[i + 1].split("/");
         int[] vertex = new int[Math.min(parts.length, 4)];
         for (int k = 0; k < vertex.length; k++) {
            int n = parts[k].isEmpty() ? 0 : Integer.parseInt(parts[k]);
            vertex[k] = n < 0 ? lists[k].size() + n : n - 1;
         }

         vertices[i] = vertex;
      }

      return vertices;
   }

   @Override
   public BakedModel bake(
      IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides
   ) {
      List<BakedQuad> unculled = new ArrayList<>();
      Map<Direction, List<BakedQuad>> culled = new EnumMap<>(Direction.class);
      for (Direction direction : Direction.values()) {
         culled.put(direction, new ArrayList<>());
      }

      Transformation root = context.getRootTransform();
      Transformation transform = isIdentity(root) ? modelState.getRotation() : modelState.getRotation().compose(root);
      // a transformacao vem com a origem no centro do bloco; as coordenadas do .obj tem-na no canto
      Matrix4f matrix = isIdentity(transform) ? null : new Matrix4f().translation(0.5F, 0.5F, 0.5F).mul(transform.getMatrix()).translate(-0.5F, -0.5F, -0.5F);
      Matrix3f normalMatrix = matrix == null ? null : new Matrix3f(matrix).invert().transpose();
      Map<ObjMaterial, TextureAtlasSprite> sprites = new HashMap<>();
      QuadBakingVertexConsumer quadBaker = new QuadBakingVertexConsumer();
      for (Face face : this.faces) {
         if (face.material() != null && face.vertices().length > 0 && context.isComponentVisible(face.group(), true)
            && (face.object() == null || context.isComponentVisible(face.object(), true))) {
            TextureAtlasSprite sprite = sprites.computeIfAbsent(face.material(), m -> spriteGetter.apply(material(m.texture, context)));
            Direction cull = this.quad(quadBaker, face, sprite, matrix, normalMatrix);
            BakedQuad quad = quadBaker.bakeQuad();
            if (cull == null) {
               unculled.add(quad);
            } else {
               culled.get(cull).add(quad);
            }
         }
      }

      return new SimpleBakedModel(
         unculled,
         culled,
         context.useAmbientOcclusion(),
         context.useBlockLight(),
         context.isGui3d(),
         spriteGetter.apply(context.getMaterial("particle")),
         context.getTransforms(),
         overrides
      );
   }

   private static boolean isIdentity(Transformation transform) {
      return transform == Transformation.identity() || transform.equals(Transformation.identity());
   }

   /** UnbakedGeometryHelper.resolveDirtyMaterial do NeoForge: "#nome" e uma textura do JSON; o resto um caminho. */
   private static Material material(@Nullable String texture, IGeometryBakingContext context) {
      if (texture == null) {
         return new Material(TextureAtlas.LOCATION_BLOCKS, MissingTextureAtlasSprite.getLocation());
      }

      if (texture.startsWith("#")) {
         return context.getMaterial(texture.substring(1));
      }

      ResourceLocation location = ResourceLocation.parse(texture);
      String path = location.getPath();
      if (path.startsWith("textures/")) {
         path = path.substring("textures/".length());
      }

      if (path.endsWith(".png")) {
         path = path.substring(0, path.length() - ".png".length());
      }

      return new Material(TextureAtlas.LOCATION_BLOCKS, ResourceLocation.fromNamespaceAndPath(location.getNamespace(), path));
   }

   /** Monta o quad (triangulos repetem o ultimo vertice) e devolve a face do bloco onde encosta, para o corte. */
   @Nullable
   private Direction quad(
      QuadBakingVertexConsumer out, Face face, TextureAtlasSprite sprite, @Nullable Matrix4f matrix, @Nullable Matrix3f normalMatrix
   ) {
      int[][] indices = face.vertices();
      ObjMaterial mat = face.material();
      boolean recalculateNormal = false;
      for (int[] index : indices) {
         recalculateNormal |= index.length < 3 || index[2] < 0 || index[2] >= this.normals.size();
      }

      Vector3f faceNormal = new Vector3f();
      if (recalculateNormal && indices.length >= 3) {
         Vector3f a = this.positions.get(indices[0][0]);
         Vector3f ab = new Vector3f(this.positions.get(indices[1][0])).sub(a);
         Vector3f ac = new Vector3f(this.positions.get(indices[2][0])).sub(a);
         faceNormal = ab.cross(ac).normalize();
      }

      out.setSprite(sprite);
      out.setTintIndex(mat.tintIndex);
      int light = 0;
      if (this.emissiveAmbient) {
         int fakeLight = (int)((mat.ambient.x() + mat.ambient.y() + mat.ambient.z()) * 15.0F / 3.0F);
         light = LightTexture.pack(fakeLight, fakeLight);
         out.setShade(fakeLight == 0 && this.shadeQuads);
      } else {
         out.setShade(this.shadeQuads);
      }

      Vector4f[] pos = new Vector4f[4];
      Vector3f[] norm = new Vector3f[4];
      for (int i = 0; i < 4; i++) {
         int[] index = indices[Math.min(i, indices.length - 1)];
         Vector4f position = new Vector4f(this.positions.get(index[0]), 1.0F);
         Vec2 uv = index.length >= 2 && index[1] >= 0 && index[1] < this.texCoords.size() ? this.texCoords.get(index[1]) : DEFAULT_COORDS[i];
         Vector3f normal = new Vector3f(recalculateNormal ? faceNormal : this.normals.get(index[2]));
         Vector4f color = index.length >= 4 && index[3] >= 0 && index[3] < this.colors.size() ? this.colors.get(index[3]) : WHITE;
         if (matrix != null) {
            matrix.transform(position);
            normalMatrix.transform(normal).normalize();
         }

         out.addVertex(position.x(), position.y(), position.z());
         out.setColor(color.x() * mat.diffuse.x(), color.y() * mat.diffuse.y(), color.z() * mat.diffuse.z(), color.w() * mat.diffuse.w());
         out.setUv(sprite.getU(uv.x), sprite.getV(this.flipV ? 1.0F - uv.y : uv.y));
         out.setLight(light);
         out.setNormal(normal.x(), normal.y(), normal.z());
         if (i == 0) {
            out.setDirection(Direction.getNearest(normal.x(), normal.y(), normal.z()));
         }

         pos[i] = position;
         norm[i] = normal;
      }

      if (!this.automaticCulling) {
         return null;
      }

      if (all(pos, 0, 0.0F) && norm[0].x() < 0.0F) {
         return Direction.WEST;
      } else if (all(pos, 0, 1.0F) && norm[0].x() > 0.0F) {
         return Direction.EAST;
      } else if (all(pos, 2, 0.0F) && norm[0].z() < 0.0F) {
         return Direction.NORTH;
      } else if (all(pos, 2, 1.0F) && norm[0].z() > 0.0F) {
         return Direction.SOUTH;
      } else if (all(pos, 1, 0.0F) && norm[0].y() < 0.0F) {
         return Direction.DOWN;
      } else {
         return all(pos, 1, 1.0F) && norm[0].y() > 0.0F ? Direction.UP : null;
      }
   }

   private static boolean all(Vector4f[] pos, int axis, float value) {
      for (Vector4f p : pos) {
         if (!Mth.equal(p.get(axis), value)) {
            return false;
         }
      }

      return true;
   }
}
