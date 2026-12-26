# My Widget
Galaxy S25向けウィジェットアプリ（STEP 1: 土台）。PCでも、スマホのブラウザだけでもビルドできます。

## STEP 2の更新
STEP 1版を入れている場合は、先にアンインストールしてください。バッテリー表示は ↻、アプリ起動時、約30分ごとに更新されます。

## PCでビルドする（Windows）
### Android Studioを使う場合
1. 最新の安定版 Android Studio をインストール
2. `my-widget.zip` を `C:\dev` など、日本語を含まない場所に展開
3. 「Open」で `my-widget\android` フォルダを開き、同期が終わるまで待つ
4. SDKの追加を求められたら許可する（Android SDK 36）
5. S25で「開発者向けオプション」→「USBデバッグ」をオンにしてUSB接続し、▶ Run

### コマンドで行う場合
JDK 17と Android SDK（platforms;android-36、build-tools;36.0.0）を用意し、
環境変数 `ANDROID_HOME` を設定してから `android` フォルダで実行します。

```
.\gradlew.bat testDebugUnitTest assembleDebug
```
Mac / Linuxは `./gradlew testDebugUnitTest assembleDebug`。
APKは `android/app/build/outputs/apk/debug/app-debug.apk` にできます。

## スマホだけでビルドする

## 1. GitHubへ配置
1. github.com で新しいリポジトリを作成（「Add a README」にチェック）
2. 「Add file」→「Upload files」で `my-widget.zip` をそのままアップロードしてコミット
3. リポジトリの「Code」→「Codespaces」→「Create codespace on main」
4. ターミナルに次を貼り付けて実行

```bash
unzip -o my-widget.zip && cp -r my-widget/. . && rm -rf my-widget my-widget.zip
git add -A && git commit -m "STEP 1" && git push
```
ワークフローの push が拒否された場合は、GitHubの「Add file」→「Create new file」で
`.github/workflows/android-build.yml` を作り、中身を貼り付けてください。
使い終えたCodespaceは削除してください（無料枠の節約）。

## 2. APKを取得
1. 「Actions」→「Android Build」の実行が緑のチェックになるまで待つ
2. その実行を開き、下部の「Artifacts」から `my-widget-debug-apk` をダウンロード（要ログイン）
3. 「マイファイル」でZIPを展開し、`app-debug.apk` をタップ
4. 「この提供元のアプリを許可」して、インストール

インストールがブロックされる場合は「設定」→「セキュリティおよびプライバシー」の
「自動ブロッカー」を一時的にオフにし、終わったらオンに戻してください。

## 3. ウィジェットを追加
アプリの「ホーム画面に追加」を押すか、ホーム画面を長押し →「ウィジェット」→「My Widget」。

## 失敗したとき
失敗した実行の赤いステップのログをコピーし、Claudeに貼り付けてください。

## 注意
debug APKの署名はビルドごとに変わる可能性があります。更新に失敗したら、
古いアプリをアンインストールしてから入れ直してください。
