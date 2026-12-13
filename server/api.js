import express from 'express'
import { openDatabase } from './database.js'

// 画面から届いた内容を確認し、必要な項目だけを取り出す。おかしければ null
function readTask(id, body) {
  const { title, due, priority, category, note, done, createdAt } = body ?? {};
  const ok =
    typeof id === 'string' && id !== '' && id.length <= 100 &&
    typeof title === 'string' && title.trim() !== '' && title.length <= 200 &&
    typeof due === 'string' && /^(\d{4}-\d{2}-\d{2})?$/.test(due) &&
    ['high', 'mid', 'low'].includes(priority) &&
    typeof category === 'string' && category.length <= 30 &&
    typeof note === 'string' &&
    typeof done === 'boolean' &&
    Number.isSafeInteger(createdAt);
  return ok ? { id, title, due, priority, category, note, done, createdAt } : null;
}

// GET    /api/tasks      一覧
// POST   /api/tasks      追加
// PUT    /api/tasks/:id  変更
// DELETE /api/tasks/:id  削除
export function createApi(databaseFile) {
  const tasks = openDatabase(databaseFile);
  const api = express();
  api.use(express.json({ limit: '1mb' }));

  api.get('/tasks', (req, res) => {
    res.set('Cache-Control', 'no-store').json(tasks.list());
  });

  api.post('/tasks', (req, res) => {
    const task = readTask(req.body?.id, req.body);
    if (!task) return res.status(400).json({ error: 'タスクの内容が正しくありません' });
    tasks.add(task);
    res.status(201).json(task);
  });

  api.put('/tasks/:id', (req, res) => {
    const task = readTask(req.params.id, req.body);
    if (!task) return res.status(400).json({ error: 'タスクの内容が正しくありません' });
    if (!tasks.update(task)) return res.status(404).json({ error: 'タスクが見つかりません' });
    res.json(task);
  });

  api.delete('/tasks/:id', (req, res) => {
    tasks.remove(req.params.id);
    res.status(204).end();
  });

  api.use((req, res) => {
    res.status(404).json({ error: 'このURLはありません' });
  });

  // Expressは引数が4つの関数をエラー処理とみなす
  api.use((err, req, res, _next) => {
    const status = err.status ?? 500;
    if (status >= 500) console.error(err);
    res.status(status).json({ error: status >= 500 ? 'サーバーでエラーが起きました' : 'リクエストが正しくありません' });
  });

  return api;
}
