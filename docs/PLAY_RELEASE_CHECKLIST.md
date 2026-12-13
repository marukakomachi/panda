# Google Play 公開チェックリスト・技術監査レポート（PANDA）

ステップ4で実施した Google Play 公開に向けた技術対応・検証結果と、実際の公開時にユーザーが判断・実施する作業手順をまとめたガイドです。

---

## 1. 技術要件の監査サマリ（検証済み）

| 項目 | 現在の状態 | 確認内容・根拠 |
| --- | --- | --- |
| **対象 API レベル** | `compileSdk = 37` / `targetSdk = 37` / `minSdk = 24` | Android 17（API 37）対応。マージ済みリリース `AndroidManifest.xml` で `<uses-sdk android:minSdkVersion="24" android:targetSdkVersion="37" />` を確認済み。 |
| **16KB ページサイズ対応** | **準拠（ネイティブコードなし）** | `app-release.aab`（766 エントリ）および `app-release-unsigned.apk` に `.so` ライブラリが **0 件**。さらに 16KB ページサイズ版エミュレータ（`Pixel_10` / `android-37.2` `google_apis_playstore_ps16k`）上で R8 リリース APK を実動確認済み。 |
| **パーミッション・公開コンポーネント** | **危険な権限なし** | アプリ独自 `<uses-permission>` は **0 件**（`WAKE_LOCK` 等なし）。マージ済み Manifest に含まれるのは AndroidX 内部の `jp.maruka.komachi.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`（`protectionLevel="signature"`）のみ。`android:exported="true"` はランチャーの `.MainMenuActivity` のみ（他ライブラリレシーバー除く）。 |
| **アプリアイコン** | **Adaptive Icon＋512px PNG 完備** | `drawable-xhdpi/launcher_03.png` をベースに `mipmap-anydpi-v26/ic_launcher.xml` / `ic_launcher_round.xml`、`values/ic_launcher_background.xml`（`#F9F5E9`）、各密度の `ic_launcher_foreground.png` / `ic_launcher.png` / `ic_launcher_round.png`、およびストア掲載用 `docs/store/play_store_icon_512.png`（512×512 不透明 PNG）を作成し、Pixel ランチャー／設定画面で表示確認済み。 |
| **R8 最適化・リソース圧縮・AAB** | **有効・実動検証済み** | `app/build.gradle.kts` で `optimization { enable = true }` と `app/proguard-rules.pro` を有効化。`app-debug.apk`（`8,005,505` bytes）→ `app-release-unsigned.apk`（`3,543,867` bytes / **55.7% 削減**）、`app-release.aab`（`4,082,492` bytes）。未使用旧ランチャー画像も自動除去済み。 |
| **R8 × Java Serialization 互換** | **修正・E2E 検証済み** | 全 21 個の `Serializable` モデル／内部クラスへ未難読化時と一致する `serialVersionUID` を明示固定（`proguard-rules.pro` でも保持）。単体テスト 7 クラス **21 件** 全パス、さらに旧デバッグ版で保存した SQLite 対局データの R8 版 `Resume Game` 復元を実動確認済み。 |
| **リリース Lint チェック** | **エラー 0 件** | `:app:lintVitalRelease` で検出された `res/values/styles.xml` の `@+id/header` / `@+id/footer`（`[AaptCrash]`）を `@id/...`＋明示 `<item type="id" ... />` へ修正し、リリースビルド完全通過を確認。 |

---

## 2. 公開形態の選択（ユーザー判断項目）

Google Play に公開する際、以下の **どちらか一方** を決定してください。

### パターン A：当時の既存アプリを「上書き更新」する場合
- **必須条件**: 当時公開していた **オリジナル署名キー（`.jks` / `.keystore`）** が手元にあること（または Google Play App Signing でアップロード鍵のリセット申請が可能なアカウントであること）。
- **設定値**:
  - `app/build.gradle.kts` の `applicationId` は現行の `"jp.maruka.komachi"` をそのまま維持します。
  - 過去の公開版より大きくなるよう、`versionCode` を上げて（例：Play Console 上で最新が `7` なら `8` 以上）、`versionName` も任意で更新します。

### パターン B：別アプリとして「新規公開」する場合
- **前提**: 当時の署名キーを紛失している、または別アプリとして新しく登録したい場合。
- **設定変更**:
  - `app/build.gradle.kts` の `applicationId` を新しい一意の ID（例：`"jp.maruka.komachi.panda"` や独自ドメイン系 ID）へ変更します（`namespace` はコード整理のため `"jp.maruka.komachi"` のままでも構いません）。
  - 新しいアップロード用キーストアを作成し、Google Play App Signing を利用して公開します。

---

## 3. リリース署名（Keystore）と本番 AAB ビルド手順

`app/build.gradle.kts` は、プロジェクトルート（`C:\Users\maruk\AndroidStudioProjects\Panda\`）に **`keystore.properties`** が存在する場合のみ自動的に本番署名設定を読み込む構成になっています。`keystore.properties` および `*.jks` / `*.keystore` は `.gitignore` 済みのため、誤って Git へコミットされません。

### 3-1. 新しいアップロード鍵を作成する場合のコマンド例
（既存の `.jks` を使う場合はこの手順をスキップしてください）

```powershell
& "C:\Program Files\Android\Android Studio\jbr\bin\keytool.exe" -genkey -v `
  -keystore release-upload.jks `
  -keyalg RSA -keysize 2048 -validity 10000 `
  -alias panda-upload
```
※ 作成した `.jks` ファイルとパスワードは、プロジェクト外の安全な場所（パスワードマネージャー等）にも必ずバックアップしてください。

### 3-2. `keystore.properties` の作成
プロジェクトルートに `keystore.properties` を作成し、以下のように記述します（値はご自身の鍵に合わせて置き換えてください）。

```properties
storeFile=release-upload.jks
storePassword=YOUR_STORE_PASSWORD
keyAlias=panda-upload
keyPassword=YOUR_KEY_PASSWORD
```
※ パスに Windows のバックスラッシュを含める場合は `\\` または `/` を使用してください。

### 3-3. 署名済みリリース AAB の生成
Android Studio の **Build > Generate Signed App Bundle or APK...** を使用するか、ターミナルで以下を実行します。

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
.\gradlew.bat :app:testDebugUnitTest :app:bundleRelease --no-daemon
```
生成先：`app/build/outputs/bundle/release/app-release.aab`

---

## 4. Google Play Console 登録・申告ガイド

### 4-1. データセーフティ（Data Safety）の推奨申告内容
PANDA は完全オフライン動作であり、ネットワーク権限・広告 SDK・解析 SDK・クラッシュレポート SDK を一切含みません。
- **アプリはユーザーデータを収集または共有しますか？**: **「いいえ（No）」**
  - 登録したプレイヤー名・場所・スコア履歴はすべて端末内のローカル SQLite / SharedPreferences にのみ保存されます。
  - **補足（共有機能について）**: 試合画面の「Share」ボタンは OS 標準の暗黙的インテント（`Intent.ACTION_SEND` / `text/plain`）でユーザーが選んだ他アプリへテキストを渡すだけであり、アプリ開発者サーバーや第三者 SDK への自動送信は行いません。
  - **補足（バックアップ設定）**: `AndroidManifest.xml` は現在 `android:allowBackup="true"` となっています（Android 端末標準の Google ドライブバックアップ／機種変更移行を有効にするため）。

### 4-2. プライバシーポリシー
オフライン完結アプリであっても Play Console のストア登録でプライバシーポリシー URL の入力を求められる場合があります（GitHub Pages 等での簡易ホスティング推奨）。記載する主な内容：
- アプリは個人情報や利用状況を外部サーバーへ収集・送信・第三者共有しないこと。
- プレイヤー名や対局履歴はすべて利用者の端末ローカル領域（SQLite / 設定ストレージ）にのみ保存され、アプリ削除またはアプリ内操作で削除できること。
- 外部通信権限・広告・アクセス解析ツールを使用していないこと。

### 4-3. ストア掲載用グラフィック素材チェックリスト
- [x] **アプリアイコン（512×512 px / PNG）**: `docs/store/play_store_icon_512.png` に作成済み（不透明 RGB PNG、角丸／ドロップシャドウなし）。
- [ ] **フィーチャーグラフィック（1024×500 px / PNG または JPEG）**: ストア上部のバナー画像を用意する。
- [ ] **スマートフォン用スクリーンショット（2〜8枚 / 最小辺 320px 以上、最大辺 3840px 以下、16:9 または 9:16 推奨）**: 実機またはエミュレータでメインメニュー・種目選択・スコア入力画面（横画面・縦画面）を撮影して用意する。
- [ ] **アプリ説明文・コンテンツレーティング回答・対象ユーザー層の設定**: Play Console 上で入力する（ビリヤードスコア管理ユーティリティ／全年齢対象相当）。
