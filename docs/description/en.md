Type `kyou ha ii tenki` and the chat shows `kyou ha ii tenki (今日はいい天気)`. The original romaji stays visible, so other players can still read what you typed if the conversion picks the wrong kanji.

## How to use it

### Type in romaji

![Three chat messages with their Japanese readings](../images/chat-en.gif)

With kanji conversion off, the clip shows きょうはいいてんき after `kyou ha ii tenki`.

Try `konnichiha` for こんにちは, `gakkou` for 学校 or `ra-men` for ラーメン. By default the plugin sends the hiragana reading to Google for kanji conversion.

### Choose what to convert and what to see

![The /jp screen](../images/settings-en.webp)

Use `/jp off` to stop converting your own messages. Use `/jp view off` to hide readings on other players’ messages. Check both settings with `/jp`.

### Teach the server a place name

![The same test changes from ほしおか to 星丘 after a dictionary entry](../images/dictionary-en.gif)

As an admin, run `/jp test hoshioka`, then add the town name with `/jp dict add hoshioka 星丘`. Repeat the test to see ほしおか become 星丘. Check the spelling with `/jp dict`.

### What leaves the server?

`/jp test hoshioka ni iku` previews the phrase without posting it in chat. With kanji conversion enabled, only the reading outside the dictionary match goes to Google.

## Features

- Words with capital letters, URLs and player names stay as they are. `kore OK desu` becomes これ OK です. A capital at the start of a sentence, as in `Ohayou`, does not matter
- A few English words in a romaji sentence are fine: `kyou no event tanoshimi` becomes 今日の event 楽しみ. Messages with more English than that are not converted
- Chat formats from other plugins stay intact, because the Japanese is only added after the message

## Getting started

1. Put the jar in `plugins/` and start the server. Romaji messages now get the Japanese text.
2. Players who do not want it can type `/jp off` for their own messages, or `/jp view off` to hide the Japanese after other people's messages.

**To get kanji, the kana of each converted message are sent to Google.** Player names and other messages are not. If you do not want this, set `kanji.enabled: false` in `plugins/JapaneseChat/config.yml` and run `/jp reload`. Only words outside the dictionary stay in kana.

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
