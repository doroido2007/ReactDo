import { PRIORITIES, dueLabel } from '../lib/tasks.js'

export default function TaskItem({ task, today, onToggle, onEdit, onDelete }) {
  const dueClass = task.done ? "" : task.due < today ? "over" : task.due === today ? "today" : "";
  return (
    <div className={"task" + (task.done ? " done" : "")}>
      <input type="checkbox" id={task.id} checked={task.done} onChange={onToggle} />
      <div className="body">
        <label className="title" htmlFor={task.id}>{task.title}</label>
        {task.note && <p className="note">{task.note}</p>}
        <div className="meta">
          {task.due && <span className={dueClass}>{dueLabel(task.due, today)}</span>}
          {task.priority !== "mid" && <span className={task.done ? "" : task.priority}>優先度 {PRIORITIES[task.priority]}</span>}
          {task.category && <span>{task.category}</span>}
        </div>
      </div>
      <div className="actions">
        <button className="text" onClick={onEdit} aria-label={`${task.title}を編集`}>編集</button>
        <button className="text" onClick={onDelete} aria-label={`${task.title}を削除`}>削除</button>
      </div>
    </div>
  );
}
