# todoリスト（Spring Boot版）

Spring Boot と Thymeleaf で作った todoリストです。同じアプリを React で作った版（[リポジトリのトップ](../)）と比べられます。

## 使い方

Java 17 以上が必要です。

| ファイル | すること |
|---|---|
| `start.bat` | 起動して、ブラウザで http://localhost:8080 を開く。アプリは画面を出さずに裏で動く |
| `stop.bat` | 止める |

- ソースを変えてから `start.bat` を実行すると、自動で作り直してから起動します。すでに起動していれば、止めてから起動し直します。
- 初回だけ、必要なライブラリのダウンロードに数分かかります。
- アプリのログは `.runtime/app.log` に出ます。うまく動かないときは、ここを見てください。
- 処理の中身は `scripts/` の PowerShell にあります（`start.ps1`、`stop.ps1`、共通の `common.ps1`）。

コマンドで動かす場合は、次のとおりです。

```powershell
.\mvnw.cmd spring-boot:run   # 起動
.\mvnw.cmd test              # 自動テスト
```

## MVCの分け方

| 役割 | 担当すること | ファイル |
|---|---|---|
| Model | タスクのデータと、それを扱うルール | `src/main/java/com/example/todo/model/` |
| View | 見た目（HTML） | `src/main/resources/templates/` |
| Controller | 画面からの操作を受け取り、ModelとViewをつなぐ | `src/main/java/com/example/todo/controller/` |

### Model（`model/`）

- `Task.java`: タスク1件。データベースの表の1行に対応する
- `TaskService.java`: 追加・変更・削除・絞り込み・並び替えなどの処理
- `TaskRepository.java`: データベースの読み書き
- `Priority.java`, `TaskFilter.java`: 優先度と絞り込みの種類

### Controller（`controller/`）

- `TaskController.java`: URLと処理の対応
- `TaskForm.java`: 入力フォームの内容と、入力チェックの決まり

| メソッドとURL | 処理 |
|---|---|
| `GET /tasks` | 一覧（`?filter=` で絞り込み、`?q=` で検索、`?edit=` で編集） |
| `POST /tasks` | 追加 |
| `POST /tasks/{id}` | 変更 |
| `POST /tasks/{id}/toggle` | 完了・未完了の切り替え |
| `POST /tasks/{id}/delete` | 削除 |

### View（`templates/`）

- `tasks.html`: 一覧の画面
- `task-form.html`: 追加と編集で共通の入力欄
- `not-found.html`, `error.html`: エラーの画面

## データ

タスクは `data/todo.mv.db`（H2データベース）に保存されます。バックアップは、アプリを止めてからこのファイルをコピーします。`data` フォルダは Git に含まれません。

このPCの中からだけ使えるようにしてあり、ほかのWebサイトからの送信も `config/LocalOnlyFilter.java` で断ります。ログイン機能はないので、インターネットには公開しないでください。
