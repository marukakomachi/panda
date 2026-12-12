# PANDA (Android)

ビリヤードのスコア管理アプリ「**PANDA**」（`jp.maruka.komachi` / v1.33）の Android プロジェクトです。  
約10年以上前の Eclipse ADT プロジェクト（`panda.zip`）を最新の Gradle / Android Studio 構成へ移植し、段階的にメンテナンス・現代化しています。

## プロジェクト構成
- `app/src/main/java/jp/maruka/komachi/`: アプリ本体（Java 62ファイル）
- `app/src/main/res/`: レイアウト（51ファイル）、画像・テーマ、効果音（13ファイル）
- `docs/MIGRATION_PLAN.md`: [設計・移行記録および今後の復活ロードマップ](docs/MIGRATION_PLAN.md)

## ビルド方法
Android Studio で本ディレクトリ（`Panda`）を開いて実行するか、以下のコマンドでデバッグ APK をビルドできます。

```powershell
$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'
.\gradlew.bat :app:assembleDebug
```

詳しい設計判断やステップ2以降のタスクについては [`docs/MIGRATION_PLAN.md`](docs/MIGRATION_PLAN.md) を参照してください。
