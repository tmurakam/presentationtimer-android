# CLAUDE.md

このファイルは、このリポジトリで作業する Claude Code (claude.ai/code) に向けたガイダンスです。

## プロジェクト概要

プレゼンタイマ (Presentation Timer) — プレゼン用のカウントアップ/カウントダウンタイマーを表示し、
3つの時刻でベル(音+バイブレーション)を鳴らす(時刻の組は名前付きの「セット」として複数保存できる。仕様は iOS 版 `../presentationtimer` に合わせる)、シンプルな単一モジュールの Android アプリ (Kotlin)。
デフォルト文字列は英語で、日本語文字列は `values-ja/` にある。

## ビルド & よく使うコマンド

Java 17 が必要 (`.sdkmanrc` 参照、アプリモジュールでは `kotlin { jvmToolchain(17) }`)。

```bash
./gradlew assembleDebug          # デバッグ APK をビルド
./gradlew assembleRelease        # リリース APK をビルド (署名設定が必要、下記参照)
./gradlew build                  # チェックを含むフルビルド
./gradlew test                   # JVM ユニットテスト (モジュール: presentationTimer)
./gradlew connectedAndroidTest   # インストルメンテーションテスト、接続されたデバイス/エミュレータが必要
./gradlew lint                   # Android lint
```

モジュールは `presentationTimer` の1つのみ (namespace `org.tmurakam.presentationtimer`)。ルートの
`build.gradle` はプラグインバージョン (AGP, google-services, Crashlytics) を宣言するだけで、実際の
アプリ設定は `presentationTimer/build.gradle.kts` にある。

JVM ユニットテストは `src/test` の `BellSetsTest` (セットの追加・削除・切り替え) のみ。`src/androidTest`
(git 管理外) には定型的なサンプルがあるだけで、アプリロジックのテストではない。

### リリース署名

`presentationTimer/build.gradle.kts` ではリリース用の `signingConfig` ブロックがコメントアウトされて
いる。署名付きリリースをビルドするには、`presentationTimer/keystore.properties.sample` を
`presentationTimer/keystore.properties` (git 管理外) としてコピーし、`signingConfigs` ブロックと
`signingConfig = signingConfigs.getByName("release")` の行のコメントを解除する。

### Firebase

アプリは Firebase Crashlytics を使用している (`google-services.json` は `presentationTimer/` 配下に
コミットされている)。`FirebaseAnalytics` の利用コードは存在するが `MainActivity` でコメントアウト
されている。

## アーキテクチャ

`AppCompatActivity` ベースのアプリ (Jetpack Compose なし、ViewModel/DI フレームワークなし)。
View Binding を使用 (`buildFeatures.viewBinding = true`)。テーマは常にダークの
`Theme.AppCompat.NoActionBar` で、ツールバーが必要な画面はレイアウトに `Toolbar` を置く。
全画面 edge-to-edge で、`EdgeToEdge.kt` の `enableDarkEdgeToEdge()` / `applySystemBarInsets()` を使う
(ダイアログテーマの `TimeSetActivity` は対象外)。minSdk は 24 (Firebase Crashlytics の要件)。
タイマー画面下部のボタンは iOS 版に合わせたカプセル型の `MaterialButton` で、Material3 テーマは
`TimerButton` スタイルでボタンにだけ適用している (アプリのテーマは AppCompat のまま)。

- **`MainActivity`** — タイマー画面。`TimerLogic` と `BellRinger` を保持し、UI を直接制御する
  (ボタンラベル、経過時間の閾値に応じたテキスト色、画面点灯維持フラグなど)。カウントアップ/
  カウントダウン表示の切り替え (`mIsCountDown`) は表示上のものであり、内部的には常にゼロから
  カウントアップし続けるタイマー値そのものには影響しない。
- **`TimerLogic`** — Android UI から切り離された純粋なタイマーエンジン。`java.util.Timer` で
  1秒ごとに発火し、`TimerCallback` インターフェース (`onTimerUpdate`) 経由で通知する。
  状態の保存/復元 (`onSaveInstanceState`/`restoreInstanceState`) では経過秒数に加えて壁時計の
  タイムスタンプも保存し、バックグラウンド/回転で失われた時間を補正して経過時間に反映する。
- **`BellSet`** / **`BellSets`** — 名前・3つのベル時刻(秒)・終了時刻のベル番号を持つセットと、
  その一覧+使用中の位置。追加・削除・切り替えの規則はここにある (Android に依存しない)。
- **`Prefs`** — `SharedPreferences` (`<package>_preferences` ファイル) の薄いラッパー。セットは
  `bellSets` (JSON) と `currentBellSet` に保存する。未保存なら 2.1.x までのキー
  (`bell1Time` 等, `countDownTarget`) から「セット 1」を作る。
- **`BellRinger`** — 3つの `MediaPlayer` インスタンス (`R.raw.bell1..3`) とバイブレーションパターンを
  保持し、ベル番号 0-2 でインデックスする。
- **`PrefActivity`** — 設定画面の入れ物。中身の Fragment は次の2つ (`androidx.preference`)。
  - **`PrefFragment`** — 表示/バイブの設定、セット一覧 (丸を押して切り替え)、情報画面への行。
  - **`BellSetFragment`** — セットの名前、ベル時刻、終了時刻の旗、削除。
  タイマーの動作中はセットの切り替えと使用中セットの削除ができないので、`MainActivity` から
  `EXTRA_TIMER_RUNNING` を渡す。左端に押せるアイコンがある行は `IconButtonPreference`。
- **`TimeDialogFragment`** — 時:分:秒を `NumberPicker` で設定するダイアログ。
- **`InfoActivity`** — バージョン、ヘルプリンク、プライバシーポリシーリンクなどの About/ヘルプ画面。

### ベル番号の付け方の慣習

ベル番号は UI では 1始まり (`BellSet.target` も同じ) だが、`BellSet.times` と `BellRinger` は
0始まり (配列インデックス) になっている。変換に注意すること。
