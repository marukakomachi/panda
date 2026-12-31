# PANDA 復活プロジェクト 設計・移行記録

このドキュメントは、約10年以上前に作成された Eclipse ADT 時代の Android アプリ「**PANDA**」を最新の Android Studio / Gradle 環境へ復活させ、将来的な Google Play 公開まで進めるための設計記録および作業ログです。

---

## 1. プロジェクト概要と元ソース棚卸し（`panda.zip`）

- **アプリ名**: PANDA（ビリヤードスコア管理アプリ）
- **パッケージ名 / Application ID**: `jp.maruka.komachi`
- **元バージョン**: `versionCode = 7` / `versionName = "1.33"`
- **元の開発形式**: Eclipse ADT（`project.properties`: `target=android-7` / Android 2.1 相当、`AndroidManifest.xml`: `minSdkVersion="7"`, `targetSdkVersion="7"`）
- **元ファイル規模**（`bin/`・`gen/` を除く）:
  - Java ソース: **62 ファイル**（合計約 16,136 行、全ファイル UTF-8）
  - レイアウト XML: **51 ファイル**
  - 画像 / Drawable リソース: **516 ファイル**（不正ファイル名・`.9.png` なし）
  - 効果音（`res/raw/*.ogg`）: **13 ファイル**
  - その他リソース: `anim` 7 / `xml` 1 / `values` 6 / `values-ja` 1（`res/` 合計 595 ファイル）
  - Assets / 外部 JAR / NDK (`.so`): **なし**
- **依存関係・権限の調査結果**:
  - `project.properties` に `../facebook-android-sdk/facebook` への参照記述があったが、Java / XML コード内で参照は一切ないため移植時に除外可能。
  - 旧 Support Library（`android.support.*`）・HTTP 通信・外部ストレージ操作は未使用。標準 Android SDK API と SQLite (`SQLiteOpenHelper`) のみで構成。
  - パーミッションは `android.permission.WAKE_LOCK` のみ。
- **画面・機能構成（`AndroidManifest.xml` より）**:
  - **メニュー**: `MainMenuActivity`（ランチャー、`landscape`）, `GameMenuActivity`, `SettingMenuActivity`, `GameSelectActivity`
  - **ゲーム画面（8種目＋コメントアウト1）**:
    - 横画面（`landscape`）: `SetMatchActivity`, `BowlliardActivity`, `Apa9Activity`, `RotationActivity`, `StraightActivity`, `TakeBallsActivity`
    - 縦画面（`portrait`）: `JapanActivity`, `CaromActivity`
    - （Manifest 上コメントアウト済み：`SnookerActivity`）
  - **条件設定画面（5画面）**: `SetMatchConditionActivity`, `BowlliardConditionActivity`, `Apa9ConditionActivity`, `StraightConditionActivity`, `JapanConditionActivity`
  - **設定・マスタ・履歴（4画面）**: `ConfigActivity`（`PreferenceActivity`）, `PlayerListActivity`, `LocationListActivity`, `HistoryListActivity`（`ListActivity` 系）

---

## 2. 復活ロードマップ（チェックリスト）

### ステップ1：新規 Gradle プロジェクトへの移植と初回ビルド確認
- [x] 新規プロジェクトディレクトリ作成（`C:\Users\maruk\AndroidStudioProjects\Panda`）
- [x] Gradle Wrapper（Gradle 9.6.0）および環境設定ファイルの配置
- [x] `settings.gradle.kts` / `build.gradle.kts` / `gradle/libs.versions.toml` / `app/build.gradle.kts` 作成
- [x] `panda.zip` から `src`（62ファイル）・`res`（595ファイル）・`AndroidManifest.xml` の抽出（Eclipse 管理ファイル・`bin/`・`gen/`・未使用 Facebook SDK 参照は除外）
- [x] `AndroidManifest.xml` の AGP 9 / Android 12+ 最小対応（`package` / `versionCode` / `versionName` / `<uses-sdk>` 削除、`MainMenuActivity` に `android:exported="true"` 追加）
- [x] リソースパースエラーの最小修正（`@+id/android:list` / `@+id/android:empty` → `@android:id/list` / `@android:id/empty`）
- [x] `:app:assembleDebug` ビルド成功・`app-debug.apk` 生成確認

### ステップ2：最新 Android 端末での動作安定化（重要不具合の修正）
- [x] **`PandaActivity` / `EntryListActivity` の `MediaPlayer` リーク対策（優先度：高）**
  - 現状：`PandaActivity.onCreate()` や `EntryListActivity.onCreate()` で画面遷移のたびに `MediaPlayer.create(...)` を生成しており、古いインスタンスの `release()` も行われていなかった。
  - 対策：アプリ全体で共有する `SoundPool` ベースの `SoundEffectManager` / `SoundEffect`（`jp.maruka.komachi.sound`）へ移行し、`pauseSound()` も `stopInterruptible()` に置換した。
- [x] **SQLite `Cursor` クローズ漏れ・DAO の `Activity` コンテキスト保持解消（優先度：高）**
  - 現状：実機 Logcat 上で `W/System: A resource failed to call AbstractCursor.close.` が複数回発生。`EntryInfoDao` / `HistoryInfoDao` で `Cursor` をクローズせず、`EntryInfoDao` コンストラクタが渡された `Activity` コンテキストをそのまま保持していた。
  - 対策：`EntryInfoDao` と `HistoryInfoDao` の全クエリで `try (Cursor ...)` により `Cursor` を確実にクローズし、`EntryInfoDao` では `getApplicationContext()` を使用、`save()` 内も既存の `SQLiteDatabase` を引き継ぐよう修正した。
- [x] **`MatchActivity` の非推奨 `WakeLock` 整理（優先度：中）**
  - 現状：`PowerManager.SCREEN_DIM_WAKE_LOCK`（非推奨）と `WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON` が併用されており、`switchLight()` に文字列の `==` 比較バグもあった。
  - 対策：`FLAG_KEEP_SCREEN_ON` に統一し、`PowerManager` / `WakeLock` 処理・`AndroidManifest.xml` の `WAKE_LOCK` パーミッションを削除。`setScreenBackLight()` の初期値・null 安全化と `switchLight()` の `.equals()` 比較も修正した。
- [x] **エミュレータ／実機での全画面動作確認（優先度：高）**
  - メニュー、プレイヤー／場所登録、各種目スコア入力、履歴保存・復元、共有（`ACTION_SEND`）の動作を通しで確認する（`Pixel_10` API 37＋Xiaomi 相当解像度および実機 Xiaomi 端末でのビルド・実動作確認完了）。
- [x] **Android 15+ Edge-to-Edge・画面サイズ／切り欠き対応（優先度：中）**
  - 現状：`compileSdk = 37` / `targetSdk = 37` かつ `android:Theme` / `Theme_Black_NoTitleBar` 世代のレイアウト（`dip` 固定余白・`ViewSetting.getFullWidth()/getHeight()` の非推奨 `Display.getWidth()/getHeight()` 使用）。
  - 対策：`WindowInsetsHelper` による `systemBars | displayCutout` パディングおよびノート背景（`main_back`）の内側適用、`ViewSetting` の `WindowMetrics` 対応、Material `NoActionBar` テーマ群（`main_theme` / `game_theme_black` / `game_theme_light`）導入と `MatchActivity` / `ConfigActivity` の `setTheme()` タイミング修正、各レイアウト余白・`GameSelect` 6列×2行化・`japan_condition` ラジオ幅調整、および `BallProgress` / `ProgressCircle` の属性値小数パース修正を実施した。
- [x] **戻る操作の整理（優先度：低〜中）**
  - 現状：`MainMenuActivity`・`MatchActivity`・`ConditionActivity` が非推奨パターンの `onKeyDown(KeyEvent.KEYCODE_BACK)` で戻る操作を制御しており、API 33+ の予測型戻るジェスチャー（Predictive Back）や `ColorDialog.setBackPressEnable(false)` が正しく機能しないリスクがあった。
  - 対策：`AndroidManifest.xml` に `android:enableOnBackInvokedCallback="true"` を追加し、`PandaActivity` へ `OnBackInvokedCallback`（API 33+）および API 24–32 フォールバックを集約。各画面の `onKeyDown` を移行し、`ColorDialog.setBackPressEnable()` で `setCancelable()` / `setCanceledOnTouchOutside()` も同期するよう修正した。

### ステップ3：コード・UI の段階的モダン化（任意）
- [x] レイアウト XML の `fill_parent`（31 ファイル＋`styles.xml`）を `match_parent` に整理（Java 6 ファイルの `FILL_PARENT` も `MATCH_PARENT` 化）、Android 2.x 世代のテーマ（`android:Theme`, `Theme_Black_NoTitleBar`, `Theme.Dialog`）の見直し（`Theme.NotitleDialog` を `android:Theme.Material.Light.Dialog` へ更新）
- [x] `ConfigActivity`（`PreferenceActivity`）や `ListActivity` 系（`PlayerListActivity`, `LocationListActivity`, `HistoryListActivity` 等、計7箇所参照）の AndroidX（`AppCompatActivity` / `PreferenceFragmentCompat` / `RecyclerView` または Jetpack Compose）への段階的移行検討（`ConfigActivity` → `AppCompatActivity`＋`PreferenceFragmentCompat`、`EntryListActivity` 系 → `AppCompatActivity`＋`RecyclerView`、`PreferenceManager` → `androidx.preference.PreferenceManager` へ移行完了）
- [x] スコア計算ロジック（`ApaScoreAnalyzer`, `BowlliardScoreAnalyzer`, `StraightScoreAnalyzer`, `game/data/*`）に対する JUnit 単体テストの追加（6 テストクラス・19 ケース全パス、`TakeBallsInfo` / `BowlliardScoreAnalyzer` の不具合修正含む）
- [x] Git リポジトリ初期化（`git init`）と段階ごとのコミット運用開始

### ステップ4：Google Play 公開準備（技術準備・ストア素材完了／署名・Play Console 登録待ち）
- [x] **公開形態の決定**: 新規アプリとして公開（`applicationId = "jp.maruka.komachi.panda"`, `versionCode = 1`, `versionName = "2.0.0"` へ更新済み。詳細は [PLAY_RELEASE_CHECKLIST.md](PLAY_RELEASE_CHECKLIST.md) を参照）
- [x] アプリアイコンの現代化（Adaptive Icon：`mipmap-anydpi-v26` + 前面/背面レイヤー、Play ストア用 512x512 アイコン `docs/store/play_store_icon_512.png`）
- [x] 公開時点の Google Play 対象 API レベル要件（`targetSdk = 37`）および 16KB ページサイズ（`.so` 0件＋16KB エミュレータ実動確認）・各種ポリシー（権限 0件）の再確認
- [x] リリースビルド（`:app:bundleRelease` / AAB 形式）生成と R8 難読化設定（`optimization { enable = true }` 時の動作確認、`Serializable` 全 21 クラスの `serialVersionUID` 固定と履歴復元検証含む）
- [ ] Play Console 登録作業（フィーチャーグラフィック `docs/store/play_store_feature_graphic_1024x500.png`・プライバシーポリシー `docs/privacy-policy.html`・説明文 `docs/store/STORE_LISTING.md` は作成済み。新規 Keystore 作成・スクショ準備・Console 申請は [PLAY_RELEASE_CHECKLIST.md](PLAY_RELEASE_CHECKLIST.md) を参照）

---

## 3. 設計判断と実施ログ（ステップ1）

### 採用した構成・バージョンとその理由
| 項目 | 設定値 | 採用理由 |
| --- | --- | --- |
| プロジェクト配置 | `C:\Users\maruk\AndroidStudioProjects\Panda` | 既存の実験用 `MyApplication` と分離し、独立した管理・Git 運用ができるようにするため |
| Gradle / AGP | Gradle `9.6.0` / AGP `9.4.1` | 同環境の Android Studio テンプレート（`MyApplication`）で動作実績があり、ローカル環境と整合しているため |
| Java 設定 | ビルド実行 JDK 25 (`Studio JBR`) / `sourceCompatibility` & `targetCompatibility = VERSION_11` / UTF-8 | AGP 9 系の標準構成に合わせつつ、既存 Java ソースを無改造でコンパイル可能にするため |
| SDK バージョン | `compileSdk = 37`, `targetSdk = 37`, `minSdk = 24` | インストール済み SDK（`android-37.0`）を使用し、現行 Android 端末（Android 7.0 以降）をカバーするため |
| ID / バージョン | `namespace = "jp.maruka.komachi"`, `applicationId = "jp.maruka.komachi"`, `versionCode = 7`, `versionName = "1.33"` | 元アプリのメタ情報をそのまま引き継ぐため（新規公開する場合はステップ4で変更可） |
| 外部依存関係 | `testImplementation(libs.junit)` のみ | 元のソースが標準 SDK のみで書かれており、ステップ1では不要な AndroidX / Material 依存を入れず最小構成で通すため |

### ステップ1で加えた変更点一覧
1. **除外したファイル・設定**
   - Eclipse 管理・生成物（`bin/`, `gen/`, `.project`, `.classpath`, `project.properties`, `proguard.cfg`, `lint.xml`, `.gitignore`）を除外。
   - `project.properties` に残っていた `facebook-android-sdk` 参照は実使用がないため除外。
2. **`app/src/main/AndroidManifest.xml`**
   - `<manifest>` から `package="jp.maruka.komachi"`, `android:versionCode="7"`, `android:versionName="1.33"` を削除（`app/build.gradle.kts` へ移管）。
   - `<uses-sdk android:minSdkVersion="7" android:targetSdkVersion="7" />` を削除（`app/build.gradle.kts` へ移管）。
   - `<activity android:name=".MainMenuActivity" ...>` に `android:exported="true"` を追加（Android 12+ / `targetSdk >= 31` で `<intent-filter>` を持つコンポーネントに必須）。
3. **レイアウト XML の修正（リソースパーサーエラー対応）**
   - 対象ファイル：`app/src/main/res/layout/historylist.xml`, `locationlist.xml`, `playerlist.xml`
   - 内容：`android:id="@+id/android:list"` → `android:id="@android:id/list"`、`android:id="@+id/android:empty"` → `android:id="@android:id/empty"`（各ファイル 2 箇所、計 6 箇所）。
   - 理由：AGP 9 の `parseDebugLocalResources` ではリソース名に `:` を含む `@+id/android:...` がバリデーションエラー（`':' is not a valid resource name character`）になるため、標準のシステム ID 参照形式へ修正。
   - Java ソースファイル（62 ファイル）はステップ1では一切未変更。

### ビルド検証結果（ステップ1）
- **実施日時**: 2026-12-12
- **実行コマンド**:
  ```powershell
  $env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
  $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
  .\gradlew.bat :app:assembleDebug --no-daemon
  ```
- **結果**: `BUILD SUCCESSFUL in 34s`（終了コード `0`）
- **成果物**: `app/build/outputs/apk/debug/app-debug.apk`（`4,194,193` bytes）
- **コンパイル時の警告・ノート**:
  - `compileDebugJavaWithJavac` にて、非推奨（deprecated）API の使用・オーバーライドに関するノートが出力（例：`PreferenceActivity`, `ListActivity`, `PowerManager.SCREEN_DIM_WAKE_LOCK`, `Display.getWidth()/getHeight()`, `ViewGroup.LayoutParams.FILL_PARENT` 等）。これらはステップ2以降で順次解消予定。

---

## 4. 今後の作業ログ用テンプレート（ステップ2以降）

```markdown
### YYYY-MM-DD: ステップX - 作業タイトル
- **目的**: 
- **変更ファイル**:
  - `...`: 変更概要
- **確認コマンド / テスト結果**:
  - 
- **残課題 / メモ**:
  - 
```

### 2026-12-12: ステップ2 - 動作安定化（効果音 SoundPool 化・Cursor リーク修正・WakeLock 整理）
- **目的**:
  - 実機（Xiaomi `2407FPN8ER` / Android 16）初回確認時の Logcat で検出された `MediaPlayer finalized without being released` および `A resource failed to call AbstractCursor.close.` の解消、ならびに非推奨 `WakeLock` と `WAKE_LOCK` パーミッションの整理。
- **変更ファイル**:
  - `app/src/main/java/jp/maruka/komachi/sound/SoundEffectManager.java`（新規）: アプリ全体で 1 回だけ 13 効果音をロードする `SoundPool` シングルトンを実装（`AudioAttributes.USAGE_GAME` / `CONTENT_TYPE_SONIFICATION`）。
  - `app/src/main/java/jp/maruka/komachi/sound/SoundEffect.java`（新規）: 既存の `se_*.start()` 呼び出し互換用の再生ハンドルクラスを追加。
  - `app/src/main/java/jp/maruka/komachi/PandaActivity.java` / `entry/EntryListActivity.java`: `MediaPlayer.create(...)` を `SoundEffectManager` 経由の `SoundEffect` 参照へ移行。
  - `app/src/main/java/jp/maruka/komachi/game/JapanActivity.java` / `SetMatchActivity.java` / `condition/ConditionActivity.java` / `condition/JapanConditionActivity.java`: 不要になった `isPlaying()` / `seekTo(0)` 呼び出しを整理。
  - `app/src/main/java/jp/maruka/komachi/game/MatchActivity.java`: `pauseSound()` を `SoundEffectManager.stopInterruptible()` に統一。`PowerManager` / `WakeLock` を削除して `FLAG_KEEP_SCREEN_ON` に統一し、`onResume()` での反映・設定初期値読み出し・`switchLight()` の `.equals()` 比較修正を実施。
  - `app/src/main/AndroidManifest.xml`: 不要になった `android.permission.WAKE_LOCK` を削除。
  - `app/src/main/java/jp/maruka/komachi/db/access/EntryInfoDao.java` / `HistoryInfoDao.java`: 全 `Cursor` 取得箇所を `try-with-resources` で自動クローズ化し、`EntryInfoDao` の `Context` 保持を `getApplicationContext()` ベースに修正、`save()` 内で既存 `SQLiteDatabase` を使うように改善。
- **確認コマンド / テスト結果**:
  - `.\gradlew.bat :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 29s`（終了コード `0`）。
  - ソース全文検索（`MediaPlayer|WakeLock|PowerManager|WAKE_LOCK`）: コード上の残存参照ゼロを確認。
  - 実機（Xiaomi `2407FPN8ER`, `AES4EYS8I78TOR9D`, Android 16）へのデプロイ・起動確認：`MainMenuActivity` が正常起動し、Logcat 上で `MediaPlayer finalized without being released`・`AbstractCursor.close` 警告・クラッシュがすべてゼロであることを確認。`adb shell dumpsys package jp.maruka.komachi` で `WAKE_LOCK` 権限が削除されたことを確認。
- **残課題 / メモ**:
  - 実機での全画面手動操作（各種目スコア入力、リスト追加・削除・履歴参照、ライト切替ボタン、`ACTION_SEND` 共有）の網羅確認と、Android 15+/16 の Edge-to-Edge・切り欠き対応、予測型戻るジェスチャー対応が残っている。

### 2026-12-13: ステップ2 - Edge-to-Edge・レイアウトはみ出し修正と `TakeBallsActivity` クラッシュ修正
- **目的**:
  - 実機確認時に報告された「Player List / Location List のノート背景からはみ出す表示」「各ゲーム Condition 画面のはみ出し」「スコア入力画面のはみ出し」の解消、ならびにエミュレータ検証中に発覚した API 37 での黒画面問題（`MatchActivity`）および `TakeBallsActivity` 起動時クラッシュの修正。
- **変更ファイル**:
  - `app/src/main/java/jp/maruka/komachi/view/util/WindowInsetsHelper.java`（新規）: `systemBars() | displayCutout()` インセット（API 30+ `WindowInsets.Type` / API 24–29 フォールバック）を `android.R.id.content` に適用し、システムバー文字色制御とノート背景 `R.drawable.main_back` のパディング内ルート View への適用を集約。
  - `app/src/main/java/jp/maruka/komachi/view/util/ViewSetting.java`: 非推奨 `Display.getWidth()/getHeight()` を廃止し、`WindowMetrics`（API 30+）ベースでシステムバー・切り欠き除外後の利用可能サイズを返すよう更新。
  - `app/src/main/res/values/themes.xml`: Material `NoActionBar` ベースの `main_theme`・`game_theme_black`・`game_theme_light` を定義（ノート画面の背景外枠を黒に固定し、`main_back` の画面端張り付きを解消）。
  - `app/src/main/AndroidManifest.xml`: 各ゲーム `Activity` と `ConfigActivity` に `@style/game_theme_black` を付与。
  - `app/src/main/java/jp/maruka/komachi/PandaActivity.java` / `entry/EntryListActivity.java`: `onContentChanged()` で `WindowInsetsHelper.applyWindowInsets(...)` を自動適用。
  - `app/src/main/java/jp/maruka/komachi/game/MatchActivity.java` / `ConfigActivity.java`: `setTheme(...)` を `super.onCreate()` より前に移動して `R.style.game_theme_black` / `R.style.game_theme_light` を正しく反映（API 37 で `SetMatchActivity`・`BowlliardActivity`・`RotationActivity` が黒画面になる問題を解消）し、`WindowInsetsHelper` と連動。
  - `app/src/main/res/layout/playerlist.xml` / `locationlist.xml` / `historylist.xml` / `codition_base.xml` / `setmatch_condition.xml` / `straight_condition.xml` / `bowlliard_condition.xml` / `game_menu.xml` / `setting_menu.xml`: `main_back.png` の上部リング穴・下部破れ縁と重ならないよう上下マージンおよび `btn_game_start` 位置を調整。
  - `app/src/main/res/layout/game_select.xml`: `GridView` を `numColumns="6"`・`layout_height="175dip"`・`layout_marginTop="70dip"` に調整し、全 12 種目（`3-Carom` / `Japan` を含む）が 2 行に収まるよう修正。
  - `app/src/main/res/layout/japan_condition.xml`: `Rack` ラベルと `scoreDisplay`（`rack5` / `rack10`）の横幅固定（`150dip`）による `"10"` 潰れを解消するため、水平 `LinearLayout` でまとめ `wrap_content` + `singleLine="true"` 化。
  - `app/src/main/java/jp/maruka/komachi/view/BallProgress.java` / `ProgressCircle.java`: AAPT2 / 現行 Android が `radius="9dip"` 等を `"9.0dip"` と返すため `Integer.valueOf` が `NumberFormatException` となり `TakeBallsActivity` が起動直後にクラッシュしていた問題を `Float.parseFloat` + `Math.round` パースへ修正。
- **確認コマンド / テスト結果**:
  - `.\gradlew.bat :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 36s`（終了コード `0`）。
  - `Pixel_10` エミュレータ（API 37, `1080x2424`, `420dpi`, カメラ切り欠き `142px`）でのスクリーンショット確認：メニュー、プレイヤー/場所/履歴一覧、種目選択（12種目）、全条件設定（`Japan` 修正後含む）、全対応ゲーム画面（`TakeBallsActivity` 修正後含む）、`ConfigActivity` で切欠き・バー被り・はみ出しなし。
  - Xiaomi 実機相当の仮想表示設定（`wm size 1220x2712` / `wm density 520`、論理解像度約 `375dp x 834dp`）でのスポット確認（`PlayerListActivity`, `Apa9ConditionActivity`, `TakeBallsActivity`）：見切れ・重なりなし（確認後に `wm size reset` / `wm density reset` 済み）。
  - Logcat（`AndroidRuntime:E`）確認：`jp.maruka.komachi` 起因の例外・クラッシュゼロ。
- **残課題 / メモ**:
  - 実機（Xiaomi `2407FPN8ER`）での最終視覚・操作確認（`ACTION_SEND` 共有・ライト切替含む）、および戻る操作の整理（Predictive Back 対応）が残っている。

### 2026-12-13: ステップ2 - 戻る操作の整理（Predictive Back 対応）と機能通し検証
- **目的**:
  - Android 13+（API 33+）の予測型戻るジェスチャー（Predictive Back）環境で `onKeyDown(KeyEvent.KEYCODE_BACK)` が素通りし、終了確認ダイアログのバイパスや `ConditionActivity` の `GameSelectActivity` スキップ、`ColorDialog`（`setBackPressEnable(false)`）のキャンセルによる操作不能が発生しないよう、公式 Back API へ移行する。あわせて未検証だった共有（`ACTION_SEND`）・バックライト切替・履歴参照を含めて通し確認する。
- **変更ファイル**:
  - `app/src/main/AndroidManifest.xml`: `<application>` に `android:enableOnBackInvokedCallback="true"` を追加。
  - `app/src/main/java/jp/maruka/komachi/PandaActivity.java`: `onStart()` / `onDestroy()`・`shouldInterceptBack()`・`onHandleBack()`・`updateBackCallbackRegistration()`・`Api33BackCompat`（`@TargetApi(33)` 隔離した `OnBackInvokedCallback` 登録）および API 24–32 用 `onBackPressed()` フォールバックを実装。
  - `app/src/main/java/jp/maruka/komachi/MainMenuActivity.java`: `onKeyDown(KEYCODE_BACK)` を廃止し `shouldInterceptBack()` / `onHandleBack()` に移行。終了確認ダイアログの多重表示防止と `onDestroy()` での `dismiss()` を追加。
  - `app/src/main/java/jp/maruka/komachi/game/MatchActivity.java`: `!isHistory` 時のみ戻る操作を横取りするよう移行（履歴参照時は直接戻る）。`waitDialog` / `quitDialog` の `isShowing()` ガードと `onDestroy()` でのクリーンアップを追加。
  - `app/src/main/java/jp/maruka/komachi/game/condition/ConditionActivity.java`: `onKeyDown(KEYCODE_BACK)` を廃止し、`shouldInterceptBack()` / `onHandleBack()` 経由で `backToGameSelect()` を実行するよう移行。
  - `app/src/main/java/jp/maruka/komachi/view/ColorDialog.java`: `setBackPressEnable(boolean enable)` 内で `setCancelable(enable)`・`setCanceledOnTouchOutside(enable)` も更新するよう修正（API 33+ の `Dialog` 戻る制御・外タップでの操作不能を防止）。
- **確認コマンド / テスト結果**:
  - `.\gradlew.bat :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 54s`（終了コード `0`）。
  - `Pixel_10` エミュレータ（API 37）自動 E2E 検証（`T1`〜`T6` 全項目パス）：
    - `T1`: `MainMenuActivity` で戻る実行 → 終了確認ダイアログ表示、Cancel でメニューに留まることを確認。
    - `T2`: `ConditionActivity` の `name_A` 選択ダイアログ（`backPressEnable = false`）表示中に戻る実行 → 閉じずに維持され、Cancel 後に `name_A` ボタンが引き続き反応することを確認。
    - `T3`: `ConditionActivity` で戻る実行 → `GameSelectActivity` へ戻ることを確認。
    - `T4`: `MatchActivity`（`SetMatchActivity`）でバックライト切替（`btn_light` 2回）・共有（`btn_share` → `ChooserActivityLauncher` 起動 → 戻る後に `waitDialog` 解消）・戻る実行（終了確認ダイアログ表示 → OK で `GameMenuActivity` へ戻る）を確認。
    - `T5`: `HistoryListActivity` 長押し → Detail → 履歴 `MatchActivity`（`isHistory == true`）で戻る実行 → 終了確認ダイアログを出さずに `HistoryListActivity` へ直接戻ることを確認。
    - `T6`: Logcat で `FATAL EXCEPTION`・`AndroidRuntime`・`WindowLeaked` がゼロであることを確認。
- **残課題 / メモ**:
  - 実機（Xiaomi `2407FPN8ER`）での最終操作確認（共有・戻る操作など）後、ステップ3（UI/コードの段階的モダン化・単体テスト）またはステップ4（Google Play 公開準備）へ進む。

### 2026-12-13: ステップ3 - レイアウト・テーマ整理とスコア計算 JUnit 単体テスト追加
- **目的**:
  - レイアウト定義の非推奨定数（`fill_parent` / `FILL_PARENT`）・旧ダイアログテーマ（`android:style/Theme.Dialog`）・非推奨丸め定数（`BigDecimal.ROUND_HALF_UP`）を現代化し、スコア計算ロジックに対する JUnit 4 単体テスト群を追加して今後のリファクタリングや機能追加時の回帰検証基盤を整備する。
- **変更・追加ファイル**:
  - レイアウト XML（31 ファイル）＋ `app/src/main/res/values/styles.xml`: `fill_parent` をすべて `match_parent` に置換。
  - `app/src/main/java/jp/maruka/komachi/PandaActivity.java` / `entry/EntryListActivity.java` / `game/Apa9Activity.java` / `game/SetMatchActivity.java` / `game/StraightActivity.java` / `view/HorizontialListView.java`: `LayoutParams.FILL_PARENT` を `LayoutParams.MATCH_PARENT` に置換。
  - `app/src/main/res/values/themes_dialog.xml`: `Theme.NotitleDialog` の親スタイルを `android:style/Theme.Dialog` から `android:Theme.Material.Light.Dialog`（透過背景）へ更新。
  - `app/src/main/java/jp/maruka/komachi/game/calc/ApaScoreAnalyzer.java` / `BowlliardScoreAnalyzer.java` / `StraightScoreAnalyzer.java` / `game/data/CaromInfo.java` / `RotationInfo.java`: 非推奨 `BigDecimal.ROUND_HALF_UP` を `RoundingMode.HALF_UP` へ移行。
  - `app/src/main/java/jp/maruka/komachi/game/data/TakeBallsInfo.java`: `gameGot()` が `Score` オブジェクト自体と文字列を比較して常に `false` になっていたバグ（`scores[gameNo].status().equals(a_or_b)` へ修正）、および `undo()` の走査・`raceTo = 1` 時 `ArrayIndexOutOfBoundsException` リスク（末尾から `!isNoScore()` を 1 件だけ undo する処理へ修正）を解消。
  - `app/src/main/java/jp/maruka/komachi/game/calc/BowlliardScoreAnalyzer.java`: 単体テストで判明した 10 フレーム目終了時の無条件 `shoot.add(shootPoint)` による 0 点ミス水増しバグ（オープンフレーム等で `shootPoint == 0` でもミス数が +1 されていた）を `if (shootPoint > 0)` ガードで修正。
  - `app/src/test/java/jp/maruka/komachi/game/calc/ApaScoreAnalyzerTest.java` / `BowlliardScoreAnalyzerTest.java` / `StraightScoreAnalyzerTest.java` / `game/data/SetMatchInfoTest.java` / `TakeBallsInfoTest.java` / `CaromInfoTest.java`（新規 6 ファイル）: 各種目の得点・平均・ハイラン・セーフティ・ハンデ・ゲーム終了判定・Undo・ファール判定を網羅する単体テストを追加。
- **確認コマンド / テスト結果**:
  - ソース全文検索（`fill_parent|FILL_PARENT|Theme\.Dialog|ROUND_HALF_UP`）: `app/src/main` 配下で残存ゼロ（`LEGACY_CHECK_CLEAN`）を確認。
  - `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 28s`（終了コード `0`）。
  - JUnit 結果サマリ：6 テストクラス・計 **19 テストケース** 全パス（`failures=0`, `errors=0`, `skipped=0`）。
- **残課題 / メモ**:
  - `ConfigActivity` / `ListActivity` 系の AndroidX（`AppCompatActivity` / `RecyclerView` 等）移行に進むか、現行の軽量 SDK 構成のままステップ4（Google Play 公開準備：署名キー確認、Adaptive Icon、R8/AAB ビルド）へ進むかは次工程として選択可能。

### 2026-12-13: ステップ3 - ConfigActivity / ListActivity 系の AndroidX（AppCompat / PreferenceFragmentCompat / RecyclerView）移行
- **目的**:
  - 非推奨の `PreferenceActivity`・`ListActivity`・`android.preference.PreferenceManager` を AndroidX 標準コンポーネント（`AppCompatActivity`・`PreferenceFragmentCompat`・`RecyclerView`）へ移行し、将来の Android バージョンや保守性を確保する。あわせて `EntryListActivity` に残っていた `static` フィールドによる Activity/View 参照保持を解消する。
- **変更・追加ファイル**:
  - `gradle/libs.versions.toml` / `app/build.gradle.kts`: `androidx.appcompat:appcompat:1.8.0`、`androidx.preference:preference:1.2.1`、`androidx.recyclerview:recyclerview:1.4.0` を追加して Gradle 同期。
  - `app/src/main/res/values/themes.xml`: `main_theme`・`game_theme_black`・`game_theme_light` の親テーマを `Theme.AppCompat.*` 系へ変更。
  - `app/src/main/java/jp/maruka/komachi/PandaActivity.java` / `game/MatchActivity.java`: `android.preference.PreferenceManager` を `androidx.preference.PreferenceManager` に変更。
  - `app/src/main/java/jp/maruka/komachi/ConfigActivity.java` / `res/layout/config_main.xml` / `res/xml/config.xml`: `AppCompatActivity` ＋ `ConfigFragment extends PreferenceFragmentCompat` 構成へ全面移行（`app:iconSpaceReserved="false"` で余白統一）。
  - `app/src/main/java/jp/maruka/komachi/entry/EntryRecyclerAdapter.java` / `PlayerRecyclerAdapter.java` / `LocationRecyclerAdapter.java`（新規 3 ファイル）: `RecyclerView.Adapter` と長押しコールバックを実装（なお条件設定・フィルタダイアログ内 `ListView` 用の既存 `EntryListAdapter` / `PlayerListAdapter` / `LocationListAdapter` は互換維持）。
  - `app/src/main/java/jp/maruka/komachi/entry/EntryListActivity.java` / `PlayerListActivity.java` / `LocationListActivity.java` / `HistoryListActivity.java` ＋ `res/layout/playerlist.xml` / `locationlist.xml` / `historylist.xml`: `ListActivity` から `AppCompatActivity` ＋ `RecyclerView`（`LinearLayoutManager` ＋ `DividerItemDecoration` ＋ `emptyView` 切替）へ移行し、`EntryListActivity` の `static` フィールドをインスタンス変数化・ダイアログ終了時 `dismiss()` を追加。
- **確認コマンド / テスト結果**:
  - ソース全文検索（`\bListActivity\b|\bPreferenceActivity\b|android\.preference\.`）: `app/src/main` 配下で残存ゼロ（`ANDROIDX_STATIC_CHECK_CLEAN`）。
  - `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 2m 39s`（終了コード `0`）、単体テスト 6 クラス・19 件すべてパス（`failures=0`, `errors=0`, `skipped=0`）。
  - `Pixel_10` エミュレータ（API 37）E2E・視覚検証（`V1`〜`V6` 全項目パス）：`PlayerListActivity` / `LocationListActivity` / `ConfigActivity` / `HistoryListActivity`（フィルタ・詳細表示・戻る）および `ConditionActivity` の `PlayerListAdapter` ポップアップの正常表示・操作を確認し、Logcat 上 `FATAL EXCEPTION`・`AndroidRuntime`・`WindowLeaked` ゼロを確認。
- **残課題 / メモ**:
  - ステップ3の全項目が完了。実機確認・Git コミット後、ステップ4（Google Play 公開準備：公開形態と署名キー確認、Adaptive Icon 作成、R8/AAB 検証）へ進む。

---

### 2026-12-13: ステップ4 - Google Play 公開技術準備（Adaptive Icon・R8/AAB・ポリシー/16KB 検証）
- **目的**:
  - `applicationId = "jp.maruka.komachi"` / `versionCode = 7` / `versionName = "1.33"` を維持したまま、Google Play 公開に耐える技術要件（Adaptive Icon、512×512 ストアアイコン、R8 最適化・リソース圧縮・AAB 生成、16KB ページサイズ・権限・マニフェスト監査、公開手順ガイド整備）を完了する。
- **変更・追加ファイル**:
  - `app/src/main/res/mipmap-anydpi-v26/{ic_launcher,ic_launcher_round}.xml`, `app/src/main/res/values/ic_launcher_background.xml`（`#F9F5E9`）, `app/src/main/res/mipmap-{mdpi,hdpi,xhdpi,xxhdpi,xxxhdpi}/{ic_launcher_foreground,ic_launcher,ic_launcher_round}.png`, `docs/store/play_store_icon_512.png`, `app/src/main/AndroidManifest.xml`: 現行 `launcher_03.png` を忠実に高解像度化した Adaptive Icon 一式および Play ストア用 512×512 不透明 PNG を作成し、マニフェストの `android:icon` / `android:roundIcon` を `@mipmap/ic_launcher` / `@mipmap/ic_launcher_round` へ更新。
  - `app/proguard-rules.pro`（新規）, `app/build.gradle.kts`: `optimization { enable = true }` と Keep ルールを設定し、ローカルの gitignore 済み `keystore.properties` が存在する場合のみ自動でリリース署名を適用する構成を追加。
  - `app/src/main/res/values/styles.xml`: `:app:lintVitalRelease` で検出された `[AaptCrash]` エラー（スタイル内の `@+id/header` / `@+id/footer`）を `<item type="id" ... />` ＋ `@id/...` 形式へ修正。
  - `app/src/main/java/jp/maruka/komachi/db/data/{EntryInfo,GameInfo,HistoryInfo,LocationInfo,PlayerInfo}.java`, `game/data/{MatchInfo,Apa9Info,BowlliardInfo,CaromInfo,JapanInfo,RotationInfo,SetMatchInfo,StraightInfo,TakeBallsInfo}.java`（14 ファイル・全 21 クラス/内部クラス）, `app/src/test/java/jp/maruka/komachi/game/data/SerializationCompatibilityTest.java`（新規）:
    - R8 検証中に `optimization { enable = true }`（`-allowaccessmodification`）により `MatchInfo.getGameResultMessage()` 等が `protected` → `public` 化されて自動計算 `serialVersionUID` が変化し、デバッグ版保存済みデータの復元で `InvalidClassException` が起きる不具合を発見。未難読化ビルドと完全一致する `serialVersionUID` を全 21 クラスへ明示宣言し、`proguard-rules.pro` と互換性テストを追加して恒久解消した。
  - `docs/PLAY_RELEASE_CHECKLIST.md`（新規）: 監査結果、公開形態（上書き更新 vs 新規公開）の判断手順、Keystore 作成・`keystore.properties` 設定・Data Safety / プライバシーポリシー・ストア素材チェックリストを整理。
- **確認コマンド / テスト結果**:
  - `.\gradlew.bat :app:testDebugUnitTest :app:bundleRelease :app:assembleRelease :app:assembleDebug --no-daemon`: `BUILD SUCCESSFUL in 1m 47s`（終了コード `0`）、単体テスト 7 クラス・**21 件**すべてパス、`lintVitalRelease` エラー 0 件。
  - 成果物サイズ：`app-debug.apk`（`8,005,505` B）→ `app-release-unsigned.apk`（`3,543,867` B / 約 55.7% 削減）、`app-release.aab`（`4,082,492` B）。`jar tf` で `.so` **0 件**・Adaptive Icon 同梱・旧未使用ランチャー画像削除を確認、`dexdump` で全 21 個の `serialVersionUID` 保持を確認。
  - マージ済みリリース `AndroidManifest.xml`: `targetSdkVersion="37"`, `minSdkVersion="24"`, `enableOnBackInvokedCallback="true"`, ユーザー向け権限 0 件を確認。
  - `Pixel_10` 16KB ページサイズエミュレータ（`android-37.2` `google_apis_playstore_ps16k`）E2E 検証：旧デバッグ版で登録・保存したプレイヤー（`Alice`・`Bob`）および `1 Pocket`（`TakeBallsInfo`）中断データの上へ再署名済み R8 リリース APK を上書きインストールし、ランチャー／アプリ詳細の Adaptive Icon 表示、`Resume Game` による旧デバッグ版データのエラーなし復元、`HistoryListActivity`、`CaromActivity`（`ProgressCircle`）、`PlayerListActivity` / `LocationListActivity`、`ConfigActivity`（縦横画面回転での `ConfigFragment` 再生成）をすべて正常確認、Logcat 上のアプリ起因エラー・リーク 0 件を確認。
- **残課題 / メモ**:
  - 技術面の公開準備（ステップ4）はすべて完了。公開時の方針決定（既存上書き or 新規公開）、`.jks` 署名鍵の準備、Play Console 上のストア登録作業は `docs/PLAY_RELEASE_CHECKLIST.md` に沿ってユーザー側で実施する。
