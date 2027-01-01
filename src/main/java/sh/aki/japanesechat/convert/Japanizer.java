package sh.aki.japanesechat.convert;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Decides whether a chat message is romaji and turns it into hiragana.
 *
 * <p>The message is split into words. Words with capital letters, URLs and known names (players)
 * are kept as they are. A capital at the start of a sentence, which phones type by themselves, does not count. Other words that are not romaji are kept too, as long as they are few
 * (at most one for every three converted words); with more of them the message is treated as English.
 * Words of the {@link Dictionary} are written as it says.
 */
public final class Japanizer {

    private static final Pattern URL = Pattern.compile("(?i)^(https?://|www\\.).+|.+\\.(com|net|org|jp|io|gg)(/.*)?$|.+\\..+/.*");
    /** "www" is laughter, on its own or after a word. */
    private static final Pattern LAUGHTER = Pattern.compile("(.*[^w])?(w+)");
    /** What a phone makes of the first word of a sentence. */
    private static final Pattern FIRST_CAPITAL = Pattern.compile("[A-Z][^A-Z]*[a-z][^A-Z]*");
    /** The English spelling of place names, which would be read as ときょ and so on. */
    private static final Set<String> PLACES = Set.of("tokyo", "kyoto", "osaka", "kobe");

    /**
     * Sent in place of a word of the dictionary, so that the words around it are still read as one sentence:
     * without it, いこう came out as 以降. Katakana is never typed and comes back as it is.
     */
    private static final String STAND_IN = "ヒロシ";

    /** Stay kana right after a word of the dictionary when read alone, where は could come out as 葉. */
    private static final Set<String> PARTICLES = Set.of("は", "が", "を", "に", "へ", "と", "も", "の", "で", "や", "か", "ね",
            "よ", "な", "から", "まで", "より", "には", "では", "とは", "にも", "でも", "だ", "です", "だよ", "だね", "ですか", "ですね");

    /** KANA: a run of converted words. WORD: from the dictionary. PARTICLE: right after a WORD. KEPT: as it was typed. */
    public enum Kind { KANA, WORD, PARTICLE, KEPT }

    public record Part(String text, Kind kind) {
    }

    /** The converted message as parts. Converted words next to each other form one part. */
    public record Result(List<Part> parts) {

        public String kana() {
            return join(Function.identity());
        }

        /** Applies {@code convert} to the kana only, such as kana to kanji. It never gets a word of the dictionary. */
        public String join(Function<String, String> convert) {
            StringBuilder out = new StringBuilder();
            for (int i = 0, end; i < parts.size(); i = end) {
                end = i + 1;
                if (!out.isEmpty()) {
                    out.append(' ');
                }
                if (parts.get(i).kind() == Kind.KEPT) {
                    out.append(parts.get(i).text());
                    continue;
                }
                // Japanese has no spaces between words.
                while (end < parts.size() && parts.get(end).kind() != Kind.KEPT) {
                    end++;
                }
                out.append(sentence(parts.subList(i, end), convert));
            }
            return out.toString();
        }

        private static String sentence(List<Part> parts, Function<String, String> convert) {
            List<String> words = parts.stream().filter(p -> p.kind() == Kind.WORD).map(Part::text).toList();
            if (!words.isEmpty() && parts.stream().anyMatch(p -> p.kind() == Kind.KANA)) {
                String[] around = convert.apply(parts.stream().map(p -> p.kind() == Kind.WORD ? STAND_IN : p.text())
                        .collect(Collectors.joining())).split(STAND_IN, -1);
                if (around.length == words.size() + 1) {
                    StringBuilder out = new StringBuilder(around[0]);
                    for (int i = 0; i < words.size(); i++) {
                        out.append(words.get(i)).append(around[i + 1]);
                    }
                    return out.toString();
                } // else it did not come back as it was: each part alone
            }
            return parts.stream().map(p -> p.kind() == Kind.KANA ? convert.apply(p.text()) : p.text())
                    .collect(Collectors.joining());
        }
    }

    /** One typed word. {@code kana} is null for one that stays as it is. */
    private record Token(String text, String kana, String laughter, boolean unknown) {
    }

    /** Keep punctuation and emoji verbatim. Never split URLs or mixed-script words for conversion. */
    public static Optional<String> mixed(String text, Predicate<String> keep, Dictionary dictionary) {
        if (text == null || text.codePoints().anyMatch(c -> Character.isISOControl(c)
                || c >= 128 && Character.isLetterOrDigit(c))) return Optional.empty();
        var chunks = java.util.regex.Pattern.compile("\\S+").matcher(text);
        StringBuilder out = new StringBuilder();
        int start = 0;
        boolean any = false;
        while (chunks.find()) {
            String word = chunks.group();
            if (word.chars().allMatch(c -> c < 128)) continue;
            boolean url = URL.matcher(word).matches() || word.contains("://");
            var parts = java.util.regex.Pattern.compile("[^\\x00-\\x7f]+").matcher(word);
            while (parts.find()) {
                int end = url ? chunks.start() : chunks.start() + parts.start();
                String raw = text.substring(start, end);
                var converted = convert(raw, keep, dictionary);
                if (converted.isPresent()) {
                    out.append(raw, 0, raw.length() - raw.stripLeading().length());
                    out.append(converted.get().kana());
                    out.append(raw.substring(raw.stripTrailing().length()));
                    any = true;
                } else out.append(raw);
                start = url ? chunks.end() : chunks.start() + parts.end();
                out.append(text, end, start);
                if (url) break;
            }
        }
        String tail = text.substring(start);
        var last = convert(tail, keep, dictionary);
        if (last.isPresent()) {
            out.append(tail, 0, tail.length() - tail.stripLeading().length());
            out.append(last.get().kana()).append(tail.substring(tail.stripTrailing().length()));
            any = true;
        } else out.append(tail);
        return any ? Optional.of(out.toString()) : Optional.empty();
    }

    private Japanizer() {
    }

    /** @param keep words to leave unchanged, compared in lower case (for example player names) */
    public static Optional<Result> convert(String message, Predicate<String> keep) {
        return convert(message, keep, Dictionary.EMPTY);
    }

    public static Optional<Result> convert(String message, Predicate<String> keep, Dictionary dictionary) {
        if (message == null || message.isBlank() || !message.chars().allMatch(c -> c >= 0x20 && c < 0x7F)) {
            return Optional.empty();
        }
        String[] words = message.strip().split("\\s+");
        if (EnglishWords.matches(words, dictionary)) {
            return Optional.empty();
        }
        Token[] tokens = new Token[words.length];
        for (int i = 0; i < words.length; i++) {
            boolean starts = i == 0 || words[i - 1].matches(".*[.!?]");
            tokens[i] = read(starts ? withoutCapital(words[i], keep, dictionary) : words[i], i > 0 && i < words.length - 1, keep);
        }
        List<Part> parts = new ArrayList<>();
        int converted = 0;
        int unknown = 0;
        for (int i = 0; i < tokens.length; i++) {
            Token t = tokens[i];
            if (t.kana() == null) {
                String word = t.unknown() ? asTyped(t.text(), dictionary) : null;
                if (word != null) {
                    converted++;
                    parts.add(new Part(word, Kind.WORD));
                } else {
                    unknown += t.unknown() ? 1 : 0;
                    parts.add(new Part(t.text(), Kind.KEPT));
                }
                continue;
            }
            Match match = match(tokens, i, dictionary);
            if (match == null) {
                converted++;
                add(parts, t.kana());
            } else {
                Dictionary.Hit hit = match.hit();
                parts.add(new Part(hit.word(), Kind.WORD));
                int read = 0;
                while (read < hit.length()) {
                    converted++;
                    read += tokens[i++].kana().length();
                }
                t = tokens[--i];
                if (read > hit.length()) {
                    add(parts, match.reading().substring(hit.length(), read));
                }
            }
            if (t.laughter() != null) {
                parts.add(new Part(t.laughter(), Kind.KEPT));
            }
        }
        if (converted == 0 || unknown * 3 > converted) {
            return Optional.empty();
        }
        return Optional.of(new Result(List.copyOf(parts)));
    }

    private record Match(Dictionary.Hit hit, String reading) {}

    /** Only read as far as the longest key. Keep the last token whole for punctuation and unmatched suffixes. */
    private static Match match(Token[] tokens, int start, Dictionary dictionary) {
        int limit = dictionary.longestReading();
        if (limit == 0) return null;
        StringBuilder run = new StringBuilder();
        Set<Integer> ends = new HashSet<>();
        for (int k = start; k < tokens.length && run.length() < limit; k++) {
            Token token = tokens[k];
            if (token.kana() == null) break;
            run.append(token.kana());
            ends.add(run.length());
            if (token.laughter() != null) break;
        }
        String reading = run.toString();
        Dictionary.Hit hit = dictionary.find(reading, n -> ends.contains(n) || !Character.isLetter(reading.charAt(n)));
        return hit == null ? null : new Match(hit, reading);
    }

    private static void add(List<Part> parts, String kana) {
        int last = parts.size() - 1;
        if (last >= 0 && parts.get(last).kind() == Kind.KANA) {
            parts.set(last, new Part(parts.get(last).text() + kana, Kind.KANA));
        } else if (last >= 0 && parts.get(last).kind() == Kind.WORD && PARTICLES.contains(kana)) {
            parts.add(new Part(kana, Kind.PARTICLE));
        } else {
            parts.add(new Part(kana, Kind.KANA));
        }
    }

    /** The word in lower case if it is Japanese with a capital at its start; anything else as it was typed. */
    private static String withoutCapital(String word, Predicate<String> keep, Dictionary dictionary) {
        String lower = word.toLowerCase(Locale.ROOT);
        if (!FIRST_CAPITAL.matcher(word).matches() || isKept(lower, keep)) {
            return word;
        }
        String bare = lower.replaceAll("[^a-z]", "");
        if (dictionary.knows(bare)) {
            return lower;
        }
        return EnglishWords.unambiguous(bare) || PLACES.contains(bare) || read(lower, false, keep).kana() == null ? word : lower;
    }

    private static Token read(String word, boolean between, Predicate<String> keep) {
        String lower = word.toLowerCase(Locale.ROOT);
        if (!word.equals(lower) || URL.matcher(word).matches() || isKept(lower, keep)
                || word.chars().noneMatch(Character::isLetter)) {
            return new Token(word, null, null, false);
        }
        String laughter = null;
        Matcher m = LAUGHTER.matcher(word);
        if (m.matches() && m.group(1) == null) {
            return new Token(word, null, null, false);
        }
        if (m.matches() && m.group(2).length() > 1) {
            String stem = Romaji.toKana(m.group(1));
            if (stem != null && stem.length() > 1) { // not "aww"
                word = m.group(1);
                laughter = m.group(2);
            }
        }
        String kana = particle(word, between);
        return new Token(word, kana, laughter, kana == null);
    }

    /** A word such as "gg" from the dictionary, also with punctuation after it, or null. */
    private static String asTyped(String word, Dictionary dictionary) {
        String bare = word.replaceFirst("[^a-z0-9]+$", "");
        String found = dictionary.asTyped(bare);
        return found == null ? dictionary.asTyped(word) : found + Romaji.toKana(word.substring(bare.length()));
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

    public static Optional<String> toKana(String message, Predicate<String> keep) {
        return convert(message, keep).map(Result::kana);
    }
}
