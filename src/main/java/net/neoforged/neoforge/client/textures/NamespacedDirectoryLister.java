/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.textures;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.client.renderer.texture.atlas.SpriteSourceType;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Como o "directory" do vanilla, mas so num namespace. */
public record NamespacedDirectoryLister(String namespace, String sourcePath, String idPrefix) implements SpriteSource {
   private static final MapCodec<NamespacedDirectoryLister> CODEC = RecordCodecBuilder.mapCodec(
      i -> i.group(
            Codec.STRING.fieldOf("namespace").forGetter(NamespacedDirectoryLister::namespace),
            Codec.STRING.fieldOf("source").forGetter(NamespacedDirectoryLister::sourcePath),
            Codec.STRING.fieldOf("prefix").forGetter(NamespacedDirectoryLister::idPrefix)
         )
         .apply(i, NamespacedDirectoryLister::new)
   );
   public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("neoforge", "namespaced_directory");
   public static final SpriteSourceType TYPE = new SpriteSourceType(CODEC);

   @Override
   public void run(ResourceManager manager, SpriteSource.Output output) {
      FileToIdConverter files = new FileToIdConverter("textures/" + this.sourcePath, ".png");
      files.listMatchingResources(manager).forEach((path, resource) -> {
         if (path.getNamespace().equals(this.namespace)) {
            output.add(files.fileToId(path).withPrefix(this.idPrefix), resource);
         }
      });
   }

   @Override
   public SpriteSourceType type() {
      return TYPE;
   }
}
