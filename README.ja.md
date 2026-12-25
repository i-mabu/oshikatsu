# よる推し活

[English](README.md) | [日本語](README.ja.md)


VTuberの推し活のための Android アプリ（Kotlin、標準Viewのみ、依存ライブラリ最小）。
パッケージ名 `jp.yoru.oshikatsu`、minSdk 26 / targetSdk 34。

## 機能

- **推しタブ**: お気に入りVTuberだけを集約。ライブ中を最上部に、次回配信予定と記念日カウントダウン（デビュー日・誕生日）をカード表示
- **ライブタブ**: Holodex のライブ中＋開始予定一覧。事務所フィルタ（すべて / Hololive / Nijisanji / VSPO! / Independents など）
- **検索タブ**: チャンネル検索・一覧から ★ で推し登録。詳細で登録者数・動画本数、最新動画/配信への導線（YouTubeを開く）
- **推し詳細**: 記念日（デビュー日・誕生日）の登録・編集、推し活メモ（日付＋一言、端末内保存）、その人のライブ/予定
- **設定タブ**: Holodex APIキーの入力・保存・削除、サンプルモードの説明

初期候補として「一ノ瀬うるは」「ローレン・イロアス」「珠乃井ナナ」「chibidoki」「ズズちゃんねる」の名前を表示します（チャンネルIDは推測で入れていません。名前で検索して登録してください）。記念日も未設定が初期値です。

## データ源とサンプルモード

データ源は [Holodex API v2](https://holodex.net/api/v2) です。

- APIキーは設定タブで入力し、端末内（SharedPreferences）にのみ保存します。コードには埋め込んでいません
- 外部送信は Holodex API への GET のみです。お気に入り・記念日・メモは端末内のみに保存します
- **サンプルモード**: APIキー未設定、または通信に失敗した場合、同梱サンプルデータで全画面が動作します。画面上部のバナーでその旨を明示します。サンプルは実在のチャンネルではありません（IDは `sample-` 接頭辞）

### Holodex APIキーの取得方法

1. https://holodex.net を開き、アカウントを作成してログインする
2. 右上のプロフィールメニューから Settings（設定）を開く
3. API Key の項目でキーを発行・コピーする
4. 本アプリの設定タブに貼り付けて「保存」する

## ビルド

Gradle/AGPを使わないオフライン手動ビルドです（aapt2 + kotlinc + D8）。

```sh
./build.sh            # 単体テスト → APKビルド → dist/yoru-oshikatsu.apk
./build.sh --skip-tests
./tests/run-tests.sh  # 単体テストのみ
```

Windows では `build.bat`（Git Bash / WSL 経由で build.sh を実行）。

必要環境: JDK 21、Kotlin 2.0.21、Android SDK（platforms;android-34 / build-tools;34.0.0）。
この開発VMでは `~/workspace/tools/` 配下のツールチェーンを自動で使います。

配布物は正式な配布署名鍵で署名します（証明書SHA-256: `10:D1:EC:1A:2C:1A:F5:F9:E5:9E:E4:4D:97:FE:A4:73:41:D6:02:67:34:C6:6F:F4:6E:33:C7:73:F2:42:89:8F`）。ローカルビルドの既定は自動生成されるデバッグ鍵（`debug.keystore`、git管理外）です。自分の鍵を使う場合は環境変数 `YORU_OSHIKATSU_KEYSTORE` 等で指定してください。旧版のデバッグ鍵は履歴に残っているため、配布物の真正性は上記フィンガープリントで確認してください。

## 構成

- `app/src/main/java/jp/yoru/oshikatsu/` — 本体（MainActivity / HolodexClient / HolodexParser / MiniJson / AnniversaryLogic / FilterLogic / SampleData / Store）
- `tests/` — 純ロジックの JVM 単体テスト（記念日計算、JSONパース、フィルタ）
- `DESIGN.md` — 設計メモ

## ライセンス

[MIT License](LICENSE) です。
