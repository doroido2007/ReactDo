import { useRef, useState } from 'react'
import { PRIORITIES } from '../lib/tasks.js'

const BLANK = { title: "", due: "", priority: "mid", category: "", note: "" };

export default function TaskForm({ initial = BLANK, submitLabel, onSubmit, onCancel }) {
  const [values, setValues] = useState(initial);
  const saving = useRef(false); // 保存中かどうか（連打による二重登録を防ぐ）
  const set = (key) => (e) => setValues({ ...values, [key]: e.target.value });

  async function submit(e) {
    e.preventDefault();
    const title = values.title.trim();
    if (!title || saving.current) return;
    saving.current = true;
    const ok = await onSubmit({ ...values, title, category: values.category.trim(), note: values.note.trim() });
    saving.current = false;
    // 保存に失敗したときは、入力した内容を残す
    if (ok && !onCancel) setValues(BLANK);
  }

  return (
    <form className="form" onSubmit={submit}>
      <label>やること
        <input type="text" value={values.title} onChange={set("title")} maxLength="200"
          placeholder="例：A社に見積書を送る" autoFocus />
      </label>
      <div className="row">
        <label>分類
          <input type="text" value={values.category} onChange={set("category")} list="categories" maxLength="30" placeholder="例：営業" />
        </label>
        <label>期限
          <input type="date" value={values.due} onChange={set("due")} max="9999-12-31" />
        </label>
        <label>優先度
          <select value={values.priority} onChange={set("priority")}>
            {Object.entries(PRIORITIES).map(([key, label]) => <option key={key} value={key}>{label}</option>)}
          </select>
        </label>
      </div>
      <label>メモ
        <textarea rows="1" value={values.note} onChange={set("note")} />
      </label>
      <div className="buttons">
        {onCancel && <button type="button" className="plain" onClick={onCancel}>キャンセル</button>}
        <button className="primary" disabled={!values.title.trim()}>{submitLabel}</button>
      </div>
    </form>
  );
}
