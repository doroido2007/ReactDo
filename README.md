# todoリスト

同じtodoリストを、2つの方法で作っています。

| 場所 | 使っている技術 | 画面の作り方 |
|---|---|---|
| このフォルダ（React版） | React + Vite、Express、SQLite | ブラウザのJavaScriptが画面を作る |
| [`todo-spring/`](todo-spring/) | Spring Boot + Thymeleaf（Java）、H2 | サーバーがHTMLを作って送る |

Spring Boot版の使い方は [todo-spring/README.md](todo-spring/README.md) を見てください。ここから下は React版の説明です。

## React版

タスクは SQLite のデータベース（`data/todo.db`）に保存されます。

### 使い方

Node.js 24 以上が必要です。Windows では `start.bat` をダブルクリックしても起動できます。

```sh
npm install   # 最初の1回だけ
npm run dev   # 起動して http://localhost:5173 を開く
```

- `npm run build`: 公開用ファイルを `dist` に作成
- `npm run lint`: コードのチェック

### 構成

- `src/App.jsx`: 画面全体とタスクの管理
- `src/components/`: 入力フォーム（TaskForm）とタスク1件（TaskItem）
- `src/lib/`: APIの呼び出し（api.js）と、日付・並び順・絞り込み（tasks.js）
- `server/`: タスクを読み書きするAPI（api.js）と、データベースの操作（database.js）

### データのバックアップ

アプリを止めてから `data/todo.db` をコピーします。戻すときは同じ場所に置きます。`data` フォルダは Git に含まれません。
