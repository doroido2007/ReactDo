package com.example.todo.model;

import java.time.LocalDate;
import java.util.Locale;

/** 一覧の絞り込み。ここに1つ足すと、画面のボタンも自動で増える */
public enum TaskFilter {
	OPEN("未完了", "未完了のタスクはありません。"),
	TODAY("今日まで", "今日までのタスクはありません。"),
	DONE("完了", "完了したタスクはまだありません。"),
	ALL("すべて", "タスクはまだありません。上の欄から追加できます。");

	private final String label;
	private final String emptyMessage;

	TaskFilter(String label, String emptyMessage) {
		this.label = label;
		this.emptyMessage = emptyMessage;
	}

	/** このタスクが、この絞り込みに合うかどうか */
	public boolean matches(Task task, LocalDate today) {
		return switch (this) {
			case OPEN -> !task.isDone();
			case TODAY -> !task.isDone() && task.getDue() != null && !task.getDue().isAfter(today);
			case DONE -> task.isDone();
			case ALL -> true;
		};
	}

	/** URLで使う名前（例：?filter=open） */
	public String getKey() {
		return name().toLowerCase(Locale.ROOT);
	}

	/** URLの名前から探す。見つからなければ「未完了」 */
	public static TaskFilter from(String key) {
		for (TaskFilter filter : values()) {
			if (filter.getKey().equals(key)) {
				return filter;
			}
		}
		return OPEN;
	}

	public String getLabel() {
		return label;
	}

	public String getEmptyMessage() {
		return emptyMessage;
	}
}
