package sh.aki.japanesechat.convert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntPredicate;

/**
 * The server's own words: what a reading is written as. A reading is romaji or kana, and is found however it is
 * spelled ({@code syou} and {@code shou} are the same). One that is not romaji, such as {@code gg}, is found as typed.
 */
public final class Dictionary {

    public static final Dictionary EMPTY = new Dictionary(Map.of());
    public static final int MAX_READING = 32;
    public static final int MAX_WORD = 64;
    /** A shorter reading only counts as a whole word: "ka" would turn up in the middle of too much. */
    private static final int MIN_PART = 3;

    private final Map<String, String> entries;
    private final Map<String, String> byKana = new HashMap<>();
    private final Map<String, String> asTyped = new HashMap<>();
    private int longest;

    /** A reading found at the start of some kana. */
    record Hit(String word, int length) {
    }

    /** @param entries readings and what they are written as; all must be {@link #validReading valid} */
    public Dictionary(Map<String, String> entries) {
        this.entries = new TreeMap<>(entries);
        this.entries.forEach((reading, word) -> {
            String kana = kana(reading);
            if (kana == null) {
                asTyped.put(reading, word);
            } else {
                byKana.putIfAbsent(kana, word);
                longest = Math.max(longest, kana.length());
            }
        });
    }

    /** As it is stored: lower case, without the spaces around it. */
    public static String clean(String reading) {
        return reading.strip().toLowerCase(Locale.ROOT);
    }

    /** One word of romaji, kana, or letters and digits. */
    public static boolean validReading(String reading) {
        return reading.length() <= MAX_READING && reading.matches("[a-z0-9'-]*[a-z][a-z0-9'-]*|[ぁ-ゖァ-ヶー]+");
    }

    public static boolean validWord(String word) {
        return !word.isBlank() && word.length() <= MAX_WORD && word.chars().noneMatch(c -> c < 0x20 || c == '§' || c == 0x7F);
    }

    /** The entries, sorted by reading. */
    public Map<String, String> entries() {
        return new TreeMap<>(entries);
    }

    public String get(String reading) {
        return entries.get(reading);
    }

    /** The entry with the same reading, also in another spelling, or null. */
    public String same(String reading) {
        String kana = kana(reading);
        return entries.keySet().stream().filter(r -> r.equals(reading) || kana != null && kana.equals(kana(r)))
                .findFirst().orElse(null);
    }

    public Dictionary with(String reading, String word) {
        Map<String, String> next = new HashMap<>(entries);
        String old = same(reading);
        if (old != null) {
            next.remove(old);
        }
        next.put(reading, word);
        return new Dictionary(next);
    }

    public Dictionary without(String reading) {
        Map<String, String> next = new HashMap<>(entries);
        next.remove(reading);
        return new Dictionary(next);
    }

    /** Readings that mean the same as an earlier one, which only happens in a file edited by hand. */
    public List<String> repeated() {
        List<String> out = new ArrayList<>();
        Map<String, String> seen = new HashMap<>();
        entries().keySet().forEach(r -> {
            String kana = kana(r);
            if (kana != null && seen.putIfAbsent(kana, r) != null) {
                out.add(r);
            }
        });
        return out;
    }

    /** What a word that is not read as romaji is written as, or null. */
    String asTyped(String word) {
        return asTyped.get(word);
    }

    boolean knows(String word) {
        String kana = Romaji.toKana(word);
        return asTyped.containsKey(word) || kana != null && byKana.containsKey(kana);
    }

    /**
     * The longest reading that {@code kana} starts with, or null.
     *
     * @param boundary whether a word ends at a position
     */
    Hit find(String kana, IntPredicate boundary) {
        for (int n = Math.min(longest, kana.length()); n > 0; n--) {
            String word = n >= MIN_PART || boundary.test(n) ? byKana.get(kana.substring(0, n)) : null;
            if (word != null) {
                return new Hit(word, n);
            }
        }
        return null;
    }

    int longestReading() {
        return longest;
    }

    private static String kana(String reading) {
        if (reading.charAt(0) < 0x80) {
            return Romaji.toKana(reading);
        }
        StringBuilder out = new StringBuilder(reading);
        for (int i = 0; i < out.length(); i++) {
            char c = out.charAt(i);
            if (c >= 'ァ' && c <= 'ヶ') {
                out.setCharAt(i, (char) (c - 'ァ' + 'ぁ'));
            }
        }
        return out.toString();
    }
}
