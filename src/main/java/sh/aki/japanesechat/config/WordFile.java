package sh.aki.japanesechat.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import sh.aki.japanesechat.convert.Dictionary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** The dictionary in {@code dictionary.yml}. It can be changed with /jp dict or by hand. */
public final class WordFile {

    private static final String HEADER = """
            The server's own words. Left: the reading, in romaji or kana. Right: how it is written.
            Change it with /jp dict, or here and then /jp reload.""";

    private final Path file;
    private volatile Dictionary words = Dictionary.EMPTY;
    private List<String> warnings = List.of();
    /** The file holds something that would be lost by writing it again. */
    private boolean locked;

    public WordFile(Path file) {
        this.file = file;
    }

    public Dictionary get() {
        return words;
    }

    public List<String> warnings() {
        return warnings;
    }

    /** Reads the file. When it cannot be read, the words stay as they were and are not saved over it. */
    public void load() {
        List<String> found = new ArrayList<>();
        Map<String, String> entries = new HashMap<>();
        locked = false;
        boolean broken = false;
        if (Files.isRegularFile(file)) {
            try {
                YamlConfiguration yaml = yaml();
                yaml.loadFromString(Files.readString(file));
                ConfigurationSection section = yaml.getConfigurationSection("words");
                if (section != null) {
                    section.getValues(false).forEach((key, value) -> {
                        String reading = Dictionary.clean(key);
                        String word = String.valueOf(value).strip();
                        if (Dictionary.validReading(reading) && !(value instanceof ConfigurationSection) && Dictionary.validWord(word)) {
                            if (entries.putIfAbsent(reading, word) != null) {
                                locked = true;
                                found.add("Duplicate dictionary key after normalization: " + reading);
                            }
                        } else {
                            locked = true;
                            found.add("\"" + key + "\" is left out: the reading must be one word of romaji or kana, up to "
                                    + Dictionary.MAX_READING + " letters, and the word up to " + Dictionary.MAX_WORD);
                        }
                    });
                } else if (yaml.contains("words")) {
                    found.add("words must be a list of lines such as  sakurajou: 桜城");
                    broken = true;
                }
            } catch (IOException | InvalidConfigurationException | RuntimeException e) {
                found.add("could not be read, so the words stay as they were. (" + e.getMessage() + ")");
                broken = true;
            }
        }
        if (broken) {
            locked = true;
        } else {
            words = new Dictionary(entries);
            for (String r : words.repeated()) {
                locked = true;
                found.add(r + " and " + words.same(r) + " have the same reading. Resolve the conflict before editing.");
            }
        }
        warnings = List.copyOf(found);
    }

    /** Saves and then uses the new words. False when that is not possible; nothing has changed then. */
    public boolean save(Dictionary next) {
        if (locked) {
            return false;
        }
        YamlConfiguration yaml = yaml();
        yaml.options().setHeader(HEADER.lines().toList());
        next.entries().forEach((reading, word) -> yaml.set("words\0" + reading, word));
        try {
            Files.createDirectories(file.getParent());
            Path part = file.resolveSibling(file.getFileName() + ".part");
            Files.writeString(part, yaml.saveToString());
            Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            return false;
        }
        words = next;
        return true;
    }

    private static YamlConfiguration yaml() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.options().pathSeparator('\0'); // a reading may hold a dot when written by hand
        return yaml;
    }
}
