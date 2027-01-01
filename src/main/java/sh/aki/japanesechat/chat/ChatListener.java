package sh.aki.japanesechat.chat;

import io.papermc.paper.chat.ChatRenderer;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import sh.aki.japanesechat.JapaneseChatPlugin;
import sh.aki.japanesechat.config.PluginConfig;
import sh.aki.japanesechat.convert.Japanizer;

import java.util.Optional;
import java.util.concurrent.TimeUnit;

/**
 * Appends the conversion to chat messages. The existing renderer is wrapped, not replaced, so chat
 * formats from other plugins stay intact, and each viewer can hide conversions.
 */
public final class ChatListener implements Listener {

    private static final MiniMessage MM = MiniMessage.miniMessage();
    private final JapaneseChatPlugin plugin;

    public ChatListener(JapaneseChatPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player sender = event.getPlayer();
        if (!sender.hasPermission(JapaneseChatPlugin.USE) || !plugin.settings().get(sender.getUniqueId()).convert()) {
            return;
        }
        String text = PlainTextComponentSerializer.plainText().serialize(event.message());
        // Kanji needs a web request; a synchronous chat event (sent by a plugin) must not wait for it.
        Optional<String> converted = convert(text, event.isAsynchronous());
        if (converted.isEmpty()) {
            return;
        }
        Component suffix = MM.deserialize(plugin.config().format(), Placeholder.unparsed("converted", converted.get()));
        String marker = java.util.UUID.randomUUID().toString();
        ChatRenderer previous = event.renderer();
        event.renderer((source, name, message, viewer) -> {
            // Most renderers lay a message out once and hand the same result to everyone (Paper keeps it), so what
            // differs between viewers is put in afterwards.
            boolean show = !(viewer instanceof Player p) || p.equals(source) || plugin.settings().get(p.getUniqueId()).view();
            return insert(previous.render(source, name, message.append(Component.text(marker)), viewer),
                    marker, show ? suffix : Component.empty());
        });
    }

    /** Kana, then kanji if enabled and allowed. Empty when the text is not romaji. */
    public Optional<String> convert(String text, boolean mayBlock) {
        if (plugin.config().mixedSymbols() && text != null && text.codePoints().anyMatch(c -> c >= 128)) {
            // Mixed messages stay local even if kanji is enabled for plain romaji.
            return Japanizer.mixed(text, plugin.settings()::isPlayerName, plugin.words().get());
        }
        Optional<Japanizer.Result> result = Japanizer.convert(text, plugin.settings()::isPlayerName, plugin.words().get());
        if (result.isEmpty()) {
            return Optional.empty();
        }
        PluginConfig config = plugin.config();
        if (config.kanji() && mayBlock) {
            long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(config.timeoutMs());
            return Optional.of(result.get().join(kana -> plugin.kanji().convert(kana, deadline).orElse(kana)));
        }
        return Optional.of(result.get().kana());
    }

    static Component insert(Component rendered, String marker, Component suffix) {
        return rendered.replaceText(b -> b.matchLiteral(marker).replacement(suffix));
    }
}
