package sh.aki.japanesechat.config;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import sh.aki.japanesechat.i18n.Messages;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

public record PluginConfig(String language, boolean kanji, boolean mixedSymbols, int timeoutMs, String format, Defaults defaults,
                           List<String> warnings) {

    public static final int CURRENT_VERSION = 2;
    private static final String DEFAULT_FORMAT = " <gray>(<converted>)";
    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6}");

    public record Defaults(boolean convert, boolean view) {
    }

    public static PluginConfig parse(ConfigurationSection c) {
        List<String> warnings = new ArrayList<>();
        String format = c.getString("format", DEFAULT_FORMAT);
        if (!format.contains("<converted>")) {
            warnings.add("format does not contain <converted>; the conversion would not be shown");
        }
        try {
            MiniMessage.miniMessage().deserialize(format);
        } catch (RuntimeException e) {
            warnings.add("format cannot be used, so the default is: colours are written like <gray>, not with & or \u00a7");
            format = DEFAULT_FORMAT;
        }
        String language = c.getString("language", "auto").trim().toLowerCase(Locale.ROOT).split("[_-]")[0];
        if (!language.equals("auto") && !Messages.BUNDLED.contains(language)) {
            warnings.add("language must be auto, en or ja, got " + language);
        }
        int timeout = c.getInt("kanji.timeout-ms", 2000);
        if (timeout < 200 || timeout > 10_000) {
            warnings.add("kanji.timeout-ms must be 200-10000, got " + timeout);
            timeout = Math.max(200, Math.min(timeout, 10_000));
        }
        return new PluginConfig(language, bool(c, "kanji.enabled", false, warnings),
                bool(c, "mixed-symbols", false, warnings), timeout, format,
                new Defaults(bool(c, "defaults.convert", true, warnings), bool(c, "defaults.view", true, warnings)),
                List.copyOf(warnings));
    }

    /** On when it is not there. Also takes "false" in quotes; anything else is {@code unclear}, with a warning. */
    private static boolean bool(ConfigurationSection c, String path, boolean unclear, List<String> warnings) {
        Object value = c.get(path);
        String text = value == null ? "true" : value.toString().trim().toLowerCase(Locale.ROOT);
        switch (text) {
            case "true", "yes", "on" -> {
                return true;
            }
            case "false", "no", "off" -> {
                return false;
            }
            default -> {
                warnings.add(path + " must be true or false, got " + value + "; using " + unclear);
                return unclear;
            }
        }
    }

    public static boolean isLegacy(ConfigurationSection c) {
        return !c.contains("config-version")
                && (c.contains("converted-text-color") || c.contains("default-toggle-state"));
    }

    /** Moves the 1.x settings into a fresh copy of the bundled config. */
    public static YamlConfiguration migrate(ConfigurationSection old, YamlConfiguration defaults) {
        defaults.set("config-version", CURRENT_VERSION);
        String color = old.getString("converted-text-color", "gray").trim();
        String tag = HEX.matcher(color).matches() ? color : color.toLowerCase(Locale.ROOT).replace(' ', '_');
        if (!tag.matches("#[0-9a-fA-F]{6}|[a-z_]+")) {
            tag = "gray";
        }
        defaults.set("format", " <" + tag + ">(<converted>)");
        if (old.contains("default-toggle-state")) {
            defaults.set("defaults.view", old.getBoolean("default-toggle-state"));
        }
        return defaults;
    }
}
