# My Widget
Galaxy S25向けウィジェットアプリ（STEP 1: 土台）。スマホのブラウザだけで操作できます。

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
