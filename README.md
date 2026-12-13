# todoリスト

React + Vite で作ったtodoリストです。タスクはブラウザの localStorage に保存されます。

## 使い方

Node.js が必要です。

```sh
npm install   # 最初の1回だけ
npm run dev   # 起動して http://localhost:5173 を開く
```

- `npm run build`: 公開用ファイルを `dist` に作成
- `npm run lint`: コードのチェック

## 構成

- `src/App.jsx`: 画面全体とタスクの管理
- `src/components/`: 入力フォーム（TaskForm）とタスク1件（TaskItem）
- `src/lib/`: 保存（storage.js）と、日付・並び順・絞り込み（tasks.js）
