package sh.aki.japanesechat.chat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ChatListenerTest {
    @Test
    void viewerPreferenceOnlyChangesTheSuffix() {
        String text = "\uF8FE name: hello\uF8FE";
        String marker = java.util.UUID.randomUUID().toString();
        var rendered = Component.text(text).append(Component.text(marker));
        var plain = PlainTextComponentSerializer.plainText();
        assertEquals(text, plain.serialize(ChatListener.insert(rendered, marker, Component.empty())));
        assertEquals(text + " あ", plain.serialize(ChatListener.insert(rendered, marker, Component.text(" あ"))));
    }
}
