export const PRIORITIES = { high: "高", mid: "中", low: "低" };
const PRIORITY_ORDER = { high: 0, mid: 1, low: 2 };

// 日本時間など、使っているPCの日付で "2026-01-31" の形にする
export function toDateText(date) {
  const pad = (n) => String(n).padStart(2, "0");
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}`;
}

export function dueLabel(due, today) {
  if (due === today) return "今日まで";
  const [y, m, d] = due.split("-").map(Number);
  const week = "日月火水木金土"[new Date(y, m - 1, d).getDay()];
  const year = y === Number(today.slice(0, 4)) ? "" : `${y}年`;
  return `${year}${m}月${d}日(${week})${due < today ? " 期限切れ" : ""}`;
}

// 未完了が先。その中は期限が近い順、同じなら優先度の高い順
export function compareTasks(a, b) {
  if (a.done !== b.done) return a.done ? 1 : -1;
  if (a.due !== b.due) return (a.due || "9999-99-99") < (b.due || "9999-99-99") ? -1 : 1;
  return PRIORITY_ORDER[a.priority] - PRIORITY_ORDER[b.priority] || a.createdAt - b.createdAt;
}

export const FILTERS = {
  open:  { label: "未完了",   match: (t) => !t.done, empty: "未完了のタスクはありません。" },
  today: { label: "今日まで", match: (t, today) => !t.done && t.due && t.due <= today, empty: "今日までのタスクはありません。" },
  done:  { label: "完了",     match: (t) => t.done, empty: "完了したタスクはまだありません。" },
  all:   { label: "すべて",   match: () => true, empty: "タスクはまだありません。上の欄から追加できます。" },
};
