# よる推し活 設計書

## 目的

推しているVTuberのライブ・予定・記念日・メモを1画面に集約する、個人用の推し活アプリ。

## 方針

- Kotlin + Android標準Viewのみ。Jetpack Compose / 外部ライブラリを使わず、依存は kotlin-stdlib と Android 標準のみ（JSONは同梱の最小パーサ MiniJson で処理し、JVM単体テストを可能にする）
- Gradle/AGPを使わないオフライン手動ビルド（aapt2 + kotlinc + D8、build-apk.sh）。他の「よる」シリーズと同方式
- 永続化は端末内のみ（SharedPreferences）。外部送信は Holodex API への GET のみ

## データ

- Holodex API v2: `/live`（ライブ＋予定、orgパラメータで事務所フィルタ）、`/channels`（一覧。名前検索は一覧取得＋端末側フィルタ）、`/live?channels=`（推し詳細の関連配信）
- APIキーはユーザーが設定画面で入力し SharedPreferences に保存。コードに埋め込まない
- キー未設定・通信失敗時は SampleData（実在IDを含まない同梱サンプル）へフォールバックし、バナーで「サンプルモード」を明示する

## 画面

単一 Activity + 下部タブ（推し / ライブ / 検索 / 設定）。推し詳細は同一 Activity 内で表示を切り替える。

| タブ | 内容 |
|---|---|
| 推し | お気に入りのみ。ライブ中を先頭、次回予定、記念日カウントダウン |
| ライブ | 全体のライブ/予定、事務所フィルタ |
| 検索 | チャンネル検索と ★ 登録、詳細への導線 |
| 設定 | APIキー管理、サンプルモード説明 |

## ロジック（テスト対象）

- `AnniversaryLogic`: yyyy-MM-dd / MM-dd から次回記念日までの日数（当日0、過ぎたら翌年）
- `HolodexParser` + `MiniJson`: Holodex JSON（配列 / items 形式の両対応）のパース
- `FilterLogic`: 事務所フィルタ、名前検索、推しタブ用ソート（ライブ中→予定→その他、時刻順）

## 未実装・将来

- 配信開始のプッシュ通知（WorkManager等が必要なため MVP 外）
- アイコン画像（チャンネル写真）の表示
- 記念日の通知
