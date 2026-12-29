package net.neoforged.neoforge.client.gui;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.booleans.BooleanConsumer;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractContainerWidget;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.data.models.blockstates.PropertyDispatch;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.TranslatableEnum;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Ecra de configuracao de um mod: um botao por ficheiro de config, e dentro de cada um todos os valores para mudar. */
public final class ConfigurationScreen extends OptionsSubScreen {
   private static final Logger LOG = LoggerFactory.getLogger("NeoBridge");
   private static final String TEXT = "neoforge.configuration.uitext.";
   private static final int INVALID = 0xFF5555;
   private static final int VALID = 0xE0E0E0;
   public static final Component CRUMB_SEPARATOR = text("crumb_separator").withStyle(ChatFormatting.GOLD);
   public static final Component TOOLTIP_CANNOT_EDIT_THIS_WHILE_ONLINE = text("notonline").withStyle(ChatFormatting.RED);
   public static final Component TOOLTIP_CANNOT_EDIT_THIS_WHILE_OPEN_TO_LAN = text("notlan").withStyle(ChatFormatting.RED);
   public static final Component TOOLTIP_CANNOT_EDIT_NOT_LOADED = text("notloaded").withStyle(ChatFormatting.RED);
   public static final Component NEW_LIST_ELEMENT = text("newlistelement");
   public static final Component MOVE_LIST_ELEMENT_UP = text("listelementup");
   public static final Component MOVE_LIST_ELEMENT_DOWN = text("listelementdown");
   public static final Component REMOVE_LIST_ELEMENT = text("listelementremove");
   public static final Component UNSUPPORTED_ELEMENT = text("unsupportedelement").withStyle(ChatFormatting.RED);
   public static final Component LONG_STRING = text("longstring").withStyle(ChatFormatting.RED);
   public static final Component GAME_RESTART_TITLE = text("restart.game.title");
   public static final Component GAME_RESTART_MESSAGE = text("restart.game.text");
   public static final Component GAME_RESTART_YES = Component.translatable("menu.quit");
   public static final Component SERVER_RESTART_TITLE = text("restart.server.title");
   public static final Component SERVER_RESTART_MESSAGE = text("restart.server.text");
   public static final Component RETURN_TO_MENU = Component.translatable("menu.returnToMenu");
   public static final Component SAVING_LEVEL = Component.translatable("menu.savingLevel");
   public static final Component RESTART_NO = text("restart.return");
   public static final Component RESTART_NO_TOOLTIP = text("restart.return.tooltip").withStyle(ChatFormatting.RED);
   public static final Component UNDO = text("undo");
   public static final Component UNDO_TOOLTIP = text("undo.tooltip");
   public static final Component RESET = text("reset");
   public static final Component RESET_TOOLTIP = text("reset.tooltip");
   public static final int BIG_BUTTON_WIDTH = 310;
   protected static final TranslationChecker translationChecker = new TranslationChecker();

   protected final ModContainer mod;
   private final PropertyDispatch.QuadFunction<ConfigurationScreen, ModConfig.Type, ModConfig, Component, Screen> sectionScreen;
   public ModConfigSpec.RestartType needsRestart = ModConfigSpec.RestartType.NONE;

   public ConfigurationScreen(ModContainer mod, Screen parent) {
      this(mod, parent, ConfigurationSectionScreen::new);
   }

   public ConfigurationScreen(ModContainer mod, Screen parent, ConfigurationSectionScreen.Filter filter) {
      this(mod, parent, (screen, type, config, title) -> new ConfigurationSectionScreen(screen, type, config, title, filter));
   }

   public ConfigurationScreen(
      ModContainer mod, Screen parent, PropertyDispatch.QuadFunction<ConfigurationScreen, ModConfig.Type, ModConfig, Component, Screen> sectionScreen
   ) {
      super(parent, Minecraft.getInstance().options, title(mod));
      this.mod = mod;
      this.sectionScreen = sectionScreen;
   }

   private static MutableComponent text(String key, Object... args) {
      return Component.translatable(TEXT + key, args);
   }

   private static Component title(ModContainer mod) {
      String key = mod.getModId() + ".configuration.title";
      return I18n.exists(key) ? Component.translatable(key) : text("title", mod.neobridge$displayName());
   }

   /** Um nome que se le, para as chaves sem traducao: maxEnergyPerTick da Max Energy Per Tick. */
   private static String readable(String key) {
      String spaced = key.replaceAll("[_\\-.]+", " ").replaceAll("(?<=[a-z0-9])(?=[A-Z])", " ").trim();
      StringBuilder out = new StringBuilder();
      for (String word : spaced.split(" +")) {
         out.append(out.isEmpty() ? "" : " ").append(word.isEmpty() ? word : word.substring(0, 1).toUpperCase(Locale.ROOT) + word.substring(1));
      }

      return out.toString();
   }

   private static Component valueText(Object value) {
      if (value instanceof Boolean on) {
         return on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
      }

      return value instanceof TranslatableEnum named ? named.getTranslatedName() : Component.literal(value instanceof Enum<?> e ? e.name() : String.valueOf(value));
   }

   @Override
   protected void addOptions() {
      boolean any = false;
      for (ModConfig.Type type : ModConfig.Type.values()) {
         for (ModConfig config : this.mod.neobridge$configs()) {
            if (config.getType() != type || config.getSpec() instanceof ModConfigSpec spec && spec.isEmpty()) {
               continue;
            }

            any = true;
            Component name = this.translatableConfig(config, "", type.extension());
            Component blocked = this.blocked(config);
            Button button = Button.builder(name, b -> this.open(type, config, name)).width(BIG_BUTTON_WIDTH).build();
            button.active = blocked == null;
            button.setTooltip(Tooltip.create(blocked == null ? Component.literal(config.getFileName()) : blocked));
            this.list.addSmall(button, null);
         }
      }

      if (!any) {
         this.list.addSmall(new StringWidget(BIG_BUTTON_WIDTH, 20, text("noconfig"), this.font), null);
      }
   }

   /** Os configs de servidor vivem no mundo: so se mudam com ele aberto, e por quem o tem. */
   private Component blocked(ModConfig config) {
      if (config.getType() != ModConfig.Type.SERVER) {
         return null;
      } else if (this.minecraft.level == null) {
         return TOOLTIP_CANNOT_EDIT_NOT_LOADED;
      } else if (this.minecraft.getSingleplayerServer() == null) {
         return TOOLTIP_CANNOT_EDIT_THIS_WHILE_ONLINE;
      }

      return this.minecraft.getSingleplayerServer().isPublished() ? TOOLTIP_CANNOT_EDIT_THIS_WHILE_OPEN_TO_LAN : null;
   }

   private void open(ModConfig.Type type, ModConfig config, Component name) {
      if (config.getSpec() instanceof ModConfigSpec) {
         this.minecraft.setScreen(this.sectionScreen.apply(this, type, config, name));
      } else if (Files.exists(config.getFullPath())) {
         Util.getPlatform().openFile(config.getFullPath().toFile());
      }
   }

   public Component translatableConfig(ModConfig config, String suffix, String fallback) {
      String file = config.getFileName().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", ".").replaceAll("^\\.|\\.$", "");
      String key = config.getModId() + ".configuration.section." + file + suffix;
      return I18n.exists(key) ? Component.translatable(key, this.mod.neobridge$displayName()) : text("type." + fallback, config.getFileName());
   }

   @Override
   public void onClose() {
      translationChecker.finish();
      ModConfigSpec.RestartType restart = this.needsRestart;
      this.needsRestart = ModConfigSpec.RestartType.NONE;
      if (restart == ModConfigSpec.RestartType.GAME) {
         this.ask(GAME_RESTART_TITLE, GAME_RESTART_MESSAGE, GAME_RESTART_YES, this.minecraft::stop);
      } else if (restart == ModConfigSpec.RestartType.WORLD && this.minecraft.level != null) {
         this.ask(SERVER_RESTART_TITLE, SERVER_RESTART_MESSAGE, this.minecraft.isLocalServer() ? RETURN_TO_MENU : CommonComponents.GUI_DISCONNECT, this::leaveWorld);
      } else {
         super.onClose();
      }
   }

   private void ask(Component title, Component message, Component yes, Runnable restart) {
      this.minecraft.setScreen(new TooltipConfirmScreen(ok -> {
         if (ok) {
            restart.run();
         } else {
            super.onClose();
         }
      }, title, message, yes, RESTART_NO));
   }

   private void leaveWorld() {
      boolean local = this.minecraft.isLocalServer();
      this.minecraft.level.disconnect();
      if (local) {
         this.minecraft.disconnect(new GenericMessageScreen(SAVING_LEVEL));
      } else {
         this.minecraft.disconnect();
      }

      this.minecraft.setScreen(new TitleScreen());
   }

   private static final class TooltipConfirmScreen extends ConfirmScreen {
      private TooltipConfirmScreen(BooleanConsumer callback, Component title, Component message, Component yes, Component no) {
         super(callback, title, message, yes, no);
      }

      @Override
      protected void addExitButton(Button button) {
         if (button.getMessage() == this.noButton) {
            button.setTooltip(Tooltip.create(RESTART_NO_TOOLTIP));
         }

         super.addExitButton(button);
      }
   }

   /** Junta as chaves sem traducao e escreve-as de uma vez no log, para quem faz o mod. */
   public static class TranslationChecker {
      private final Set<String> missing = new TreeSet<>();

      public String check(String key) {
         if (!I18n.exists(key)) {
            this.missing.add(key);
         }

         return key;
      }

      public String check(String key, String fallback) {
         return I18n.exists(key) ? key : this.check(fallback);
      }

      public boolean existsWithFallback(String key) {
         if (I18n.exists(key)) {
            return true;
         }

         this.missing.add(key);
         return false;
      }

      public Component optional(Component text, String key, ChatFormatting... style) {
         return I18n.exists(key) ? Component.empty().append(text).append(Component.translatable(key).withStyle(style)) : text;
      }

      public void finish() {
         if (!this.missing.isEmpty()) {
            LOG.debug("Configs sem traducao: {}", String.join(", ", this.missing));
            this.missing.clear();
         }
      }
   }

   public static final class UndoManager {
      private final Deque<List<Step<?>>> undos = new ArrayDeque<>();
      private final Deque<List<Step<?>>> redos = new ArrayDeque<>();

      public record Step<T>(Consumer<T> run, T newValue, Consumer<T> undo, T oldValue) {
         private void apply() {
            this.run.accept(this.newValue);
         }

         private void revert() {
            this.undo.accept(this.oldValue);
         }
      }

      public void undo() {
         if (this.canUndo()) {
            List<Step<?>> steps = this.undos.pop();
            for (int i = steps.size() - 1; i >= 0; i--) {
               steps.get(i).revert();
            }

            this.redos.push(steps);
         }
      }

      public void redo() {
         if (this.canRedo()) {
            List<Step<?>> steps = this.redos.pop();
            steps.forEach(Step::apply);
            this.undos.push(steps);
         }
      }

      public <T> Step<T> step(Consumer<T> run, T newValue, Consumer<T> undo, T oldValue) {
         return new Step<>(run, newValue, undo, oldValue);
      }

      public <T> void add(Consumer<T> run, T newValue, Consumer<T> undo, T oldValue) {
         this.add(this.step(run, newValue, undo, oldValue));
      }

      public <T> void addNoExecute(Consumer<T> run, T newValue, Consumer<T> undo, T oldValue) {
         this.record(List.of(this.step(run, newValue, undo, oldValue)));
      }

      public void add(Step<?>... steps) {
         this.add(Arrays.asList(steps));
      }

      public void add(List<Step<?>> steps) {
         if (!steps.isEmpty()) {
            steps.forEach(Step::apply);
            this.record(List.copyOf(steps));
         }
      }

      private void record(List<Step<?>> steps) {
         this.undos.push(steps);
         this.redos.clear();
      }

      public boolean canUndo() {
         return !this.undos.isEmpty();
      }

      public boolean canRedo() {
         return !this.redos.isEmpty();
      }
   }

   /** Os valores de um config, ou de uma seccao dele. */
   public static class ConfigurationSectionScreen extends OptionsSubScreen {
      protected static final long MAX_SLIDER_SIZE = 256L;
      protected final Context context;
      protected boolean changed;
      protected ModConfigSpec.RestartType needsRestart = ModConfigSpec.RestartType.NONE;
      protected final Map<String, ConfigurationSectionScreen> sectionCache = new HashMap<>();
      protected Button undoButton;
      protected Button resetButton;
      protected final Button doneButton = Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).width(Button.SMALL_WIDTH).build();
      protected final UndoManager undoManager = new UndoManager();

      public ConfigurationSectionScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title) {
         this(parent, type, config, title, (context, key, element) -> element);
      }

      public ConfigurationSectionScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title, Filter filter) {
         this(Context.top(config.getModId(), parent, config, filter), title);
      }

      public ConfigurationSectionScreen(
         Context parentContext, Screen parent, Map<String, Object> valueSpecs, String key, Set<? extends UnmodifiableConfig.Entry> entries, Component title
      ) {
         this(Context.section(parentContext, parent, entries, valueSpecs, key), Component.empty().append(parent.getTitle()).append(CRUMB_SEPARATOR).append(title));
      }

      protected ConfigurationSectionScreen(Context context, Component title) {
         super(context.parent, Minecraft.getInstance().options, title);
         this.context = context;
      }

      public record Context(
         String modId,
         Screen parent,
         ModConfig modConfig,
         ModConfigSpec modSpec,
         Set<? extends UnmodifiableConfig.Entry> entries,
         Map<String, Object> valueSpecs,
         List<String> keylist,
         Filter filter
      ) {
         public static Context top(String modId, Screen parent, ModConfig config, Filter filter) {
            ModConfigSpec spec = (ModConfigSpec)config.getSpec();
            return new Context(modId, parent, config, spec, spec.getValues().entrySet(), spec.getSpec().valueMap(), List.of(), filter);
         }

         public static Context section(
            Context parentContext, Screen parent, Set<? extends UnmodifiableConfig.Entry> entries, Map<String, Object> valueSpecs, String key
         ) {
            return new Context(
               parentContext.modId, parent, parentContext.modConfig, parentContext.modSpec, entries, valueSpecs, parentContext.path(key), parentContext.filter
            );
         }

         public static Context list(Context parentContext, Screen parent) {
            return new Context(
               parentContext.modId, parent, parentContext.modConfig, parentContext.modSpec, Set.of(), Map.of(), parentContext.keylist, parentContext.filter
            );
         }

         private List<String> path(String key) {
            List<String> path = new ArrayList<>(this.keylist);
            path.add(key);
            return List.copyOf(path);
         }
      }

      public record Element(Component name, Component tooltip, AbstractWidget widget, OptionInstance<?> option, boolean undoable) {
         public Element(Component name, Component tooltip, AbstractWidget widget) {
            this(name, tooltip, widget, null, true);
         }

         public Element(Component name, Component tooltip, AbstractWidget widget, boolean undoable) {
            this(name, tooltip, widget, null, undoable);
         }

         public Element(Component name, Component tooltip, OptionInstance<?> option) {
            this(name, tooltip, null, option, true);
         }

         public Element(Component name, Component tooltip, OptionInstance<?> option, boolean undoable) {
            this(name, tooltip, null, option, undoable);
         }

         public AbstractWidget getWidget(Options options) {
            return this.widget != null ? this.widget : this.option.createButton(options);
         }

         public Object any() {
            return this.widget != null ? this.widget : this.option;
         }
      }

      /** Muda ou esconde (null) uma linha. */
      public interface Filter {
         Element filterEntry(Context context, String key, Element original);
      }

      /** Botao que roda pelos valores e so mostra o valor, porque o nome ja esta ao lado. */
      public record Custom<T>(List<T> values) implements OptionInstance.ValueSet<T> {
         public static final Custom<Boolean> BOOLEAN_VALUES_NO_PREFIX = new Custom<>(ImmutableList.of(Boolean.TRUE, Boolean.FALSE));

         @Override
         public Function<OptionInstance<T>, AbstractWidget> createButton(
            OptionInstance.TooltipSupplier<T> tooltip, Options options, int x, int y, int width, Consumer<T> onChanged
         ) {
            return option -> CycleButton.builder(option.toString)
               .withValues(this.values)
               .withTooltip(tooltip)
               .displayOnlyValue()
               .withInitialValue(option.get())
               .create(x, y, width, 20, option.caption, (button, value) -> {
                  option.set(value);
                  onChanged.accept(value);
               });
         }

         @Override
         public Optional<T> validateValue(T value) {
            return this.values.contains(value) ? Optional.of(value) : Optional.empty();
         }

         @Override
         public Codec<T> codec() {
            return Codec.INT.xmap(this.values::get, this.values::indexOf);
         }
      }

      protected ModConfigSpec.ValueSpec getValueSpec(String key) {
         return this.context.valueSpecs.get(key) instanceof ModConfigSpec.ValueSpec spec ? spec : null;
      }

      protected String getTranslationKey(String key) {
         ModConfigSpec.ValueSpec spec = this.getValueSpec(key);
         String own = spec != null ? spec.getTranslationKey() : this.context.modSpec.getLevelTranslationKey(this.context.path(key));
         return own != null ? own : this.context.modId + ".configuration." + key;
      }

      protected MutableComponent getTranslationComponent(String key) {
         String translation = this.getTranslationKey(key);
         return translationChecker.existsWithFallback(translation) ? Component.translatable(translation) : Component.literal(readable(key));
      }

      protected String getComment(String key) {
         ModConfigSpec.ValueSpec spec = this.getValueSpec(key);
         return spec != null ? spec.getComment() : this.context.modSpec.getLevelComment(this.context.path(key));
      }

      protected <T> OptionInstance.TooltipSupplier<T> getTooltip(String key, ModConfigSpec.Range<?> range) {
         return OptionInstance.cachedConstantTooltip(this.getTooltipComponent(key, range));
      }

      protected Component getTooltipComponent(String key, ModConfigSpec.Range<?> range) {
         MutableComponent tooltip = Component.empty().append(this.getTranslationComponent(key).withStyle(ChatFormatting.BOLD));
         String translated = this.getTranslationKey(key) + ".tooltip";
         String comment = this.getComment(key);
         if (I18n.exists(translated)) {
            tooltip.append("\n").append(Component.translatable(translated));
            if (range != null) {
               tooltip.append("\n").append(text("rangetooltip", range).withStyle(ChatFormatting.GRAY));
            }
         } else if (comment != null && !comment.isBlank()) {
            // o comentario do ficheiro ja diz o intervalo
            tooltip.append("\n").append(comment.strip());
         }

         return tooltip;
      }

      protected void onChanged(String key) {
         this.changed = true;
         ModConfigSpec.ValueSpec spec = this.getValueSpec(key);
         if (spec != null) {
            this.needsRestart = this.needsRestart.with(spec.restartType());
         }
      }

      private <T> void change(String key, Consumer<T> target, T value, T old) {
         Consumer<T> set = v -> {
            target.accept(v);
            this.onChanged(key);
         };
         this.undoManager.add(set, value, set, old);
         this.updateButtons();
      }

      private void updateButtons() {
         this.setUndoButtonstate(this.undoManager.canUndo());
         this.setResetButtonstate(this.isAnyNondefault());
      }

      @Override
      protected void addOptions() {
         for (UnmodifiableConfig.Entry entry : this.context.entries) {
            String key = entry.getKey();
            this.add(this.context.filter.filterEntry(this.context, key, this.element(key, entry.getRawValue())));
         }

         this.createSyntheticValues().forEach(this::add);
         this.updateButtons();
      }

      private void add(Element element) {
         if (element == null) {
            return;
         }

         AbstractWidget widget = element.getWidget(this.options);
         Tooltip tooltip = element.tooltip == null ? null : Tooltip.create(element.tooltip);
         if (widget.getTooltip() == null) {
            widget.setTooltip(tooltip);
         }

         if (element.name == null) {
            this.list.addSmall(widget, null);
         } else {
            StringWidget label = new StringWidget(Button.DEFAULT_WIDTH, 20, element.name, this.font).alignLeft();
            label.setTooltip(tooltip);
            this.list.addSmall(label, widget);
         }
      }

      @SuppressWarnings({"unchecked", "rawtypes"})
      private Element element(String key, Object value) {
         if (value instanceof UnmodifiableConfig section) {
            return this.context.valueSpecs.get(key) instanceof UnmodifiableConfig specs ? this.createSection(key, specs, section) : this.createOtherSection(key, value);
         } else if (!(value instanceof ModConfigSpec.ConfigValue config)) {
            return this.createOtherSection(key, value);
         }

         ModConfigSpec.ConfigValue config = (ModConfigSpec.ConfigValue)value;
         ModConfigSpec.ValueSpec spec = this.getValueSpec(key);
         Supplier source = config::getRaw;
         Consumer target = config::set;
         if (spec instanceof ModConfigSpec.ListValueSpec list) {
            return this.createList(key, list, config);
         }

         return switch (config.getDefault()) {
            case Boolean ignored -> this.createBooleanValue(key, spec, source, target);
            case Integer ignored -> this.createIntegerValue(key, spec, source, target);
            case Long ignored -> this.createLongValue(key, spec, source, target);
            case Double ignored -> this.createDoubleValue(key, spec, source, target);
            case Enum ignored -> this.createEnumValue(key, spec, source, target);
            case String ignored -> this.createStringValue(key, spec::test, source, target);
            case null, default -> this.createOtherValue(key, config);
         };
      }

      /** Volta a fazer as linhas com os valores de agora. */
      protected ConfigurationSectionScreen rebuild() {
         if (this.list != null) {
            double scroll = this.list.getScrollAmount();
            this.setFocused(null);
            this.list.setFocused(null);
            this.list.children().clear();
            this.addOptions();
            this.list.setScrollAmount(scroll);
         }

         return this;
      }

      protected Collection<? extends Element> createSyntheticValues() {
         return List.of();
      }

      protected boolean isNonDefault(ModConfigSpec.ConfigValue<?> value) {
         return !Objects.equals(value.getRaw(), value.getDefault());
      }

      protected boolean isAnyNondefault() {
         for (UnmodifiableConfig.Entry entry : this.context.entries) {
            if (entry.getRawValue() instanceof ModConfigSpec.ConfigValue<?> value && this.isNonDefault(value)) {
               return true;
            }
         }

         return false;
      }

      protected Element createStringValue(String key, Predicate<String> tester, Supplier<String> source, Consumer<String> target) {
         EditBox box = new EditBox(this.font, Button.DEFAULT_WIDTH, 20, this.getTranslationComponent(key));
         box.setMaxLength(32767);
         box.setValue(source.get());
         box.moveCursorToStart(false);
         box.setResponder(text -> {
            boolean valid = tester.test(text);
            box.setTextColor(valid ? VALID : INVALID);
            if (valid && !text.equals(source.get())) {
               this.change(key, target, text, source.get());
            }
         });
         return new Element(this.getTranslationComponent(key), this.getTooltipComponent(key, null), box);
      }

      protected Element createOtherSection(String key, Object value) {
         return null;
      }

      protected Element createOtherValue(String key, ModConfigSpec.ConfigValue<?> value) {
         StringWidget widget = new StringWidget(Button.DEFAULT_WIDTH, 20, Component.literal(String.valueOf(value.getRaw())), this.font).alignLeft();
         widget.setTooltip(Tooltip.create(UNSUPPORTED_ELEMENT));
         return new Element(this.getTranslationComponent(key), this.getTooltipComponent(key, null), widget, false);
      }

      protected Element createBooleanValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Boolean> source, Consumer<Boolean> target) {
         return this.cycle(key, Custom.BOOLEAN_VALUES_NO_PREFIX, source, target);
      }

      protected <T extends Enum<T>> Element createEnumValue(String key, ModConfigSpec.ValueSpec spec, Supplier<T> source, Consumer<T> target) {
         List<T> values = Arrays.stream(source.get().getDeclaringClass().getEnumConstants()).filter(spec::test).toList();
         return this.cycle(key, new Custom<>(values), source, target);
      }

      private <T> Element cycle(String key, Custom<T> values, Supplier<T> source, Consumer<T> target) {
         return new Element(
            this.getTranslationComponent(key),
            this.getTooltipComponent(key, null),
            new OptionInstance<>(
               this.getTranslationKey(key), this.getTooltip(key, null), (caption, value) -> valueText(value), values, source.get(), value -> {
                  if (!value.equals(source.get())) {
                     this.change(key, target, value, source.get());
                  }
               }
            )
         );
      }

      protected Element createIntegerValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Integer> source, Consumer<Integer> target) {
         ModConfigSpec.Range<Integer> range = spec == null ? null : spec.getRange();
         return range != null && (long)range.getMax() - range.getMin() < MAX_SLIDER_SIZE && range.getMax() > range.getMin()
            ? this.createSlider(key, source, target, range)
            : this.createNumberBox(key, spec, source, target, null, Integer::decode, 0);
      }

      protected Element createSlider(String key, Supplier<Integer> source, Consumer<Integer> target, ModConfigSpec.Range<Integer> range) {
         return new Element(
            this.getTranslationComponent(key),
            this.getTooltipComponent(key, range),
            new OptionInstance<>(
               this.getTranslationKey(key),
               this.getTooltip(key, range),
               (caption, value) -> Component.literal(Integer.toString(value)),
               new OptionInstance.IntRange(range.getMin(), range.getMax()),
               source.get(),
               value -> {
                  if (!value.equals(source.get())) {
                     this.change(key, target, value, source.get());
                  }
               }
            )
         );
      }

      protected Element createLongValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Long> source, Consumer<Long> target) {
         return this.createNumberBox(key, spec, source, target, null, Long::decode, 0L);
      }

      protected Element createDoubleValue(String key, ModConfigSpec.ValueSpec spec, Supplier<Double> source, Consumer<Double> target) {
         return this.createNumberBox(key, spec, source, target, null, Double::parseDouble, 0.0);
      }

      protected <T extends Number & Comparable<? super T>> Element createNumberBox(
         String key, ModConfigSpec.ValueSpec spec, Supplier<T> source, Consumer<T> target, Predicate<T> tester, Function<String, T> parser, T zero
      ) {
         ModConfigSpec.Range<T> range = spec == null ? null : spec.getRange();
         EditBox box = new EditBox(this.font, Button.DEFAULT_WIDTH, 20, this.getTranslationComponent(key));
         box.setMaxLength(64);
         box.setFilter(text -> this.isPartialNumber(text, zero instanceof Double));
         box.setValue(String.valueOf(source.get()));
         box.moveCursorToStart(false);
         box.setResponder(text -> {
            T value;
            try {
               value = parser.apply(text);
            } catch (NumberFormatException e) {
               value = null;
            }

            boolean valid = value != null && (range == null || range.test(value)) && (tester == null || tester.test(value));
            box.setTextColor(valid ? VALID : INVALID);
            if (valid && !value.equals(source.get())) {
               this.change(key, target, value, source.get());
            }
         });
         return new Element(this.getTranslationComponent(key), this.getTooltipComponent(key, range), box);
      }

      /** O que se pode ter a meio de escrever um numero. */
      protected boolean isPartialNumber(String text, boolean decimal) {
         return text.matches(decimal ? "-?\\d*(\\.\\d*)?([eE]-?\\d*)?" : "-?\\d*");
      }

      protected Element createSection(String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
         if (values.isEmpty()) {
            return null;
         }

         Component name = this.getTranslationComponent(key);
         return new Element(
            name,
            this.getTooltipComponent(key, null),
            Button.builder(
                  this.buttonText(key),
                  b -> this.minecraft.setScreen(
                     this.sectionCache
                        .computeIfAbsent(key, k -> new ConfigurationSectionScreen(this.context, this, specs.valueMap(), key, values.entrySet(), name))
                        .rebuild()
                  )
               )
               .width(Button.DEFAULT_WIDTH)
               .build(),
            false
         );
      }

      protected <T> Element createList(String key, ModConfigSpec.ListValueSpec spec, ModConfigSpec.ConfigValue<List<T>> list) {
         Component name = this.getTranslationComponent(key);
         return new Element(
            name,
            this.getTooltipComponent(key, null),
            // o ecra da lista trabalha numa copia: faz-se de novo de cada vez
            Button.builder(
                  this.buttonText(key),
                  b -> this.minecraft.setScreen(
                     new ConfigurationListScreen<>(
                        Context.list(this.context, this), key, Component.empty().append(this.getTitle()).append(CRUMB_SEPARATOR).append(name), spec, list
                     )
                  )
               )
               .width(Button.DEFAULT_WIDTH)
               .build(),
            false
         );
      }

      private Component buttonText(String key) {
         String own = this.getTranslationKey(key) + ".button";
         return I18n.exists(own) ? Component.translatable(own) : text("edit");
      }

      @Override
      protected void addFooter() {
         this.createUndoButton();
         this.createResetButton();
         LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
         footer.addChild(this.undoButton);
         footer.addChild(this.resetButton);
         footer.addChild(this.doneButton);
         this.updateButtons();
      }

      protected void createUndoButton() {
         this.undoButton = Button.builder(UNDO, b -> {
            this.undoManager.undo();
            this.rebuild();
         }).tooltip(Tooltip.create(UNDO_TOOLTIP)).width(Button.SMALL_WIDTH).build();
      }

      protected void setUndoButtonstate(boolean active) {
         if (this.undoButton != null) {
            this.undoButton.active = active;
         }
      }

      protected void createResetButton() {
         this.resetButton = Button.builder(RESET, b -> {
            List<UndoManager.Step<?>> steps = new ArrayList<>();
            for (UnmodifiableConfig.Entry entry : this.context.entries) {
               if (entry.getRawValue() instanceof ModConfigSpec.ConfigValue<?> value && this.isNonDefault(value)) {
                  steps.add(this.reset(entry.getKey(), value));
               }
            }

            this.undoManager.add(steps);
            this.rebuild();
         }).tooltip(Tooltip.create(RESET_TOOLTIP)).width(Button.SMALL_WIDTH).build();
      }

      private <T> UndoManager.Step<T> reset(String key, ModConfigSpec.ConfigValue<T> value) {
         Consumer<T> set = v -> {
            value.set(v);
            this.onChanged(key);
         };
         return this.undoManager.step(set, value.getDefault(), set, value.getRaw());
      }

      protected void setResetButtonstate(boolean active) {
         if (this.resetButton != null) {
            this.resetButton.active = active;
         }
      }

      @Override
      public void onClose() {
         if (this.changed) {
            this.changed = false;
            if (this.lastScreen instanceof ConfigurationSectionScreen parent) {
               parent.changed = true;
               parent.needsRestart = parent.needsRestart.with(this.needsRestart);
            } else {
               this.context.modSpec.save();
               if (this.lastScreen instanceof ConfigurationScreen parent) {
                  parent.needsRestart = parent.needsRestart.with(this.needsRestart);
               }
            }
         }

         super.onClose();
      }
   }

   /** Os elementos de uma lista: mudar, mover, tirar e juntar. A lista so muda no config ao sair, e se for valida. */
   public static class ConfigurationListScreen<T> extends ConfigurationSectionScreen {
      protected final String key;
      protected final ModConfigSpec.ListValueSpec spec;
      protected final ModConfigSpec.ConfigValue<List<T>> valueList;
      protected List<T> cfgList;

      public ConfigurationListScreen(
         Context context, String key, Component title, ModConfigSpec.ListValueSpec spec, ModConfigSpec.ConfigValue<List<T>> valueList
      ) {
         super(context, title);
         this.key = key;
         this.spec = spec;
         this.valueList = valueList;
         this.cfgList = new ArrayList<>(valueList.getRaw());
      }

      @Override
      protected ModConfigSpec.ValueSpec getValueSpec(String key) {
         return this.spec;
      }

      @Override
      protected void addOptions() {
         for (int i = 0; i < this.cfgList.size(); i++) {
            T value = this.cfgList.get(i);

            Element element = switch (value) {
               case Boolean v -> this.createBooleanListValue(i, v);
               case Integer v -> this.createIntegerListValue(i, v);
               case Long v -> this.createLongListValue(i, v);
               case Double v -> this.createDoubleListValue(i, v);
               case String v -> this.createStringListValue(i, v);
               case null, default -> this.createOtherValue(i, value);
            };
            if (element != null) {
               this.list.addSmall(this.createListLabel(i), element.getWidget(this.options));
            }
         }

         this.createAddElementButton();
         this.setUndoButtonstate(this.undoManager.canUndo());
         this.setResetButtonstate(this.isAnyNondefault());
      }

      @Override
      protected ConfigurationSectionScreen rebuild() {
         this.doneButton.active = this.spec.test(this.cfgList);
         return super.rebuild();
      }

      @Override
      protected boolean isAnyNondefault() {
         return !this.cfgList.equals(this.valueList.getDefault());
      }

      private void replace(List<T> list) {
         Consumer<List<T>> set = v -> {
            this.cfgList = new ArrayList<>(v);
            this.onChanged(this.key);
         };
         this.undoManager.add(set, list, set, List.copyOf(this.cfgList));
         this.rebuild();
      }

      protected void createAddElementButton() {
         Supplier<?> supplier = this.spec.getNewElementSupplier();
         if (supplier == null || this.spec.getSizeRange() != null && !this.spec.getSizeRange().test(this.cfgList.size() + 1)) {
            return;
         }

         this.list.addSmall(Button.builder(NEW_LIST_ELEMENT, b -> {
            List<T> longer = new ArrayList<>(this.cfgList);
            longer.add((T)supplier.get());
            this.replace(longer);
         }).width(Button.DEFAULT_WIDTH).build(), null);
      }

      protected AbstractWidget createListLabel(int index) {
         return new ListLabelWidget(0, 0, Button.DEFAULT_WIDTH, 20, text("listelement", index + 1), index);
      }

      protected Element createOtherValue(int index, T value) {
         StringWidget widget = new StringWidget(Button.DEFAULT_WIDTH, 20, Component.literal(String.valueOf(value)), this.font).alignLeft();
         widget.setTooltip(Tooltip.create(UNSUPPORTED_ELEMENT));
         return new Element(null, null, widget, false);
      }

      private <V> Supplier<V> source(int index) {
         return () -> (V)this.cfgList.get(index);
      }

      private <V> Consumer<V> target(int index) {
         return value -> this.cfgList.set(index, (T)value);
      }

      protected Element createStringListValue(int index, String value) {
         return this.createStringValue(this.key, this.spec::testElement, this.source(index), this.target(index));
      }

      protected Element createDoubleListValue(int index, Double value) {
         return this.createNumberBox(this.key, null, this.source(index), this.target(index), this.spec::testElement, Double::parseDouble, 0.0);
      }

      protected Element createLongListValue(int index, Long value) {
         return this.createNumberBox(this.key, null, this.source(index), this.target(index), this.spec::testElement, Long::decode, 0L);
      }

      protected Element createIntegerListValue(int index, Integer value) {
         return this.createNumberBox(this.key, null, this.source(index), this.target(index), this.spec::testElement, Integer::decode, 0);
      }

      protected Element createBooleanListValue(int index, Boolean value) {
         return this.createBooleanValue(this.key, this.spec, this.source(index), this.target(index));
      }

      /** Troca com o seguinte. A simular, so diz se da. */
      protected boolean swap(int index, boolean simulated) {
         List<T> list = new ArrayList<>(this.cfgList);
         if (index < 0 || index + 1 >= list.size()) {
            return false;
         }

         list.add(index + 1, list.remove(index));
         return this.tryReplace(list, simulated);
      }

      protected boolean del(int index, boolean simulated) {
         List<T> list = new ArrayList<>(this.cfgList);
         list.remove(index);
         return this.tryReplace(list, simulated);
      }

      private boolean tryReplace(List<T> list, boolean simulated) {
         boolean valid = this.spec.test(list);
         if (valid && !simulated) {
            this.replace(list);
         }

         return valid;
      }

      @Override
      protected void onChanged(String key) {
         super.onChanged(key);
         this.doneButton.active = this.spec.test(this.cfgList);
      }

      @Override
      protected void createResetButton() {
         this.resetButton = Button.builder(RESET, b -> this.replace(this.valueList.getDefault()))
            .tooltip(Tooltip.create(RESET_TOOLTIP))
            .width(Button.SMALL_WIDTH)
            .build();
      }

      @Override
      public void onClose() {
         boolean keep = this.changed && this.spec.test(this.cfgList) && !this.cfgList.equals(this.valueList.getRaw());
         this.changed = keep;
         if (keep) {
            List<T> value = List.copyOf(this.cfgList);
            if (this.lastScreen instanceof ConfigurationSectionScreen parent) {
               parent.change(this.key, this.valueList::set, value, this.valueList.getRaw());
            } else {
               this.valueList.set(value);
            }
         }

         super.onClose();
      }

      /** O numero do elemento, com os botoes de subir, descer e tirar. */
      public class ListLabelWidget extends AbstractContainerWidget {
         protected final Button upButton;
         protected final Button downButton;
         protected final Button delButton;
         protected final StringWidget label;
         protected final int idx;
         protected final boolean isFirst;
         protected final boolean isLast;

         public ListLabelWidget(int x, int y, int width, int height, Component text, int index) {
            super(x, y, width, height, text);
            this.idx = index;
            this.isFirst = index == 0;
            this.isLast = index + 1 == ConfigurationListScreen.this.cfgList.size();
            this.label = new StringWidget(width, height, text, ConfigurationListScreen.this.font).alignLeft();
            this.upButton = button("\u25b2", MOVE_LIST_ELEMENT_UP, b -> ConfigurationListScreen.this.swap(this.idx - 1, false));
            this.downButton = button("\u25bc", MOVE_LIST_ELEMENT_DOWN, b -> ConfigurationListScreen.this.swap(this.idx, false));
            this.delButton = button("\u2715", REMOVE_LIST_ELEMENT, b -> ConfigurationListScreen.this.del(this.idx, false));
            this.checkButtons();
            this.updateLayout();
         }

         private static Button button(String icon, Component tooltip, Button.OnPress press) {
            return Button.builder(Component.literal(icon), press).tooltip(Tooltip.create(tooltip)).size(20, 20).createNarration(text -> tooltip.copy()).build();
         }

         @Override
         public void setX(int x) {
            super.setX(x);
            this.updateLayout();
         }

         @Override
         public void setY(int y) {
            super.setY(y);
            this.updateLayout();
         }

         @Override
         public void setHeight(int height) {
            super.setHeight(height);
            this.updateLayout();
         }

         @Override
         public void setWidth(int width) {
            super.setWidth(width);
            this.updateLayout();
         }

         @Override
         public void setSize(int width, int height) {
            super.setSize(width, height);
            this.updateLayout();
         }

         protected void updateLayout() {
            int right = this.getX() + this.getWidth();
            this.delButton.setPosition(right - 20, this.getY());
            this.downButton.setPosition(right - 42, this.getY());
            this.upButton.setPosition(right - 64, this.getY());
            this.label.setPosition(this.getX(), this.getY());
            this.label.setWidth(this.getWidth() - 68);
         }

         @Override
         public List<? extends GuiEventListener> children() {
            return List.of(this.upButton, this.downButton, this.delButton);
         }

         @Override
         protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
            this.checkButtons();
            this.label.render(graphics, mouseX, mouseY, partialTick);
            this.upButton.render(graphics, mouseX, mouseY, partialTick);
            this.downButton.render(graphics, mouseX, mouseY, partialTick);
            this.delButton.render(graphics, mouseX, mouseY, partialTick);
         }

         protected void checkButtons() {
            this.upButton.active = !this.isFirst && ConfigurationListScreen.this.swap(this.idx - 1, true);
            this.downButton.active = !this.isLast && ConfigurationListScreen.this.swap(this.idx, true);
            this.delButton.active = ConfigurationListScreen.this.del(this.idx, true);
         }

         @Override
         protected void updateWidgetNarration(NarrationElementOutput output) {
            output.add(NarratedElementType.TITLE, this.getMessage());
         }
      }
   }
}
