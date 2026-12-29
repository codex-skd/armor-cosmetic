package com.skd.armorcosmetic.impl;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.skd.armorcosmetic.ArmorCosmetic;
import net.fabricmc.loader.api.FabricLoader;

/**
 * Configuration, stored as plain JSON in {@code config/armor_cosmetic.json}.
 * <p>
 * The keys and defaults mirror the reference mod, where the button options live in the client
 * config and the behaviour options live in the common config (read on both logical sides). Here
 * they share a single JSON file: the comment of every value states which side it affects.
 * <p>
 * The file is created with the default values on the first launch and rewritten whenever it is
 * missing entries, so new options always show up with their default. Out of range integers are
 * clamped on load.
 */
public class ModConfigs {

    private static final String COMMENT_PREFIX = "_comment_";
    private static final String CONFIG_VERSION_KEY = "configVersion";
    private static final int CONFIG_VERSION = 2;
    private static final String CONFIG_VERSION_COMMENT =
            "Layout version of this file. When it is lower than the current one, every stored value is discarded and the defaults are written again";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final List<Value<?>> VALUES = new ArrayList<>();

    // Client only settings
    public static final BoolValue CosArmorGuiButton_Hidden = new BoolValue(
            "CosArmorGuiButton_Hidden", false,
            "[Client] Whether or not to hide the button for opening CosmeticArmorInventory");
    public static final IntValue CosArmorGuiButton_Left = new IntValue(
            "CosArmorGuiButton_Left", 75, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The horizontal pixel distance from the origin point of player inventory gui");
    public static final IntValue CosArmorGuiButton_Top = new IntValue(
            "CosArmorGuiButton_Top", 50, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The vertical pixel distance from the origin point of player inventory gui");
    public static final BoolValue CosArmorToggleButton_Hidden = new BoolValue(
            "CosArmorToggleButton_Hidden", false,
            "[Client] Whether or not to hide the button for toggling the mod temporarily on client side");
    public static final IntValue CosArmorToggleButton_Left = new IntValue(
            "CosArmorToggleButton_Left", 77, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The horizontal pixel distance from the origin point of player inventory gui");
    public static final IntValue CosArmorToggleButton_Top = new IntValue(
            "CosArmorToggleButton_Top", 45, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The vertical pixel distance from the origin point of player inventory gui");
    public static final BoolValue CosArmorCreativeGuiButton_Hidden = new BoolValue(
            "CosArmorCreativeGuiButton_Hidden", false,
            "[Client] Whether or not to hide the button for opening CosmeticArmorInventory in CreativeInventory");
    public static final IntValue CosArmorCreativeGuiButton_Left = new IntValue(
            "CosArmorCreativeGuiButton_Left", 95, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The horizontal pixel distance from the origin point of creative inventory gui");
    public static final IntValue CosArmorCreativeGuiButton_Top = new IntValue(
            "CosArmorCreativeGuiButton_Top", 38, Integer.MIN_VALUE, Integer.MAX_VALUE,
            "[Client] The vertical pixel distance from the origin point of creative inventory gui");

    // Common settings (affects both server and client)
    public static final BoolValue CosArmorKeepThroughDeath = new BoolValue(
            "CosArmorKeepThroughDeath", false,
            "[Common] Whether or not to keep items in cosmetic armor slots in the event of player death");
    public static final BoolValue CosArmorDisableRecipeBook = new BoolValue(
            "CosArmorDisableRecipeBook", true,
            "[Common] Whether or not to disable the RecipeBook in the CosmeticArmorInventory");
    public static final BoolValue CosArmorDisableCosHatCommand = new BoolValue(
            "CosArmorDisableCosHatCommand", false,
            "[Common] Whether or not to disable the coshat command");

    static {
        VALUES.add(CosArmorGuiButton_Hidden);
        VALUES.add(CosArmorGuiButton_Left);
        VALUES.add(CosArmorGuiButton_Top);
        VALUES.add(CosArmorToggleButton_Hidden);
        VALUES.add(CosArmorToggleButton_Left);
        VALUES.add(CosArmorToggleButton_Top);
        VALUES.add(CosArmorCreativeGuiButton_Hidden);
        VALUES.add(CosArmorCreativeGuiButton_Left);
        VALUES.add(CosArmorCreativeGuiButton_Top);
        VALUES.add(CosArmorKeepThroughDeath);
        VALUES.add(CosArmorDisableRecipeBook);
        VALUES.add(CosArmorDisableCosHatCommand);
    }

    /**
     * Reads {@code config/armor_cosmetic.json}, creating it with the defaults when it does not exist
     * and rewriting it when entries are missing. Values that are out of range are clamped.
     * <p>
     * Files written by an older layout (no {@code configVersion} or a lower one) are discarded
     * entirely and rewritten with the current defaults, so renamed or re-purposed options can never
     * keep a stale value.
     */
    public static void load() {
        Path file = FabricLoader.getInstance().getConfigDir().resolve(ArmorCosmetic.MODID + ".json");
        JsonObject root = null;
        boolean stored = false;
        boolean rewrite = !Files.exists(file);

        if (!rewrite) {
            try (Reader reader = Files.newBufferedReader(file)) {
                var parsed = JsonParser.parseReader(reader);
                if (parsed.isJsonObject()) {
                    root = parsed.getAsJsonObject();
                    stored = true;
                } else {
                    rewrite = true;
                }
            } catch (Exception e) {
                ArmorCosmetic.LOGGER.error("Failed to read CosmeticArmor config {}, using defaults", file, e);
                rewrite = true;
            }
        }

        if (stored && !isUpToDate(root)) {
            ArmorCosmetic.LOGGER.info("CosmeticArmor config is from an older layout, resetting it to the new defaults");
            for (Value<?> value : VALUES) {
                value.reset();
            }
            rewrite = true;
        } else if (stored) {
            for (Value<?> value : VALUES) {
                if (!value.load(root)) {
                    rewrite = true;
                }
            }
        }

        if (rewrite) {
            try {
                Files.createDirectories(file.getParent());
                JsonObject out = new JsonObject();
                out.addProperty(COMMENT_PREFIX + CONFIG_VERSION_KEY, CONFIG_VERSION_COMMENT);
                out.addProperty(CONFIG_VERSION_KEY, CONFIG_VERSION);
                for (Value<?> value : VALUES) {
                    value.save(out);
                }
                try (Writer writer = Files.newBufferedWriter(file)) {
                    GSON.toJson(out, writer);
                }
            } catch (Exception e) {
                ArmorCosmetic.LOGGER.error("Failed to write CosmeticArmor config {}", file, e);
            }
        }
    }

    /**
     * @return {@code true} when the file was written by this or a newer layout
     */
    private static boolean isUpToDate(JsonObject root) {
        if (!root.has(CONFIG_VERSION_KEY) || !root.get(CONFIG_VERSION_KEY).isJsonPrimitive()) {
            return false;
        }
        try {
            return root.get(CONFIG_VERSION_KEY).getAsInt() >= CONFIG_VERSION;
        } catch (Exception e) {
            return false;
        }
    }

    private abstract static class Value<T> {

        protected final String key;
        protected final String comment;
        protected final T defaultValue;
        protected T value;

        Value(String key, T defaultValue, String comment) {
            this.key = key;
            this.comment = comment;
            this.defaultValue = defaultValue;
            this.value = defaultValue;
        }

        /**
         * Restores the built in default, discarding whatever was stored in the file
         */
        void reset() {
            value = defaultValue;
        }

        /**
         * @return {@code true} when the key was present in the file and could be read
         */
        abstract boolean load(JsonObject root);

        abstract void save(JsonObject root);
    }

    public static class BoolValue extends Value<Boolean> {

        BoolValue(String key, boolean defaultValue, String comment) {
            super(key, defaultValue, comment);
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

        IntValue(String key, int defaultValue, int min, int max, String comment) {
            super(key, defaultValue, comment);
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
