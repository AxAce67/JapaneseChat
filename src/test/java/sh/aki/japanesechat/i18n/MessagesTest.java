package sh.aki.japanesechat.i18n;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MessagesTest {

    private static final Pattern ARG = Pattern.compile("\\{(\\d)}");

    @Test
    void bundlesHaveTheSameKeysAndArguments() throws IOException {
        Map<String, String> en = Messages.bundled("en");
        for (String lang : Messages.BUNDLED) {
            Map<String, String> other = Messages.bundled(lang);
            assertEquals(new TreeSet<>(en.keySet()), new TreeSet<>(other.keySet()), lang);
            for (String key : en.keySet()) {
                assertEquals(args(en.get(key)), args(other.get(key)), lang + " " + key);
            }
        }
    }

    @Test
    void everyKeyUsedInCodeExists() throws IOException {
        Map<String, String> en = Messages.bundled("en");
        Pattern literal = Pattern.compile("\"((?:error|state|status|convert|view|dict|test|reload|usage|help)\\.[a-z.-]+)\"");
        try (Stream<Path> files = Files.walk(Path.of("src/main/java"))) {
            // config paths look like message keys, so the config code and the main class are skipped
            for (Path f : files.filter(p -> p.toString().endsWith(".java") && !p.toString().contains("/config/")
                    && !p.endsWith("JapaneseChatPlugin.java")).toList()) {
                Matcher m = literal.matcher(Files.readString(f));
                while (m.find()) {
                    String key = m.group(1);
                    if (!key.endsWith(".")) {
                        assertTrue(en.containsKey(key), f.getFileName() + ": " + key);
                    }
                }
            }
        }
    }

    @Test
    void argumentsCannotInjectTags() {
        Component c = Messages.render("<red>Hi {0}", "<green>evil");
        assertEquals("Hi <green>evil", PlainTextComponentSerializer.plainText().serialize(c));
    }

    @Test
    void componentArgumentsKeepTheirStyle() {
        Component c = Messages.render("<gray>to {0}", Component.text("Lobby", NamedTextColor.GREEN));
        assertEquals("to Lobby", PlainTextComponentSerializer.plainText().serialize(c));
        assertTrue(c.toString().contains("green"));
    }

    /** The console shows a command it cannot click, and no marks that its font may lack. */
    @Test
    void buttonsCarryTheirCommand() {
        Component c = Messages.render("<ok>Done {0} <button:'/x go {0}':'Go'>", 3);
        assertEquals("✔ Done 3 [Go]", PlainTextComponentSerializer.plainText().serialize(c));
        assertTrue(c.toString().contains("/x go 3"), c.toString());
    }

    @Test
    void everyMessageParses() throws IOException {
        Pattern left = Pattern.compile("<(/?(ok|warn|no|info|row|cmd|suggest|button|fill|gray|dark_gray|white|green|red|yellow|gold|aqua|b)\\b|arg)|\\{\\d");
        for (String lang : Messages.BUNDLED) {
            for (Map.Entry<String, String> e : Messages.bundled(lang).entrySet()) {
                String text = PlainTextComponentSerializer.plainText()
                        .serialize(Messages.render(e.getValue(), 0, 1, 2, 3, 4, 5, 6, 7, 8));
                assertTrue(!left.matcher(text).find(), lang + " " + e.getKey() + ": " + text);
            }
        }
    }

    private static TreeSet<String> args(String template) {
        TreeSet<String> s = new TreeSet<>();
        Matcher m = ARG.matcher(template);
        while (m.find()) {
            s.add(m.group(1));
        }
        return s;
    }

    @Test
    void leavesOutWhatCannotBeUsed(@TempDir Path dir) throws IOException {
        Files.writeString(dir.resolve("messages_en.properties"), "reload.done=\u00a7aDone\nconvert.on=<green>Yes");
        Files.write(dir.resolve("messages_ja.properties"), "reload.done=完了".getBytes(Charset.forName("Shift_JIS")));
        Messages m = Messages.load("en", dir);
        assertEquals(2, m.warnings().size());
        assertEquals("<green>Yes", m.raw("en", "convert.on"));
        assertEquals(Messages.bundled("en").get("reload.done"), m.raw("en", "reload.done"));
        assertEquals(Messages.bundled("ja").get("reload.done"), m.raw("ja", "reload.done"));
    }
}
