package sh.aki.japanesechat.command;

import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.bukkit.entity.Player;
import sh.aki.japanesechat.JapaneseChatPlugin;
import sh.aki.japanesechat.chat.PlayerSettings;
import sh.aki.japanesechat.convert.Dictionary;
import sh.aki.japanesechat.i18n.Messages;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** {@code /jp}: per-player switches, the dictionary, a conversion test and reload. */
public final class JpCommand implements TabExecutor {

    private static final int PAGE = 10;
    private final JapaneseChatPlugin plugin;

    public JpCommand(JapaneseChatPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        Messages m = plugin.messages();
        String sub = args.length == 0 ? "" : args[0].toLowerCase(Locale.ROOT);
        switch (sub) {
            case "" -> {
                header(sender);
                status(sender);
                commands(sender);
            }
            case "help" -> help(sender);
            case "on", "off" -> {
                if (sender instanceof Player p) {
                    plugin.settings().setConvert(p, sub.equals("on"));
                    m.send(p, sub.equals("on") ? "convert.on" : "convert.off");
                } else {
                    m.send(sender, "error.player-only");
                }
            }
            case "view" -> {
                if (!(sender instanceof Player p)) {
                    m.send(sender, "error.player-only");
                    return true;
                }
                if (args.length >= 2 && !args[1].equalsIgnoreCase("on") && !args[1].equalsIgnoreCase("off")) {
                    m.send(p, "usage.view");
                    return true;
                }
                boolean on = args.length >= 2
                        ? args[1].equalsIgnoreCase("on")
                        : !plugin.settings().get(p.getUniqueId()).view();
                plugin.settings().setView(p, on);
                m.send(p, on ? "view.on" : "view.off");
            }
            case "dict", "dictionary" -> {
                if (sender.hasPermission(JapaneseChatPlugin.DICTIONARY)) {
                    dictionary(sender, args);
                } else {
                    m.send(sender, "error.no-permission");
                }
            }
            case "test" -> {
                if (!sender.hasPermission(JapaneseChatPlugin.ADMIN)) {
                    m.send(sender, "error.no-permission");
                } else if (args.length < 2) {
                    m.send(sender, "usage.test");
                } else {
                    test(sender, String.join(" ", Arrays.copyOfRange(args, 1, args.length)));
                }
            }
            case "reload" -> {
                if (!sender.hasPermission(JapaneseChatPlugin.ADMIN)) {
                    m.send(sender, "error.no-permission");
                    return true;
                }
                if (!plugin.load()) {
                    plugin.messages().send(sender, "error.config");
                } else if (plugin.warnings() == 0) {
                    plugin.messages().send(sender, "reload.done");
                } else {
                    plugin.messages().send(sender, "reload.warnings", plugin.warnings());
                }
            }
            default -> m.send(sender, "error.unknown", args[0]);
        }
        return true;
    }

    /** /jp dict [page] | add <reading> <word> | remove <reading> */
    private void dictionary(CommandSender sender, String[] args) {
        Messages m = plugin.messages();
        Dictionary words = plugin.words().get();
        String sub = args.length < 2 ? "" : args[1].toLowerCase(Locale.ROOT);
        String reading = args.length < 3 ? "" : Dictionary.clean(args[2]);
        switch (sub) {
            case "add" -> {
                String word = args.length < 4 ? "" : String.join(" ", Arrays.copyOfRange(args, 3, args.length)).strip();
                if (reading.isEmpty() || word.isEmpty()) {
                    m.send(sender, "usage.dict-add");
                } else if (!Dictionary.validReading(reading)) {
                    m.send(sender, "dict.bad-reading", Dictionary.MAX_READING);
                } else if (!Dictionary.validWord(word)) {
                    m.send(sender, "dict.bad-word", Dictionary.MAX_WORD);
                } else {
                    String same = words.same(reading);
                    String old = same == null ? null : words.get(same);
                    if (!plugin.words().save(words.with(reading, word))) {
                        m.send(sender, "dict.not-saved");
                    } else if (old == null) {
                        m.send(sender, "dict.added", reading, word);
                    } else {
                        m.send(sender, "dict.changed", reading, word, old);
                    }
                }
            }
            case "remove" -> {
                String same = reading.isEmpty() ? null : words.same(reading);
                if (reading.isEmpty()) {
                    m.send(sender, "usage.dict-remove");
                } else if (same == null) {
                    m.send(sender, "dict.none", reading);
                } else {
                    String old = words.get(same);
                    m.send(sender, plugin.words().save(words.without(same)) ? "dict.removed" : "dict.not-saved", same, old);
                }
            }
            case "", "list" -> list(sender, words, reading);
            default -> list(sender, words, sub);
        }
    }

    private void list(CommandSender sender, Dictionary words, String page) {
        Messages m = plugin.messages();
        List<Map.Entry<String, String>> all = List.copyOf(words.entries().entrySet());
        if (all.isEmpty()) {
            m.send(sender, "dict.empty");
            return;
        }
        int pages = (all.size() + PAGE - 1) / PAGE;
        int at = page.matches("[0-9]{1,6}") ? Math.max(1, Math.min(pages, Integer.parseInt(page))) : 1;
        m.send(sender, "dict.header", all.size(), at, pages);
        for (Map.Entry<String, String> e : all.subList((at - 1) * PAGE, Math.min(all.size(), at * PAGE))) {
            m.send(sender, "dict.line", e.getKey(), e.getValue());
        }
        if (pages > 1) {
            m.send(sender, at == 1 ? "dict.next" : at == pages ? "dict.previous" : "dict.both", at - 1, at + 1);
        } else {
            m.send(sender, "dict.add");
        }
    }

    private void status(CommandSender sender) {
        if (sender instanceof Player p) {
            PlayerSettings.Choice c = plugin.settings().get(p.getUniqueId());
            Messages m = plugin.messages();
            m.send(p, "status", m.get(p, c.convert() ? "state.on" : "state.off"),
                    m.get(p, c.view() ? "state.on" : "state.off"),
                    m.get(p, c.convert() ? "button.off" : "button.on", c.convert() ? "off" : "on"),
                    m.get(p, c.view() ? "button.off" : "button.on", c.view() ? "view off" : "view on"));
        }
    }

    private void help(CommandSender sender) {
        header(sender);
        commands(sender);
    }

    private void header(CommandSender sender) {
        plugin.messages().send(sender, "help.header", version());
    }

    private void commands(CommandSender sender) {
        Messages m = plugin.messages();
        List.of("on", "off", "view").forEach(k -> m.send(sender, "help." + k));
        if (sender.hasPermission(JapaneseChatPlugin.DICTIONARY)) {
            List.of("dict", "dict-add", "dict-remove").forEach(k -> m.send(sender, "help." + k));
        }
        if (sender.hasPermission(JapaneseChatPlugin.ADMIN)) {
            List.of("test", "reload").forEach(k -> m.send(sender, "help." + k));
        }
    }

    @SuppressWarnings("deprecation") // getPluginMeta() only exists from 1.19.3
    private String version() {
        return plugin.getDescription().getVersion();
    }

    private void test(CommandSender sender, String text) {
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            long start = System.nanoTime();
            var result = plugin.chat().convert(text, true);
            long ms = (System.nanoTime() - start) / 1_000_000;
            plugin.getServer().getScheduler().runTask(plugin, () -> {
                if (result.isEmpty()) {
                    plugin.messages().send(sender, "test.none", text);
                } else {
                    plugin.messages().send(sender, "test.result", text, result.get(), ms);
                }
            });
        });
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> options = new ArrayList<>();
        if (args.length == 1) {
            options.addAll(List.of("on", "off", "view", "help"));
            if (sender.hasPermission(JapaneseChatPlugin.DICTIONARY)) {
                options.add("dict");
            }
            if (sender.hasPermission(JapaneseChatPlugin.ADMIN)) {
                options.addAll(List.of("test", "reload"));
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("view")) {
            options.addAll(List.of("on", "off"));
        } else if (args[0].equalsIgnoreCase("dict") && sender.hasPermission(JapaneseChatPlugin.DICTIONARY)) {
            if (args.length == 2) {
                options.addAll(List.of("add", "remove", "list"));
            } else if (args.length == 3 && args[1].equalsIgnoreCase("remove")) {
                options.addAll(plugin.words().get().entries().keySet());
            }
        }
        String prefix = args[args.length - 1].toLowerCase(Locale.ROOT);
        return options.stream().filter(o -> o.startsWith(prefix)).toList();
    }
}
