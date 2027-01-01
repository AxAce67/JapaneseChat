<div align="center">

<img src=".github/icon.png" width="96" height="96" alt="">

# JapaneseChat

Adds the Japanese text, with kanji, to chat typed in romaji (Minecraft plugin, Paper / Purpur)

[![build](https://img.shields.io/github/actions/workflow/status/AxAce67/JapaneseChat/ci.yml?branch=main&label=build)](https://github.com/AxAce67/JapaneseChat/actions/workflows/ci.yml) [![release](https://img.shields.io/github/v/release/AxAce67/JapaneseChat?include_prereleases&label=release)](https://github.com/AxAce67/JapaneseChat/releases) [![license](https://img.shields.io/github/license/AxAce67/JapaneseChat)](LICENSE)<br>
![Minecraft](https://img.shields.io/badge/Minecraft-1.18.2%E2%80%9326.3-62B47A) ![server](https://img.shields.io/badge/server-Paper%20%7C%20Purpur-1E88E5) ![Java](https://img.shields.io/badge/Java-17%2B-E76F00)

**English** | [日本語](README.ja.md)

</div>

Download: [CraftShelf](https://shelf.aki.sh/en/p/japanesechat) · [GitHub Releases](https://github.com/AxAce67/JapaneseChat/releases)

Type `kyou ha ii tenki` and the chat shows `kyou ha ii tenki (今日はいい天気)`. The original romaji stays visible, so other players can still read what you typed if the conversion picks the wrong kanji.

<img src=".github/images/chat.jpg" width="100%" alt="Chat with the Japanese text added">

## Features

- Type as you would with a Japanese keyboard input: `konnichiha`, `minna`, `gakkou`, `ra-men`
- Words with capital letters, URLs and player names stay as they are. `kore OK desu` becomes これ OK です. A capital at the start of a sentence, as in `Ohayou`, does not matter
- A few English words in a romaji sentence are fine: `kyou no event tanoshimi` becomes 今日の event 楽しみ. Messages with more English than that are not converted
- Chat formats from other plugins stay intact, because the Japanese is only added after the message
- Place names, nicknames and words that come out in the wrong kanji can go into a dictionary of your own
- Players choose whether their own messages are converted, and whether they see the Japanese after other people's

## Getting started

1. Put the jar in `plugins/` and start the server. Romaji messages now get the Japanese text.
2. Players who do not want it can type `/jp off` for their own messages, or `/jp view off` to hide the Japanese after other people's messages.

**To get kanji, the kana of each converted message are sent to Google.** Player names and other messages are not. If you do not want this, set `kanji.enabled: false` in `plugins/JapaneseChat/config.yml` and run `/jp reload`. Only words outside the dictionary stay in kana.

### Test a phrase before posting

Admins can run `/jp test kyou ha ii tenki` to preview the conversion. With `kanji.enabled` turned on, the plugin sends the reading to Google just as it does for chat.

### Control what you send and what you see

| Goal | Command |
|---|---|
| Stop adding Japanese to your own messages | `/jp off` |
| Hide translations of other players’ messages on your screen | `/jp view off` |
| Check both settings | `/jp` |

![Japanese added after the original romaji](docs/images/chat-en.gif)

With kanji conversion off, the clip shows きょうはいいてんき after `kyou ha ii tenki`.

### Teach the server a place name

As an admin, run `/jp test hoshioka`, then add the town name with `/jp dict add hoshioka 星丘`. Repeat the test to see ほしおか become 星丘. Check the spelling with `/jp dict`.

The recording uses `kanji.enabled: false`. Dictionary entries still work with Google conversion disabled. Remove the test entry with `/jp dict remove hoshioka`.

<details>
<summary>Watch · Teach the server a place name</summary>

![The same test changes from ほしおか to 星丘 after a dictionary entry](docs/images/dictionary-en.gif)

</details>

## Commands and permissions

`/jp` is short for `/japanesechat`.

| Command | Permission | |
|---|---|---|
| `/jp` | `japanesechat.use` | Your settings and help |
| `/jp on`, `/jp off` | `japanesechat.use` | Convert your own messages or not |
| `/jp view [on\|off]` | `japanesechat.use` | Show conversions of other players' messages or not |
| `/jp dict [page]` | `japanesechat.dictionary` | The words of the dictionary |
| `/jp dict add <reading> <word>` | `japanesechat.dictionary` | Add a word, or change how it is written |
| `/jp dict remove <reading>` | `japanesechat.dictionary` | Remove a word |
| `/jp test <text>` | `japanesechat.admin` | Try a conversion (also from the console) |
| `/jp reload` | `japanesechat.admin` | Reload config and messages |

`japanesechat.use` is granted to everyone (only players with it have their messages converted),
`japanesechat.admin` and `japanesechat.dictionary` to operators. Player choices are saved with the player data.

## Words of your own

Place names, nicknames and words that keep coming out in the wrong kanji can go into the server's dictionary.

```
/jp dict add hoshioka 星丘
<Steve> hoshioka ni iku (星丘に行く)
```

- A reading is one word of romaji or kana. Spellings such as `syou` and `shou` count as the same reading
- A match can start a longer phrase, as in `hoshiokani`. Readings of one or two kana only count as a word of their own
- Words that are not romaji, such as `gg`, can be added as well
- Words from the dictionary are not sent to Google

The words are kept in `plugins/JapaneseChat/dictionary.yml`. You can also edit it and run `/jp reload`.

## Configuration

These are in `plugins/JapaneseChat/config.yml`.

| Option | Default | |
|---|---|---|
| `language` | `auto` | Language of the messages. `auto` is the language of each player's game |
| `update-check` | `true` | Tell admins and the console when a new version is out |
| `kanji.enabled` | `true` | Convert to kanji. With `false`, the dictionary still works and nothing is sent to Google |
| `mixed-symbols` | `false` | Keep emoji and full-width punctuation in romaji messages. These messages use local kana and dictionary conversion only. |
| `kanji.timeout-ms` | `2000` | How long to wait for Google, in milliseconds |
| `format` | `" <gray>(<converted>)"` | What is added after the message (MiniMessage) |
| `defaults.convert` | `true` | Convert messages of players who have not chosen with `/jp` |
| `defaults.view` | `true` | Show the Japanese after other people's messages to players who have not chosen |

To change messages, create `plugins/JapaneseChat/lang/messages_en.properties` with only the ones you want to change.
They are listed in [messages.properties](src/main/resources/lang/messages.properties).

## Kanji and privacy

Kanji come from Google Input Tools, an unofficial Google service. The kana of each converted message are sent to Google, but not the
player name or other messages. The plugin waits at most 2 seconds and shows the kana if there is no answer. Readings are remembered
for a while and used again.

The server does not stop while waiting. Messages are converted on Paper's chat thread.

## Updating from 1.x

This plugin used to be called JapanizeChat. Delete the old jar.

- `plugins/JapanizeChat` moves to `plugins/JapaneseChat`. `config.yml` is converted on the first start, and the old file is kept as `config-1.x.yml`.
- The permissions are now `japanesechat.*`.
- Players who had hidden the Japanese keep that choice, which is moved over when they join.

## Requirements

- Paper 1.18.2 to 26.3, or a fork such as Purpur. It does not run on Spigot or Folia
- Java 17 or newer (whatever your Paper version needs)
- Messages are in English and Japanese, in the language of each player's game
- Sends anonymous usage statistics (server version, number of players and the like) to [bStats](https://bstats.org). To turn it off, set `enabled: false` in `plugins/bStats/config.yml`
- Asks [CraftShelf](https://shelf.aki.sh) twice a day whether a new version is out. It sends only the versions of this plugin and of Minecraft. To turn it off, set `update-check: false` in `config.yml`

## Building

```bash
./gradlew build                     # jar in build/libs, runs the unit tests
./gradlew runServer                 # test server
scripts/smoke-test.sh 1.18.2 26.3   # real servers per version
```

## License

[MIT](LICENSE)
