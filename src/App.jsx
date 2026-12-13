import { useEffect, useState } from 'react'
import TaskForm from './components/TaskForm.jsx'
import TaskItem from './components/TaskItem.jsx'
import { STORAGE_KEY, loadTasks, parseTasks } from './lib/storage.js'
import { FILTERS, compareTasks, toDateText } from './lib/tasks.js'

export default function App() {
  const [tasks, setTasks] = useState(loadTasks);
  const [filter, setFilter] = useState("open");
  const [query, setQuery] = useState("");
  const [editingId, setEditingId] = useState(null);
  const [deleted, setDeleted] = useState(null);
  const [saveFailed, setSaveFailed] = useState(false);
  const [today, setToday] = useState(() => toDateText(new Date()));

  // タスクが変わるたびに自動保存
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(tasks));
      // 保存できたかどうかは、実際に保存してみないと分からないため
      // oxlint-disable-next-line react/set-state-in-effect
      setSaveFailed(false);
    } catch {
      setSaveFailed(true);
    }
  }, [tasks]);

  // 別のタブで変更されたら、こちらにも反映
  useEffect(() => {
    const onStorage = (e) => {
      if (e.key !== STORAGE_KEY) return;
      try { setTasks(parseTasks(e.newValue)); } catch { /* 読めない内容は無視 */ }
    };
    window.addEventListener("storage", onStorage);
    return () => window.removeEventListener("storage", onStorage);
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

  const update = (id, changes) => setTasks((list) => list.map((t) => (t.id === id ? { ...t, ...changes } : t)));

  function add(values) {
    const id = `t${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    setTasks((list) => [...list, { ...values, id, done: false, createdAt: Date.now() }]);
    // 追加したタスクが必ず見えるようにする
    setQuery("");
    if (filter !== "all") setFilter("open");
  }

  function remove(task) {
    setTasks((list) => list.filter((t) => t.id !== task.id));
    setDeleted(task);
  }

  function undo() {
    setTasks((list) => [...list, deleted]);
    setDeleted(null);
  }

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

      {saveFailed && <p className="alert" role="alert">保存できませんでした。このまま閉じると変更が失われます。ブラウザの設定で保存が許可されているか確認してください。</p>}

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
                      onSubmit={({ title, due, priority, category, note }) => {
                        update(task.id, { title, due, priority, category, note });
                        setEditingId(null);
                      }}
                      onCancel={() => setEditingId(null)} />
                  : <TaskItem task={task} today={today}
                      onToggle={() => update(task.id, { done: !task.done })}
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
