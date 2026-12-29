package com.skd.armorcosmetic.impl;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skd.armorcosmetic.ArmorCosmetic;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Mod configuration, stored as plain JSON in {@code config/armor_cosmetic.json}.
 * <p>
 * The layout mirrors the client/common split of the reference config: every setting lives inside
 * the {@code Client} or {@code Common} section and is preceded by a {@code _comment_<key>} entry
 * holding its description. The file is created with the default values on the first launch and
 * rewritten whenever it is missing entries, so new options always show up with their default. Out
 * of range integers are clamped on load.
 * <p>
 * A root level {@code configVersion} entry tracks the meaning of the stored values. When it is
 * missing or lower than {@link #CONFIG_VERSION} the stored values are discarded and the file is
 * rewritten with the current defaults, so settings whose name stayed the same but whose default
 * changed between releases do not keep a stale value.
 */
public class ModConfigs {

    private static final String COMMENT_PREFIX = "_comment_";
    private static final String VERSION_KEY = "configVersion";
    private static final String VERSION_COMMENT = "The version of the config layout. "
            + "Values are reset to the current defaults when this is missing or lower than the supported one.";
    private static final int CONFIG_VERSION = 2;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Map<String, List<Value<?>>> SECTIONS = new LinkedHashMap<>();

    public static final BoolValue CosArmorGuiButton_Hidden = new BoolValue(
            "Client", "CosArmorGuiButton_Hidden", false,
            "Whether or not to hide the button for opening CosmeticArmorInventory");
    public static final IntValue CosArmorGuiButton_Left = new IntValue(
            "Client", "CosArmorGuiButton_Left", 75, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The horizontal pixel distance from the origin point of player inventory gui");
    public static final IntValue CosArmorGuiButton_Top = new IntValue(
            "Client", "CosArmorGuiButton_Top", 50, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The vertical pixel distance from the origin point of player inventoy gui");
    public static final BoolValue CosArmorToggleButton_Hidden = new BoolValue(
            "Client", "CosArmorToggleButton_Hidden", false,
            "Whether or not to hide the button for toggling the mod temporarily on client side");
    public static final IntValue CosArmorToggleButton_Left = new IntValue(
            "Client", "CosArmorToggleButton_Left", 77, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The horizontal pixel distance from the origin point of player inventory gui");
    public static final IntValue CosArmorToggleButton_Top = new IntValue(
            "Client", "CosArmorToggleButton_Top", 45, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The vertical pixel distance from the origin point of player inventory gui");
    public static final BoolValue CosArmorCreativeGuiButton_Hidden = new BoolValue(
            "Client", "CosArmorCreativeGuiButton_Hidden", false,
            "Whether or not to hide the button for opening CosmeticArmorInventory in CreativeInventory");
    public static final IntValue CosArmorCreativeGuiButton_Left = new IntValue(
            "Client", "CosArmorCreativeGuiButton_Left", 95, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The horizontal pixel distance from the origin point of creative inventory gui");
    public static final IntValue CosArmorCreativeGuiButton_Top = new IntValue(
            "Client", "CosArmorCreativeGuiButton_Top", 38, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "The vertical pixel distance from the origin point of creative inventoy gui");

    public static final BoolValue CosArmorKeepThroughDeath = new BoolValue(
            "Common", "CosArmorKeepThroughDeath", false,
            "Whether or not to keep items in cosmetic armor slots in the event of player death");
    public static final BoolValue CosArmorDisableRecipeBook = new BoolValue(
            "Common", "CosArmorDisableRecipeBook", true,
            "Whether or not to disable the RecipeBook in the CosmeticArmorInventory");
    public static final BoolValue CosArmorDisableCosHatCommand = new BoolValue(
            "Common", "CosArmorDisableCosHatCommand", false,
            "Whether or not to disable the coshat command");

    static {
        SECTIONS.put("Client", List.of(
                CosArmorGuiButton_Hidden,
                CosArmorGuiButton_Left,
                CosArmorGuiButton_Top,
                CosArmorToggleButton_Hidden,
                CosArmorToggleButton_Left,
                CosArmorToggleButton_Top,
                CosArmorCreativeGuiButton_Hidden,
                CosArmorCreativeGuiButton_Left,
                CosArmorCreativeGuiButton_Top));
        SECTIONS.put("Common", List.of(
                CosArmorKeepThroughDeath,
                CosArmorDisableRecipeBook,
                CosArmorDisableCosHatCommand));
    }

    /**
     * Reads {@code config/armor_cosmetic.json}, creating it with the defaults when it does not exist
     * and rewriting it when entries are missing. Values that are out of range are clamped. When the
     * stored {@code configVersion} is missing or older than {@link #CONFIG_VERSION} the stored values
     * are ignored and the file is rewritten with the current defaults.
     */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(ArmorCosmetic.MODID + ".json");
        JsonObject root = null;
        boolean read = false;
        boolean rewrite = !Files.exists(file);

        if (!rewrite) {
            try (Reader reader = Files.newBufferedReader(file)) {
                var parsed = JsonParser.parseReader(reader);
                if (parsed.isJsonObject()) {
                    root = parsed.getAsJsonObject();
                    read = true;
                } else {
                    rewrite = true;
                }
            } catch (Exception e) {
                ArmorCosmetic.LOGGER.error("Failed to read CosmeticArmor config {}, using defaults", file, e);
                rewrite = true;
            }
        }

        if (root == null) {
            root = new JsonObject();
            rewrite = true;
        }

        if (!isVersionSupported(root)) {
            if (read) {
                ArmorCosmetic.LOGGER.info("CosmeticArmor config {} has an unsupported configVersion, "
                        + "resetting all values to the new defaults", file);
            }
            for (List<Value<?>> section : SECTIONS.values()) {
                for (Value<?> value : section) {
                    value.reset();
                }
            }
            rewrite = true;
        } else {
            for (Map.Entry<String, List<Value<?>>> section : SECTIONS.entrySet()) {
                JsonObject sectionObject = null;
                if (root.has(section.getKey()) && root.get(section.getKey()).isJsonObject()) {
                    sectionObject = root.getAsJsonObject(section.getKey());
                }
                if (sectionObject == null) {
                    sectionObject = new JsonObject();
                }
                for (Value<?> value : section.getValue()) {
                    if (!value.load(sectionObject)) {
                        rewrite = true;
                    }
                }
            }
        }

        if (rewrite) {
            try {
                Files.createDirectories(file.getParent());
                JsonObject out = new JsonObject();
                out.addProperty(COMMENT_PREFIX + VERSION_KEY, VERSION_COMMENT);
                out.addProperty(VERSION_KEY, CONFIG_VERSION);
                for (Map.Entry<String, List<Value<?>>> section : SECTIONS.entrySet()) {
                    JsonObject sectionObject = new JsonObject();
                    for (Value<?> value : section.getValue()) {
                        value.save(sectionObject);
                    }
                    out.add(section.getKey(), sectionObject);
                }
                try (Writer writer = Files.newBufferedWriter(file)) {
                    GSON.toJson(out, writer);
                }
            } catch (Exception e) {
                ArmorCosmetic.LOGGER.error("Failed to write CosmeticArmor config {}", file, e);
            }
        }
    }

    private static boolean isVersionSupported(JsonObject root) {
        if (!root.has(VERSION_KEY) || !root.get(VERSION_KEY).isJsonPrimitive()) {
            return false;
        }
        try {
            return root.get(VERSION_KEY).getAsInt() >= CONFIG_VERSION;
        } catch (Exception e) {
            return false;
        }
    }

    private abstract static class Value<T> {

        protected final String section;
        protected final String key;
        protected final String comment;
        protected final T defaultValue;
        protected T value;

        Value(String section, String key, T defaultValue, String comment) {
            this.section = section;
            this.key = key;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        /**
         * @return {@code true} when the key was present in the file and could be read
         */
        abstract boolean load(JsonObject root);

        abstract void save(JsonObject root);

        /** Restores the built in default, discarding whatever was read from the config file. */
        void reset() {
            this.value = this.defaultValue;
        }
    }

    public static class BoolValue extends Value<Boolean> {

        BoolValue(String section, String key, boolean defaultValue, String comment) {
            super(section, key, defaultValue, comment);
        }

        public boolean get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonPrimitive()) {
                return false;
            }
            try {
                value = root.get(key).getAsBoolean();
            } catch (Exception e) {
                return false;
            }
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty(key, value);
        }
    }

    public static class IntValue extends Value<Integer> {

        private final int min;
        private final int max;

        IntValue(String section, String key, int defaultValue, int min, int max, String comment) {
            super(section, key, defaultValue, comment);
            this.min = min;
            this.max = max;
        }

        public int get() {
            return value;
        }

        @Override
        boolean load(JsonObject root) {
            if (!root.has(key) || !root.get(key).isJsonPrimitive()) {
                return false;
            }
            int parsed;
            try {
                parsed = root.get(key).getAsInt();
            } catch (Exception e) {
                return false;
            }
            value = Math.max(min, Math.min(max, parsed));
            return true;
        }

        @Override
        void save(JsonObject root) {
            root.addProperty(COMMENT_PREFIX + key, comment);
            root.addProperty(key, value);
        }
    }
}
