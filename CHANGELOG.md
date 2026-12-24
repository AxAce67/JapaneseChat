# Changelog

All notable changes to this project are documented here. Versions follow
[Semantic Versioning](https://semver.org/).

## 2.3.0 - 2026-12-25

- A capital letter at the start of a sentence no longer stops the conversion: `Ohayou` becomes おはよう, as `ohayou` does.
  Phones type that capital by themselves. `OK`, names such as `Tokyo` and short English such as `No` stay as they are

## 2.2.1 - 2026-12-24

- Fixed: words after one from the dictionary could get the wrong kanji. `sakurajou ni ikou` became 桜城に以降 and is now
  桜城に行こう

## 2.2.0 - 2026-12-24

- A dictionary for the server's own words: `/jp dict add sakurajou 桜城` makes the conversion write 桜城 for `sakurajou`.
  Place names, nicknames and words that came out in the wrong kanji can be set this way, also ones that are not romaji,
  such as `gg`
- `/jp dict` lists the words with buttons to change and remove them. The new permission `japanesechat.dictionary` lets
  someone keep the dictionary without the other admin commands
- Words from the dictionary are not sent to Google

## 2.1.0 - 2026-12-24

- New look for the chat: a mark shows whether something worked, help is easier to read, and commands can be clicked
- `/jp` shows your two switches with a button to change each

## 2.0.2 - 2026-12-23

- Short English messages such as `no`, `hi`, `me too` and `go home` are left alone; they were read as Japanese
- `www` after a message is kept as it is; `sugoi www` was not converted at all because of it
- `o` and `e` between words are read as the particles を and へ, as `wa` already was
- Numbers such as `3.5`, `1,000` and `20-30` stay as they are; `3.5ji` became 3。5じ
- Player names next to punctuation, as in `steve, kite`, and links such as `youtu.be/abc` are kept, and not sent to Google
- Mistakes in `format`, `language` and your own message files are reported, and the default is used in their place
- Fixed: `/jp view off` did not hide the conversions of other players on most versions
- Fixed: `/jp view` with a word it does not know turned the conversions off
- Fixed: changed `defaults` only applied to players who joined after `/jp reload`
- Fixed: `kanji.enabled: "false"`, in quotes, was taken for on, so messages were still sent to Google
- Fixed: one `format` with old colour codes (`§7`) stopped every conversion
- Fixed: an answer from Google that stopped halfway held the message back for good, and a message with several parts could wait longer than `kanji.timeout-ms`
- Fixed: `language: ja_JP` gave English messages; it is now the same as `ja`

## 2.0.1 - 2026-12-23

- Sends anonymous usage statistics to bStats; turn it off in `plugins/bStats/config.yml`
- Fixed: while Google could not be reached, every message waited up to the timeout; kanji now pause for 30 seconds after
  two failures in a row, and messages go out in kana right away
- Fixed: a mistake in `config.yml` turned kanji (which asks Google) back on for servers that had turned it off; the
  settings from before now stay in use, and at startup the plugin does not start

## 2.0.0 - 2026-11-23

A rewrite, renamed from JapanizeChat. The old `plugins/JapanizeChat` folder is moved to
`plugins/JapaneseChat`, the 1.x config is converted automatically and kept as `config-1.x.yml`; players' choices
are moved into their player data when they join.

### Added

- `/jp on|off` for your own messages, `/jp view [on|off]` for other players' conversions.
- `/jp test <text>` to try a conversion, also from the console.
- `format` for the appended conversion (MiniMessage), `kanji.enabled` for kana only, `kanji.timeout-ms`.
- Words with capital letters, URLs and player names are kept as written, and so are a few English
  words in a romaji sentence. Only the Japanese parts are sent for kanji conversion.
- Messages per player language, overridable from the plugin folder.
- Support for Paper 1.18.2 through 26.x (Java 17+), tested on real servers in CI.

### Changed

- Converted words are joined without spaces (`kyou ha ii tenki` → `今日はいい天気`).
- Renamed from JapanizeChat to JapaneseChat (permissions `japanesechat.*`).
- `/jp toggle` is replaced by `/jp view`.

### Fixed

- The request to Google had no time limit; a message sent by a plugin on the main thread could stop
  the server. Requests now time out, results are cached, and synchronous chat gets kana only.
- English messages were converted (`hello` → `へllo`).
- Romaji mistakes: `konnichiha`, `minna` (lost ん), `cho` (ちょう), and missing spellings such as
  `nya`, `ryo`, `fa`, `thi`, `-` and punctuation.
- The chat format of other plugins was replaced by the default one.
- `default-toggle-state` was ignored.
- An unused library was bundled into the jar.

## 1.0

First release.
