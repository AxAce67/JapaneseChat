# Changelog

All notable changes to this project are documented here. Versions follow
[Semantic Versioning](https://semver.org/).

## 2.4.2 - 2026-12-30

### Fixed

- Included the bStats license in the plugin jar

## 2.4.1 - 2026-12-30

### Fixed

- Editing a dictionary entry could change a different word when several entries shared a reading
- Saving a dictionary with duplicate entries could overwrite the original file without warning
- Showing or hiding a reading could alter a matching symbol in a chat prefix or message

## 2.4.0 - 2026-12-25

### Added

- Admins and the console are told when a new version is out, with a link to what changed. `update-check: false` turns that off

## 2.3.0 - 2026-12-25

### Changed

- A capital letter at the start of a sentence no longer stops the conversion: `Ohayou` becomes おはよう, as `ohayou` does
- `OK`, names such as `Tokyo` and short English such as `No` stay as they are

## 2.2.1 - 2026-12-24

### Fixed

- Words after one from the dictionary could get the wrong kanji: `sakurajou ni ikou` became 桜城に以降 instead of 桜城に行こう

## 2.2.0 - 2026-12-24

### Added

- A dictionary for the server's own words: `/jp dict add sakurajou 桜城` makes the conversion write 桜城 for `sakurajou`
- Words that are not romaji, such as `gg`, can be in it too
- `/jp dict` lists the words with buttons to change and remove them
- The permission `japanesechat.dictionary` lets someone keep the dictionary without the other admin commands
- Words from the dictionary are not sent to Google

## 2.1.0 - 2026-12-24

### Added

- `/jp` shows your two switches with a button to change each

### Changed

- New look for the chat: a mark shows whether something worked, and commands can be clicked

## 2.0.2 - 2026-12-23

### Changed

- Short English messages such as `no`, `hi`, `me too` and `go home` are left alone
- `www` after a message is kept, and the rest is converted
- `o` and `e` between words are read as the particles を and へ
- Numbers such as `3.5`, `1,000` and `20-30` stay as they are
- Player names next to punctuation, as in `steve, kite`, and links such as `youtu.be/abc` are kept, and not sent to Google
- Mistakes in `format`, `language` and your own message files are reported, and the default is used in their place

### Fixed

- `/jp view off` did not hide the conversions of other players on most versions
- `/jp view` with a word it does not know turned the conversions off
- Changed `defaults` only applied to players who joined after `/jp reload`
- `kanji.enabled: "false"`, in quotes, was taken for on, so messages were still sent to Google
- One `format` with old colour codes (`§7`) stopped every conversion
- An answer from Google that stopped halfway held the message back for good
- A message with several parts could wait longer than `kanji.timeout-ms`
- `language: ja_JP` gave English messages

## 2.0.1 - 2026-12-23

### Added

- Sends anonymous usage statistics to bStats; turn it off in `plugins/bStats/config.yml`

### Changed

- Kanji pause for 30 seconds after two failures in a row, and messages go out in kana right away

### Fixed

- While Google could not be reached, every message waited up to the timeout
- A mistake in `config.yml` turned kanji, which asks Google, back on for servers that had turned it off

## 2.0.0 - 2026-11-23

A rewrite, renamed from JapanizeChat. When updating from 1.0, delete the old jar first. Settings and players' choices are taken over, and the permissions are now `japanesechat.*`.

### Added

- `/jp on|off` for your own messages, `/jp view [on|off]` for other players' conversions
- `/jp test <text>` to try a conversion, also from the console
- The look of the conversion (`format`), kana only (`kanji.enabled: false`) and the longest wait for kanji (`kanji.timeout-ms`) can be set
- Words with capital letters, URLs, player names and a few English words are kept as written, and only the Japanese parts are sent to Google
- Messages in each player's language, which you can change in the plugin folder
- Works on Paper 1.18.2 to 26.x (Java 17 or newer)

### Changed

- Converted words are joined without spaces (`kyou ha ii tenki` → `今日はいい天気`)
- `/jp toggle` is replaced by `/jp view`

### Fixed

- The request to Google had no time limit, and could stop the server
- English messages were converted (`hello` → `へllo`)
- Mistakes in romaji such as `konnichiha`, `minna`, `cho`, `nya` and `fa`
- The chat format of other plugins was replaced by the default one
- `default-toggle-state` was ignored

## 1.0

First release.
