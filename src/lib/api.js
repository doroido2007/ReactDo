// サーバーのAPIを呼び出して、データベースのタスクを読み書きする
async function request(method, path, body) {
  const res = await fetch(`/api${path}`, {
    method,
    headers: body && { 'Content-Type': 'application/json' },
    body: body && JSON.stringify(body),
  });
  if (!res.ok) throw new Error(`${method} ${path}: ${res.status}`);
  return res.status === 204 ? null : res.json();
}

export const fetchTasks = () => request('GET', '/tasks');
export const createTask = (task) => request('POST', '/tasks', task);
export const updateTask = (task) => request('PUT', `/tasks/${encodeURIComponent(task.id)}`, task);
export const deleteTask = (id) => request('DELETE', `/tasks/${encodeURIComponent(id)}`);

// データベースを使う前にブラウザへ保存していたタスクを、一度だけ移す
const OLD_KEY = 'todo-app.tasks';

export async function importOldTasks() {
  const text = localStorage.getItem(OLD_KEY);
  if (!text) return;
  for (const task of JSON.parse(text)) await createTask(task);
  // 念のため、元のデータは別の名前で残しておく
  if (text !== '[]') localStorage.setItem(`${OLD_KEY}.imported`, text);
  localStorage.removeItem(OLD_KEY);
}
