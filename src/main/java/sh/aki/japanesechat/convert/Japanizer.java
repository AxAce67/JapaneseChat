package sh.aki.japanesechat.convert;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Decides whether a chat message is romaji and turns it into hiragana.
 *
 * <p>The message is split into words. Words with capital letters, URLs and known names (players)
 * are kept as they are. Other words that are not romaji are kept too, as long as they are few
 * (at most one for every three converted words); with more of them the message is treated as English.
 */
public final class Japanizer {

    private static final Pattern URL = Pattern.compile("(?i)^(https?://|www\\.).+|.+\\.(com|net|org|jp|io|gg)(/.*)?$|.+\\..+/.*");
    /** "www" is laughter, on its own or after a word. */
    private static final Pattern LAUGHTER = Pattern.compile("(.*[^w])?(w+)");
    /** English words that also read as romaji. A message of nothing else is English. */
    private static final Set<String> ENGLISH = Set.of("no", "me", "go", "do", "be", "he", "we", "hi", "bye", "home", "game",
            "time", "done", "gone", "none", "nope", "here", "hero", "zone", "some", "use", "save", "move", "have", "give",
            "were", "die", "hide", "fire", "sure");
    /** The same for words that are as likely Japanese: they only count next to one of the others. */
    private static final Set<String> EITHER = Set.of("a", "i", "to", "so", "too", "are", "one", "take", "make", "made",
            "same", "name", "more");

    /** A run of converted words, or a word kept as written. */
    public record Part(String text, boolean japanese) {
    }

    /** The converted message as parts. Converted words next to each other form one part. */
    public record Result(List<Part> parts) {

        public String kana() {
            return join(Function.identity());
        }

        /** Applies {@code convert} to the Japanese parts only, such as kana to kanji. */
        public String join(Function<String, String> convert) {
            StringBuilder out = new StringBuilder();
            for (Part p : parts) {
                if (!out.isEmpty()) {
                    out.append(' ');
                }
                out.append(p.japanese() ? convert.apply(p.text()) : p.text());
            }
            return out.toString();
        }
    }

    private Japanizer() {
    }

    /** @param keep words to leave unchanged, compared in lower case (for example player names) */
    public static Optional<Result> convert(String message, Predicate<String> keep) {
        if (message == null || message.isBlank() || !message.chars().allMatch(c -> c >= 0x20 && c < 0x7F)) {
            return Optional.empty();
        }
        String[] words = message.strip().split("\\s+");
        if (english(words)) {
            return Optional.empty();
        }
        List<Part> parts = new ArrayList<>();
        int converted = 0;
        int unknown = 0;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            String lower = word.toLowerCase(Locale.ROOT);
            boolean keepWord = !word.equals(lower) || URL.matcher(word).matches() || isKept(lower, keep)
                    || word.chars().noneMatch(Character::isLetter);
            String laughter = null;
            if (!keepWord) {
                Matcher m = LAUGHTER.matcher(word);
                if (m.matches() && m.group(1) == null) {
                    keepWord = true;
                } else if (m.matches() && m.group(2).length() > 1) {
                    String stem = Romaji.toKana(m.group(1));
                    if (stem != null && stem.length() > 1) { // not "aww"
                        word = m.group(1);
                        laughter = m.group(2);
                    }
                }
            }
            String kana = keepWord ? null : particle(word, i > 0 && i < words.length - 1);
            if (kana == null) {
                if (!keepWord) {
                    unknown++;
                }
                parts.add(new Part(word, false));
                continue;
            }
            converted++;
            int last = parts.size() - 1;
            if (last >= 0 && parts.get(last).japanese()) {
                // Japanese has no spaces between words.
                parts.set(last, new Part(parts.get(last).text() + kana, true));
            } else {
                parts.add(new Part(kana, true));
            }
            if (laughter != null) {
                parts.add(new Part(laughter, false));
            }
        }
        if (converted == 0 || unknown * 3 > converted) {
            return Optional.empty();
        }
        return Optional.of(new Result(List.copyOf(parts)));
    }

    /** Kana for one word. The particles wa, o and e are written は, を and へ. */
    private static String particle(String word, boolean between) {
        return switch (word) {
            case "wa" -> "は";
            case "o" -> between ? "を" : "お";
            case "e" -> between ? "へ" : "え";
            default -> Romaji.toKana(word);
        };
    }

    /** Whether a word is one to keep, also with punctuation around it, as in "steve," or "@steve". */
    private static boolean isKept(String lower, Predicate<String> keep) {
        String end = lower.replaceFirst("[^a-z0-9_]+$", "");
        return keep.test(lower) || keep.test(end) || keep.test(end.replaceFirst("^[^a-z0-9_]+", ""));
    }

    private static boolean english(String[] words) {
        boolean sure = false;
        for (String word : words) {
            String bare = word.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
            if (ENGLISH.contains(bare)) {
                sure = true;
            } else if (!bare.isEmpty() && !EITHER.contains(bare)) {
                return false;
            }
        }
        return sure;
    }

    public static Optional<String> toKana(String message, Predicate<String> keep) {
        return convert(message, keep).map(Result::kana);
    }
}
