package sh.aki.japanesechat.convert;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class JapanizerTest {

    private static final Predicate<String> NONE = w -> false;

    private static Optional<String> kana(String s) {
        return Japanizer.toKana(s, NONE);
    }

    @Test
    void convertsSentences() {
        assertEquals(Optional.of("こんにちは"), kana("konnichiha"));
        assertEquals(Optional.of("きょうはいいてんき"), kana("kyou wa ii tenki"));
        assertEquals(Optional.of("あした3じにあおう"), kana("ashita 3ji ni aou"));
    }

    @Test
    void leavesEnglishAlone() {
        assertEquals(Optional.empty(), kana("hello world"));
        assertEquals(Optional.empty(), kana("ok desu"));
        assertEquals(Optional.empty(), kana("i like this game"));
        assertEquals(Optional.empty(), kana("gg"));
        assertEquals(Optional.empty(), kana("lol"));
    }

    @Test
    void keepsCapitalsUrlsAndNames() {
        assertEquals(Optional.of("OK です"), kana("OK desu"));
        assertEquals(Optional.of("https://example.com みて"), kana("https://example.com mite"));
        assertEquals(Optional.of("steve さん"), Japanizer.toKana("steve san", Set.of("steve")::contains));
        assertEquals(Optional.of("これ OK です"), kana("kore OK desu"));
    }

    @Test
    void readsACapitalAtTheStartOfASentence() {
        assertEquals(Optional.of("おはよう"), kana("Ohayou"));
        assertEquals(Optional.of("おはよう！"), kana("Ohayou!"));
        assertEquals(Optional.of("きょうはいいてんき"), kana("Kyou ha ii tenki"));
        assertEquals(Optional.of("そう。きょうはいく"), kana("Sou. Kyou ha iku"));
        assertEquals(Optional.of("すごい www"), kana("Sugoiwww"));
        assertEquals("桜城に[いく]", dict("Sakurajou ni iku"));
        assertEquals("おつかれさま", dict("Gg"));
    }

    @Test
    void keepsOtherCapitals() {
        assertEquals(Optional.of("きょう Tokyo にいく"), kana("kyou Tokyo ni iku"));
        assertEquals(Optional.of("Tokyo にいく"), kana("Tokyo ni iku"));
        assertEquals(Optional.of("Hello みんな"), kana("Hello minna"));
        assertEquals(Optional.of("No, ちがう"), kana("No, chigau"));
        assertEquals(Optional.of("PvP しよう"), kana("PvP shiyou"));
        assertEquals(Optional.of("Mite, きて"), Japanizer.toKana("Mite, kite", Set.of("mite")::contains));
        for (String s : new String[]{"Hello", "Hi", "No", "Me too", "Go home", "I like this game", "OHAYOU", "Nice", "Lol", "Tokyo", "I"}) {
            assertEquals(Optional.empty(), kana(s), s);
        }
    }

    @Test
    void keepsAFewUnknownWords() {
        assertEquals(Optional.of("さっきの boss つよすぎでしょ"), kana("sakki no boss tsuyosugidesyo"));
    }

    @Test
    void onlyJapanesePartsAreConvertedFurther() {
        Japanizer.Result r = Japanizer.convert("kore OK desu", NONE).orElseThrow();
        assertEquals("[これ] OK [です]", r.join(k -> "[" + k + "]"));
    }

    @Test
    void skipsMessagesWithNothingToConvert() {
        assertEquals(Optional.empty(), kana("123"));
        assertEquals(Optional.empty(), kana("OK"));
        assertEquals(Optional.empty(), kana("   "));
        assertEquals(Optional.empty(), kana("こんにちは"));
        assertEquals(Optional.empty(), kana("konnichiha 世界"));
    }

    @Test
    void keepsNamesWithPunctuation() {
        Predicate<String> steve = Set.of("steve")::contains;
        assertEquals(Optional.of("steve, きて"), Japanizer.toKana("steve, kite", steve));
        assertEquals(Optional.of("@steve きて"), Japanizer.toKana("@steve kite", steve));
    }

    @Test
    void readsLaughter() {
        assertEquals(Optional.of("すごい www"), kana("sugoi www"));
        assertEquals(Optional.of("まじ w"), kana("maji w"));
        assertEquals(Optional.of("やばい www"), kana("yabaiwww"));
        assertEquals(Optional.empty(), kana("www"));
        assertEquals(Optional.empty(), kana("aww"));
        assertEquals(Optional.empty(), kana("ewww"));
    }

    @Test
    void readsParticles() {
        assertEquals(Optional.of("ごはんをたべる"), kana("gohan o taberu"));
        assertEquals(Optional.of("がっこうへいく"), kana("gakkou e iku"));
        assertEquals(Optional.of("え、ほんとう？"), kana("e, hontou?"));
    }

    @Test
    void leavesShortEnglishAlone() {
        for (String s : new String[]{"no", "No", "me too", "hi", "go home", "no no no", "bye!", "to be", "game time"}) {
            assertEquals(Optional.empty(), kana(s), s);
        }
        assertEquals(Optional.of("あれ？"), kana("are?"));
        assertEquals(Optional.of("めがいたい"), kana("me ga itai"));
    }

    private static final Dictionary WORDS = new Dictionary(Map.of("sakurajou", "桜城", "sakura", "SAKURA", "gg", "おつかれさま",
            "ha-to", "ハート", "ki", "樹", "エンダーマン", "エンダーマン", "home", "ホーム"));

    private static String dict(String s) {
        // An answer without the word that stood in for them: each part is asked for alone.
        return Japanizer.convert(s, Set.of("steve")::contains, WORDS)
                .map(r -> r.join(k -> k.contains("ヒロシ") ? "" : "[" + k + "]")).orElse(null);
    }

    @Test
    void dictionaryWordsAreWrittenAsTheServerSays() {
        assertEquals("桜城に[いく]", dict("sakurajou ni iku"));
        assertEquals("[きょう]桜城に[いく]", dict("kyou sakurajouni iku"));
        assertEquals("[きょう]桜城で", dict("kyou sakura jou de"), "the longest reading, over words, in any spelling");
        assertEquals("SAKURAが[きれい]", dict("sakuraga kirei"), "ki is not a word of its own here");
        assertEquals("樹を[きる]", dict("ki o kiru"));
        assertEquals("桜城[！]", dict("sakurajou!"));
        assertEquals("桜城は[どこ？]", dict("sakurajou wa doko?"));
        assertEquals("[あさくらい]", dict("asa kurai"), "only from the start of a word");
        assertEquals("エンダーマン[きた]", dict("enda-man kita"));
        assertEquals("桜城 www", dict("sakurajouwww"));
        assertEquals("steve [きて]", dict("steve kite"));
    }

    private static String kanji(String s, Map<String, String> answers) {
        return Japanizer.convert(s, NONE, WORDS).orElseThrow().join(k -> {
            String answer = answers.get(k);
            assertNotNull(answer, "asked for " + k);
            return answer;
        });
    }

    @Test
    void wordsAroundADictionaryWordAreReadTogether() {
        assertEquals("桜城に行こう", kanji("sakurajou ni ikou", Map.of("ヒロシにいこう", "ヒロシに行こう")));
        assertEquals("桜城からSAKURAまで歩く OK 桜城に", kanji("sakurajou kara sakura made aruku OK sakurajou ni",
                Map.of("ヒロシからヒロシまであるく", "ヒロシからヒロシまで歩く")));
        assertEquals("桜城に以降", kanji("sakurajou ni ikou", Map.of("ヒロシにいこう", "博に行こう", "いこう", "以降")),
                "each part alone when the word did not come back");
        assertEquals("桜城に", kanji("sakurajou ni", Map.of()), "nothing to ask for");
        Dictionary same = new Dictionary(Map.of("hiro", "ヒロシ", "sakura", "桜"));
        assertEquals("ヒロシと桜[だけ]", Japanizer.convert("hiro to sakura dake", NONE, same).orElseThrow()
                .join(k -> k.replace("だけ", "[だけ]")));
    }

    @Test
    void dictionaryWordsNeedNotBeRomaji() {
        assertEquals("おつかれさま", dict("gg"));
        assertEquals("おつかれさま！", dict("gg!"));
        assertEquals("[みんな]おつかれさま", dict("minna gg"));
        assertEquals("ホーム", dict("home"));
        assertNull(dict("hello world"));
        assertNull(dict("i like this game"));
    }

    @Test
    void dictionaryKeepsOneEntryPerReading() {
        Dictionary d = Dictionary.EMPTY.with("syouta", "翔太").with("shouta", "正太");
        assertEquals(Map.of("shouta", "正太"), d.entries());
        assertEquals("shouta", d.same("しょうた"));
        assertEquals("shouta", d.same("ショウタ"));
        assertEquals(Map.of(), d.without("shouta").entries());
        for (String s : new String[]{"", "a b", "漢字", "a.b", "123", "x".repeat(33)}) {
            assertFalse(Dictionary.validReading(s), s);
        }
        assertFalse(Dictionary.validWord("§aX"));
    }

    @Test
    void keepsLinksWithoutAKnownEnding() {
        assertEquals(Optional.of("みて youtu.be/abc"), kana("mite youtu.be/abc"));
    }

    @Test
    void kanaCollisionUsesTheSameReadingForDisplayAndEdits() {
        var words = new Dictionary(Map.of("syou", "章", "shou", "翔"));
        assertEquals("翔", words.find("しょう", end -> true).word());
        assertEquals("賞", words.with("shou", "賞").find("しょう", end -> true).word());
    }

    @Test
    void boundedLookupKeepsSuffixAndDoesNotConsumeTheFollowingToken() {
        var words = new Dictionary(Map.of("sakura", "桜"));
        assertEquals("桜だよね", Japanizer.convert("sakuradayo ne", NONE, words).orElseThrow().kana());
        assertEquals("桜桜", Japanizer.convert("sa kura sakura", NONE, words).orElseThrow().kana());
    }

    @Test
    void localMixedSymbols() {
        assertEquals(Optional.of("こんにちは 😊"), Japanizer.mixed("konnichiha 😊", NONE, Dictionary.EMPTY));
        assertEquals(Optional.of("こんにちは！"), Japanizer.mixed("konnichiha！", NONE, Dictionary.EMPTY));
        assertEquals(Optional.of("😊 おはよう"), Japanizer.mixed("😊 ohayou", NONE, Dictionary.EMPTY));
        assertEquals(Optional.empty(), Japanizer.mixed("konnichiha 世界", NONE, Dictionary.EMPTY));
        assertEquals(Optional.empty(), Japanizer.mixed("go home😊", NONE, Dictionary.EMPTY));
        assertEquals(Optional.empty(), Japanizer.mixed("https://example.com/😊ohayou", NONE, Dictionary.EMPTY));
    }
}
