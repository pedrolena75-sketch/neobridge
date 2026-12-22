package net.neoforged.neoforge.common.data;

import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CompletableFuture;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public abstract class LanguageProvider implements DataProvider {
   private final Map<String, String> data = new TreeMap<>();
   private final String modid;
   private final String locale;

   public LanguageProvider(PackOutput output, String modid, String locale) {
      this.modid = modid;
      this.locale = locale;
   }

   protected abstract void addTranslations();

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }

   @Override
   public String getName() {
      return "Languages: " + this.locale + " for mod: " + this.modid;
   }

   public void add(Block key, String name) {
      this.add(key.getDescriptionId(), name);
   }

   public void add(Item key, String name) {
      this.add(key.getDescriptionId(), name);
   }

   public void add(String key, String value) {
      this.data.put(key, value);
   }

   public void addBlock(java.util.function.Supplier<? extends Block> key, String name) {
      this.add(key.get(), name);
   }

   public void addItem(java.util.function.Supplier<? extends Item> key, String name) {
      this.add(key.get(), name);
   }

   public void addEntityType(java.util.function.Supplier<? extends net.minecraft.world.entity.EntityType<?>> key, String name) {
      this.add(key.get().getDescriptionId(), name);
   }
}
