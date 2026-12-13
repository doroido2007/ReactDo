import { mkdirSync } from 'node:fs'
import path from 'node:path'
import { DatabaseSync } from 'node:sqlite'

// データベースを開き、タスクを読み書きする関数をまとめて返す
export function openDatabase(file) {
  mkdirSync(path.dirname(file), { recursive: true });
  const db = new DatabaseSync(file);

  db.exec(`
    CREATE TABLE IF NOT EXISTS tasks (
      id         TEXT PRIMARY KEY,
      title      TEXT NOT NULL,
      due        TEXT NOT NULL DEFAULT '',     -- 期限 "2026-01-31"。なければ空
      priority   TEXT NOT NULL DEFAULT 'mid',  -- high / mid / low
      category   TEXT NOT NULL DEFAULT '',
      note       TEXT NOT NULL DEFAULT '',
      done       INTEGER NOT NULL DEFAULT 0,   -- 0: 未完了 / 1: 完了
      created_at INTEGER NOT NULL
    )
  `);

  const selectAll = db.prepare('SELECT * FROM tasks ORDER BY created_at');
  // 同じidがすでにあれば何もしない（二重登録を防ぐ）
  const insert = db.prepare(`
    INSERT INTO tasks (id, title, due, priority, category, note, done, created_at)
    VALUES (:id, :title, :due, :priority, :category, :note, :done, :createdAt)
    ON CONFLICT (id) DO NOTHING
  `);
  const update = db.prepare(`
    UPDATE tasks
    SET title = :title, due = :due, priority = :priority, category = :category, note = :note, done = :done
    WHERE id = :id
  `);
  const remove = db.prepare('DELETE FROM tasks WHERE id = ?');

  return {
    list: () => selectAll.all().map(({ created_at, done, ...row }) => ({ ...row, done: done === 1, createdAt: created_at })),
    add: (task) => { insert.run({ ...task, done: task.done ? 1 : 0 }); },
    // 対象のタスクがなければ false を返す
    update: ({ createdAt: _createdAt, ...task }) => update.run({ ...task, done: task.done ? 1 : 0 }).changes > 0,
    remove: (id) => { remove.run(id); },
  };
}
