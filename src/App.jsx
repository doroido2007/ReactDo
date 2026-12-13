import { useEffect, useState } from 'react'
import TaskForm from './components/TaskForm.jsx'
import TaskItem from './components/TaskItem.jsx'
import { createTask, deleteTask, fetchTasks, importOldTasks, updateTask } from './lib/api.js'
import { FILTERS, compareTasks, toDateText } from './lib/tasks.js'

export default function App() {
  const [tasks, setTasks] = useState(null); // null は読み込み中
  const [filter, setFilter] = useState("open");
  const [query, setQuery] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [deleted, setDeleted] = useState(null);
  const [error, setError] = useState("");
  const [today, setToday] = useState(() => toDateText(new Date()));

  // 開いたときと、ほかの画面から戻ってきたときに、データベースから読み込む
  useEffect(() => {
    async function load() {
      try {
        setTasks(await fetchTasks());
        setError("");
      } catch {
        setError("タスクを読み込めませんでした。start.bat の黒い画面が開いているか確認してください。");
      }
    }
    async function start() {
      let importFailed = false;
      try { await importOldTasks(); } catch { importFailed = true; }
      await load();
      if (importFailed) setError("ブラウザに保存していた以前のタスクを移せませんでした。元のデータは残っています。ページを再読み込みすると、もう一度試します。");
    }
    start();
    window.addEventListener("focus", load);
    return () => window.removeEventListener("focus", load);
  }, []);

  // 開いたまま日付が変わっても「今日」を正しく保つ
  useEffect(() => {
    const timer = setInterval(() => setToday(toDateText(new Date())), 60000);
    return () => clearInterval(timer);
  }, []);

  // 「元に戻す」は8秒で消える
  useEffect(() => {
    if (!deleted) return;
    const timer = setTimeout(() => setDeleted(null), 8000);
    return () => clearTimeout(timer);
  }, [deleted]);

  // データベースを変更してから、最新の一覧を読み直す。成功したら true を返す
  async function save(action) {
    try {
      await action();
      setTasks(await fetchTasks());
      setError("");
      return true;
    } catch {
      setError("保存できませんでした。start.bat の黒い画面が開いているか確認して、もう一度試してください。");
      return false;
    }
  }

  async function add(values) {
    const task = { ...values, id: crypto.randomUUID(), done: false, createdAt: Date.now() };
    const ok = await save(() => createTask(task));
    if (ok) {
      // 追加したタスクが必ず見えるようにする
      setQuery("");
      if (filter !== "all") setFilter("open");
    }
    return ok;
  }

  async function edit(task, values) {
    const ok = await save(() => updateTask({ ...task, ...values }));
    if (ok) setEditingId(null);
    return ok;
  }

  async function remove(task) {
    if (await save(() => deleteTask(task.id))) setDeleted(task);
  }

  async function undo() {
    if (await save(() => createTask(deleted))) setDeleted(null);
  }

  if (!tasks) return <main><p className={error ? "alert" : "empty"} role="status">{error || "読み込み中です。"}</p></main>;

  const word = query.trim().toLowerCase();
  const visible = tasks
    .filter((t) => FILTERS[filter].match(t, today))
    .filter((t) => [t.title, t.note, t.category].join("\n").toLowerCase().includes(word))
    .sort(compareTasks);
  const overdue = tasks.filter((t) => !t.done && t.due && t.due < today).length;
  const categories = [...new Set(tasks.map((t) => t.category).filter(Boolean))];

  return (
    <main>
      <header>
        <h1>todoリスト</h1>
        <p className="summary">
          残り{tasks.filter((t) => !t.done).length}件
          {overdue > 0 && <>、<strong>期限切れ{overdue}件</strong></>}
        </p>
      </header>

      {error && <p className="alert" role="alert">{error}</p>}

      <TaskForm submitLabel="追加" onSubmit={add} />
      <datalist id="categories">{categories.map((c) => <option key={c} value={c} />)}</datalist>

      <div className="tools">
        <div className="tabs">
          {Object.entries(FILTERS).map(([key, f]) => (
            <button key={key} aria-pressed={filter === key} onClick={() => setFilter(key)}>
              {f.label} {tasks.filter((t) => f.match(t, today)).length}
            </button>
          ))}
        </div>
        <input type="search" value={query} onChange={(e) => setQuery(e.target.value)} placeholder="検索" aria-label="タスクを検索" />
      </div>

      {visible.length === 0
        ? <p className="empty">{word ? `「${query.trim()}」に合うタスクはありません。` : FILTERS[filter].empty}</p>
        : <ul>
            {visible.map((task) => (
              <li key={task.id}>
                {editingId === task.id
                  ? <TaskForm initial={task} submitLabel="保存"
                      onSubmit={(values) => edit(task, values)}
                      onCancel={() => setEditingId(null)} />
                  : <TaskItem task={task} today={today}
                      onToggle={() => save(() => updateTask({ ...task, done: !task.done }))}
                      onEdit={() => setEditingId(task.id)}
                      onDelete={() => remove(task)} />}
              </li>
            ))}
          </ul>}

      {deleted && (
        <div className="toast" role="status">
          <span>「{deleted.title}」を削除しました</span>
          <button onClick={undo}>元に戻す</button>
        </div>
      )}
    </main>
  );
}
