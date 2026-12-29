package sh.aki.japanesechat.convert;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EnglishWordsTest {
    @Test
    void ambiguousWordsNeedContextAndTheDictionaryHasPriority() {
        String[] words = {"One", "GAME!"};
        assertTrue(EnglishWords.matches(words, Dictionary.EMPTY));
        assertFalse(EnglishWords.matches(new String[]{"one"}, Dictionary.EMPTY));
        assertFalse(EnglishWords.matches(words, new Dictionary(java.util.Map.of("game", "ゲーム"))));
    }
}
