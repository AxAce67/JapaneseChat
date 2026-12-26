Adds the Japanese text, with kanji, after chat messages typed in romaji.

```
<Steve> kyou ha ii tenki (今日はいい天気)
```

![Type in romaji and the Japanese follows](../images/chat.webp)

## How to use it

### Chat in romaji

Type as you would with a Japanese keyboard input: `konnichiha`, `minna`, `gakkou`, `ra-men`.

### Choose for yourself

![The /jp screen](../images/settings.webp)

`/jp` shows your settings. Each player can choose whether their own messages are converted, and whether they see the conversions of others.

### Words of your own

![The list from /jp dict](../images/dictionary.webp)

Place names, nicknames and words that keep coming out in the wrong kanji can go into the server's dictionary.

```
/jp dict add sakurajou 桜城
<Steve> sakurajou ni iku (桜城に行く)
```

- A reading is one word of romaji or kana. Spellings such as `syou` and `shou` count as the same reading
- It is found with more after it too, as in `sakurajouni`. Readings of one or two kana only count as a word of their own
- Words that are not romaji, such as `gg`, can be added as well
- Words from the dictionary are not sent to Google

## Features

- Words with capital letters, URLs and player names stay as they are. `kore OK desu` becomes これ OK です. A capital at the start of a sentence, as in `Ohayou`, does not matter
- A few English words in a romaji sentence are fine: `kyou no event tanoshimi` becomes 今日の event 楽しみ. Messages with more English than that are not converted
- Chat formats from other plugins stay intact, because the Japanese is only added after the message

## Getting started

1. Put the jar in `plugins/` and start the server. Romaji messages now get the Japanese text.
2. Players who do not want it can type `/jp off` for their own messages, or `/jp view off` to hide the Japanese after other people's messages.

**To get kanji, the kana of each converted message are sent to Google.** Player names and other messages are not. If you do not want this, set `kanji.enabled: false` in `plugins/JapaneseChat/config.yml` and run `/jp reload`. Readings are then in kana only.

## Commands

| Command | |
|---|---|
| `/jp` | Your settings and help |
| `/jp on`, `/jp off` | Convert your own messages or not |
| `/jp view [on\|off]` | Show the Japanese after other people's messages or not |
| `/jp dict` | The dictionary: list, add and remove (admins) |
| `/jp test <text>` | Try a conversion (admins) |
| `/jp reload` | Read the settings again (admins) |

The permissions and settings are in the [README](https://github.com/AxAce67/JapaneseChat#readme).

## Troubleshooting

### No Japanese is added

First check with `/jp` that your own messages are converted. Even then, these are left alone:

- Words with capital letters. Type `ohayou`, not `OHAYOU`. Only the first letter of a sentence can be a capital
- Words that cannot be read as romaji. `ca` and `la` do not work; type `ka` and `ra`
- Messages with a lot of English, and short English such as `hi` or `go home`

Admins can try a message with `/jp test <text>`.

### The Japanese stays in kana, without kanji

This happens when Google does not answer within 2 seconds. After failing twice in a row, the plugin waits about 30 seconds before it tries again. If you never get kanji, check that the server can connect to `inputtools.google.com` and that `kanji.enabled` is `true`.

### The kanji are wrong

Words with the same reading can be mixed up. Add the ones that are always wrong to the dictionary with `/jp dict add <reading> <word>`.

### I am the only one who cannot see the Japanese after other people's messages

Turn them on with `/jp view on`.

### Nothing is added when another chat plugin is installed

It does not work with plugins that cancel the message and send it again themselves. Please tell us which plugin it is on [GitHub](https://github.com/AxAce67/JapaneseChat/issues).

## Requirements

- Paper 1.18.2 to 26.3, or a fork such as Purpur. It does not run on Spigot or Folia
- Java 17 or newer (whatever your Paper version needs)
- Messages are in English and Japanese, in the language of each player's game

### Connections to other sites

- Sends anonymous usage statistics (server version, number of players and the like) to [bStats](https://bstats.org). To turn it off, set `enabled: false` in `plugins/bStats/config.yml`
- Asks [CraftShelf](https://shelf.aki.sh) twice a day whether a new version is out. It sends only the versions of this plugin and of Minecraft. To turn it off, set `update-check: false` in `config.yml`

This plugin used to be called JapanizeChat. When updating from 1.x, delete the old jar. Your settings are carried over, but the permissions are now `japanesechat.*`.

If something is wrong, please report it on [GitHub](https://github.com/AxAce67/JapaneseChat/issues).
