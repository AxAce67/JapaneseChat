package sh.aki.japanesechat.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import sh.aki.japanesechat.convert.Dictionary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WordFileTest {

    @Test
    void wordsComeBackAsTheyWereSaved(@TempDir Path dir) {
        Path at = dir.resolve("dictionary.yml");
        Map<String, String> words = Map.of("sakurajou", "桜城", "no", "ノー: \"no\" # 1", "123a", "007", "らーめん", "ラーメン <red>");
        WordFile file = new WordFile(at);
        file.load();
        assertTrue(file.save(new Dictionary(words)));
        WordFile again = new WordFile(at);
        again.load();
        assertEquals(words, again.get().entries());
        assertEquals(0, again.warnings().size());
        assertTrue(again.save(Dictionary.EMPTY));
        again.load();
        assertEquals(Map.of(), again.get().entries());
        assertEquals(0, again.warnings().size());
    }

    @Test
    void aFileWithAMistakeIsNotOverwritten(@TempDir Path dir) throws IOException {
        Path at = dir.resolve("dictionary.yml");
        WordFile file = new WordFile(at);
        file.save(new Dictionary(Map.of("a", "亜")));
        for (String text : new String[]{"words:\n  a: 亜\n b: [", "words: abc", "words:\n  a: 亜\n  two words: x"}) {
            Files.writeString(at, text);
            file.load();
            assertEquals(1, file.warnings().size(), text);
            assertEquals(Map.of("a", "亜"), file.get().entries(), text);
            assertFalse(file.save(Dictionary.EMPTY), text);
            assertEquals(text, Files.readString(at));
        }
    }

    @Test
    void conflictingSpellingsAreStableAndProtected(@TempDir Path dir) throws IOException {
        Path path = dir.resolve("dict.yml");
        for (String pair : new String[]{"syou: 章\n  shou: 翔", "shou: 翔\n  syou: 章", "shou: 翔\n  SHOU: 章"}) {
            String original = "words:\n  " + pair + "\n";
            Files.writeString(path, original);
            WordFile file = new WordFile(path);
            file.load();
            assertFalse(file.warnings().isEmpty());
            assertEquals("shou", file.get().same("しょう"));
            assertFalse(file.save(Dictionary.EMPTY));
            assertEquals(original, Files.readString(path));
        }
    }
}
