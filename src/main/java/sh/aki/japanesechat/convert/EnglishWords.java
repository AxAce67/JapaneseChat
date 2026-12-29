package sh.aki.japanesechat.convert;

import java.util.Locale;
import java.util.Set;

/** Recognises English chat without overriding an explicit dictionary entry. */
final class EnglishWords {
    private EnglishWords() {}

    /** English words that also read as romaji. A message of nothing else is English. */
    private static final Set<String> ENGLISH = Set.of("no", "me", "go", "do", "be", "he", "we", "hi", "bye", "home", "game",
            "time", "done", "gone", "none", "nope", "here", "hero", "zone", "some", "use", "save", "move", "have", "give",
            "were", "die", "hide", "fire", "sure");
    /** The same for words that are as likely Japanese: they only count next to one of the others. */
    private static final Set<String> EITHER = Set.of("a", "i", "to", "so", "too", "are", "one", "take", "make", "made",
            "same", "name", "more");

    static boolean unambiguous(String bare) {
        return ENGLISH.contains(bare);
    }

    static boolean matches(String[] words, Dictionary dictionary) {
        boolean sure = false;
        for (String word : words) {
            String bare = word.toLowerCase(Locale.ROOT).replaceAll("[^a-z]", "");
            if (!bare.isEmpty() && dictionary.knows(bare)) {
                return false;
            } else if (ENGLISH.contains(bare)) {
                sure = true;
            } else if (!bare.isEmpty() && !EITHER.contains(bare)) {
                return false;
            }
        }
        return sure;
    }
}
