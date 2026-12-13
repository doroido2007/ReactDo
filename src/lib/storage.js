export const STORAGE_KEY = "todo-app.tasks";

export function parseTasks(text) {
  const data = JSON.parse(text || "[]");
  if (!Array.isArray(data)) throw new Error("保存データの形式が違います");
  return data;
}

export function loadTasks() {
  const text = localStorage.getItem(STORAGE_KEY);
  try {
    return parseTasks(text);
  } catch {
    // 壊れたデータは上書きで失わないよう、別の名前で残しておく
    localStorage.setItem(STORAGE_KEY + ".broken", text);
    return [];
  }
}
