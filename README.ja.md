<div align="center">

<img src=".github/icon.png" width="96" height="96" alt="">

# JapaneseChat

ローマ字のチャットに、漢字を使った日本語を添える（Minecraft プラグイン、Paper / Purpur）

[![build](https://img.shields.io/github/actions/workflow/status/AxAce67/JapaneseChat/ci.yml?branch=main&label=build)](https://github.com/AxAce67/JapaneseChat/actions/workflows/ci.yml) [![release](https://img.shields.io/github/v/release/AxAce67/JapaneseChat?include_prereleases&label=release)](https://github.com/AxAce67/JapaneseChat/releases) [![license](https://img.shields.io/github/license/AxAce67/JapaneseChat)](LICENSE)<br>
![Minecraft](https://img.shields.io/badge/Minecraft-1.18.2%E2%80%9326.3-62B47A) ![server](https://img.shields.io/badge/server-Paper%20%7C%20Purpur-1E88E5) ![Java](https://img.shields.io/badge/Java-17%2B-E76F00)

[English](README.md) | **日本語**

</div>

ダウンロード: [CraftShelf](https://shelf.aki.sh/p/japanesechat) · [GitHub Releases](https://github.com/AxAce67/JapaneseChat/releases)

`kyou ha ii tenki` と打つと、チャットに `kyou ha ii tenki (今日はいい天気)` と表示されます。元のローマ字も残るので、違う漢字に変換されても読みを確認できます。

<img src=".github/images/chat.jpg" width="100%" alt="ローマ字の発言の後ろに日本語が付いたチャット">

## できること

- 日本語入力と同じ打ち方で読みます。`konnichiha`、`minna`、`gakkou`、`ra-men` のように打てます
- 大文字の入った単語、URL、プレイヤー名はそのままです。`kore OK desu` は「これ OK です」になります。`Ohayou` のように、文の最初だけ大文字なら変換します
- ローマ字の文に英単語が少し混ざっていても読めます。`kyou no event tanoshimi` は「今日の event 楽しみ」になります。英単語のほうが多い発言は変換しません
- 他のプラグインで変えたチャットの見た目は崩れません。発言の後ろに足すだけです
- 地名やあだ名、いつも違う漢字になる言葉を、サーバーの辞書に入れられます
- 自分の発言を変換するか、他の人の変換を見るかを、プレイヤーが選べます

## はじめ方

1. jar を `plugins/` に入れてサーバーを起動します。これだけで、ローマ字の発言に日本語が付きます。
2. いらない人は、`/jp off` で自分の発言の変換を、`/jp view off` で他の人の変換の表示を止められます。

**漢字に直すために、変換する発言をひらがなにして Google に送ります。** プレイヤー名や他の発言は送りません。送りたくないときは、`plugins/JapaneseChat/config.yml` で `kanji.enabled: false` にして `/jp reload` と打つと、辞書にない部分はひらがなになります。

### チャットに送らずに変換を試す

管理者は `/jp test kyou ha ii tenki` で変換結果を確認できます。`kanji.enabled` が有効なときは、通常の発言と同じく読みを Google に送ります。

### 自分の変換と他の人の表示を分ける

| こうしたいとき | コマンド |
|---|---|
| 自分の発言にだけ日本語を付けない | `/jp off` |
| 他の人の発言に付く日本語を隠す | `/jp view off` |
| 両方の設定を確認する | `/jp` |

![ローマ字の後ろに日本語が付く様子](docs/images/chat-ja.gif)

この動画では漢字変換をオフにしています。`kyou ha ii tenki` の後ろに「きょうはいいてんき」と読みが付きます。

### 地名の「星丘」を辞書に登録する

管理者が `/jp test hoshioka` で読みを試し、`/jp dict add hoshioka 星丘` で地名を登録します。もう一度試すと「ほしおか」が「星丘」に変わります。登録した表記は `/jp dict` で確認できます。

撮影では `kanji.enabled: false` にしています。Google への送信を止めた状態でも辞書は使えます。試しに追加した項目は `/jp dict remove hoshioka` で消せます。

<details>
<summary>実演を見る　地名の「星丘」を辞書に登録する</summary>

![hoshioka の結果が「ほしおか」から「星丘」に変わる](docs/images/dictionary-ja.gif)

</details>

## コマンドと権限

`/jp` は `/japanesechat` の省略形です。

| コマンド | 権限 | 内容 |
|---|---|---|
| `/jp` | `japanesechat.use` | 自分の設定とヘルプ |
| `/jp on`、`/jp off` | `japanesechat.use` | 自分の発言を変換する・しない |
| `/jp view [on\|off]` | `japanesechat.use` | 他の人の発言の変換を表示する・しない |
| `/jp dict [ページ]` | `japanesechat.dictionary` | 辞書の一覧 |
| `/jp dict add <読み> <言葉>` | `japanesechat.dictionary` | 言葉を辞書に入れる、書き方を変える |
| `/jp dict remove <読み>` | `japanesechat.dictionary` | 辞書から消す |
| `/jp test <文章>` | `japanesechat.admin` | 変換を試す（コンソールからも可） |
| `/jp reload` | `japanesechat.admin` | 設定とメッセージを再読み込み |

`japanesechat.use` は全員（この権限があるプレイヤーの発言だけが変換されます）、`japanesechat.admin` と `japanesechat.dictionary` は OP
に付きます。プレイヤーの選択はプレイヤーデータに保存されます。

## 辞書に言葉を入れる

地名やあだ名、いつも違う漢字になる言葉は、サーバーの辞書に入れておけます。

```
/jp dict add hoshioka 星丘
<Steve> hoshioka ni iku (星丘に行く)
```

- 読みは、ローマ字かひらがなで 1 語です。`syou` と `shou` のような打ち方の違いは、同じ読みとして扱います
- `hoshiokani` のように、後ろに言葉が続いていても見つけます。ひらがなで 1、2 文字の読みは、1 語だけで打ったときに使います
- `gg` のような、ローマ字ではない言葉も入れられます
- 辞書の言葉は Google に送りません

言葉は `plugins/JapaneseChat/dictionary.yml` に保存します。直接書き換えて `/jp reload` でも反映できます。

## 設定

`plugins/JapaneseChat/config.yml` にあります。

| 項目 | 初期設定 | 内容 |
|---|---|---|
| `language` | `auto` | メッセージの言語。`auto` はプレイヤーのゲームの言語 |
| `update-check` | `true` | 新しい版が出たことを、管理者とコンソールに知らせる |
| `kanji.enabled` | `true` | 漢字に直す。`false` なら辞書だけを使い、Google には何も送らない |
| `mixed-symbols` | `false` | 絵文字や全角記号を残してローマ字を変換する。こうした発言は辞書とかな変換のみで処理し、Googleへ送らない |
| `kanji.timeout-ms` | `2000` | Google の返事を待つ時間（ミリ秒） |
| `format` | `" <gray>(<converted>)"` | 発言の後ろに付ける形（MiniMessage） |
| `defaults.convert` | `true` | まだ `/jp` で選んでいない人の発言を変換する |
| `defaults.view` | `true` | まだ選んでいない人に、他の人の変換を見せる |

メッセージを変えるには、`plugins/JapaneseChat/lang/messages_ja.properties` を作り、変えたいものだけを書きます。
一覧は [messages_ja.properties](src/main/resources/lang/messages_ja.properties) にあります。

## 漢字変換とプライバシー

漢字に直すのは、Google の非公式サービス「Google Input Tools」です。変換する発言をひらがなにして、1 回ごとに Google に送ります。
プレイヤー名や他の発言は送りません。返事を待つのは最大 2 秒で、返事がなければひらがなのまま表示します。一度変換したものは、しばらく覚えて使い回します。

返事を待つ間も、サーバーは止まりません。変換は Paper のチャット用のスレッドで行います。

## 1.x からの更新

前の名前は JapanizeChat です。古い jar は消してください。

- `plugins/JapanizeChat` は `plugins/JapaneseChat` に移ります。`config.yml` は最初の起動で変換し、元のファイルは `config-1.x.yml` として残します。
- 権限は `japanesechat.*` に変わります。
- 「変換を表示しない」を選んでいた人の設定は、参加したときに引き継ぎます。

## 動作環境

- Paper 1.18.2〜26.3、または Purpur などの派生版。Spigot と Folia では動きません
- Java 17 以降（使う Paper のバージョンが必要とするもの）
- メッセージは日本語と英語。プレイヤーのゲームの言語に合わせます
- サーバーのバージョンや人数などの統計を、匿名で [bStats](https://bstats.org) に送ります。止めるには `plugins/bStats/config.yml` で `enabled: false` にします
- 新しい版があるかを、1 日 2 回 [CraftShelf](https://shelf.aki.sh) に問い合わせます。送るのは、このプラグインと Minecraft のバージョンだけです。止めるには `config.yml` で `update-check: false` にします

## ビルド

```bash
./gradlew build                     # build/libs に jar を作成し、単体テストを実行
./gradlew runServer                 # テスト用サーバー
scripts/smoke-test.sh 1.18.2 26.3   # バージョンごとに実サーバーで確認
```

## ライセンス

[MIT](LICENSE)
