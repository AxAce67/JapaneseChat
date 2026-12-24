ローマ字で打ったチャットの後ろに、日本語の読みを付けます。

```
<Steve> kyou ha ii tenki (今日はいい天気)
```

![ローマ字で打つと、後ろに日本語が付きます](../images/chat.webp)

## 使い方

### ローマ字で話す

日本語入力と同じ打ち方で読みます。`konnichiha`、`minna`、`gakkou`、`ra-men` のように打てます。

### 自分で切り替える

![/jp の画面](../images/settings.webp)

`/jp` で今の設定を見られます。自分の発言を変換するか、他の人の変換を見るかを、プレイヤーが選べます。

### 辞書に言葉を入れる

![/jp dict の一覧](../images/dictionary.webp)

地名やあだ名、いつも違う漢字になる言葉は、サーバーの辞書に入れておけます。

```
/jp dict add sakurajou 桜城
<Steve> sakurajou ni iku (桜城に行く)
```

- 読みは、ローマ字かひらがなで 1 語です。`syou` と `shou` のような打ち方の違いは、同じ読みとして扱います
- `sakurajouni` のように、後ろに言葉が続いていても見つけます。ひらがなで 1、2 文字の読みは、1 語だけで打ったときに使います
- `gg` のような、ローマ字ではない言葉も入れられます
- 辞書の言葉は Google に送りません

## できること

- 大文字の入った単語、URL、プレイヤー名はそのままです。`kore OK desu` は「これ OK です」になります
- ローマ字の文に英単語が少し混ざっていても読めます。`kyou no event tanoshimi` は「今日の event 楽しみ」になります。英単語のほうが多い発言は変換しません
- 他のプラグインで変えたチャットの見た目は崩れません。発言の後ろに足すだけです

## はじめ方

1. jar を `plugins/` に入れてサーバーを起動します。これだけで、ローマ字の発言に読みが付きます。
2. いらない人は、`/jp off` で自分の発言の変換を、`/jp view off` で他の人の変換の表示を止められます。

**漢字に直すために、変換する発言をひらがなにして Google に送ります。** プレイヤー名や他の発言は送りません。送りたくないときは、`plugins/JapaneseChat/config.yml` で `kanji.enabled: false` にして `/jp reload` と打つと、変換はひらがなだけになります。

## コマンド

| コマンド | 内容 |
|---|---|
| `/jp` | 自分の設定とヘルプ |
| `/jp on`、`/jp off` | 自分の発言を変換する、しない |
| `/jp view [on\|off]` | 他の人の変換を表示する、しない |
| `/jp dict` | 辞書の一覧、追加、削除（管理者） |
| `/jp test <文章>` | 変換を試す（管理者） |
| `/jp reload` | 設定を再読み込みする（管理者） |

権限と設定は [README](https://github.com/AxAce67/JapaneseChat/blob/main/README.ja.md) にあります。

## 動作環境

- Paper 1.18.2〜26.3、または Purpur などの派生版。Spigot と Folia では動きません
- Java 17 以降（使う Paper のバージョンが必要とするもの）
- メッセージは日本語と英語。プレイヤーのゲームの言語に合わせます

### 外部との通信

- サーバーのバージョンや人数などの統計を、匿名で [bStats](https://bstats.org) に送ります。止めるには `plugins/bStats/config.yml` で `enabled: false` にします

前の名前は JapanizeChat です。1.x から更新するときは、古い jar を消してください。設定は自動で引き継ぎますが、権限の名前は `japanesechat.*` に変わります。

おかしなところがあれば、[GitHub](https://github.com/AxAce67/JapaneseChat/issues) で教えてください。
