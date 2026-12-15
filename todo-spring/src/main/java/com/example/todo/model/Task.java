package com.example.todo.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/** タスク1件。データベースの tasks 表の1行に対応する */
@Entity
@Table(name = "tasks")
public class Task {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 200)
	private String title;

	/** 期限。なければ null */
	private LocalDate due;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 10)
	private Priority priority;

	@Column(nullable = false, length = 30)
	private String category;

	@Column(nullable = false, length = 2000)
	private String note;

	@Column(nullable = false)
	private boolean done;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	/** データベースから読み込むときに使う */
	protected Task() {
	}

	public Task(String title, LocalDate due, Priority priority, String category, String note) {
		update(title, due, priority, category, note);
		this.createdAt = LocalDateTime.now();
	}

	public void update(String title, LocalDate due, Priority priority, String category, String note) {
		this.title = title;
		this.due = due;
		this.priority = priority;
		this.category = category == null ? "" : category;
		this.note = note == null ? "" : note;
	}

	public void toggleDone() {
		done = !done;
	}

	/** 期限切れかどうか（完了したものは含めない） */
	public boolean isOverdue(LocalDate today) {
		return !done && due != null && due.isBefore(today);
	}

	/** 題名・メモ・分類のどれかに、検索の言葉が入っているか */
	public boolean contains(String word) {
		String text = (title + "\n" + note + "\n" + category).toLowerCase(Locale.ROOT);
		return text.contains(word.toLowerCase(Locale.ROOT));
	}

	/** 期限の表示。例：「今日まで」「12月20日(日)」「12月1日(火) 期限切れ」 */
	public String dueLabel(LocalDate today) {
		if (due == null) {
			return "";
		}
		if (due.equals(today)) {
			return "今日まで";
		}
		String week = String.valueOf("月火水木金土日".charAt(due.getDayOfWeek().getValue() - 1));
		String year = due.getYear() == today.getYear() ? "" : due.getYear() + "年";
		String over = due.isBefore(today) ? " 期限切れ" : "";
		return year + due.getMonthValue() + "月" + due.getDayOfMonth() + "日(" + week + ")" + over;
	}

	/** 期限の色分けに使うCSSのクラス名 */
	public String dueClass(LocalDate today) {
		if (done || due == null) {
			return "";
		}
		if (due.isBefore(today)) {
			return "over";
		}
		return due.equals(today) ? "today" : "";
	}

	public Long getId() {
		return id;
	}

	public String getTitle() {
		return title;
	}

	public LocalDate getDue() {
		return due;
	}

	public Priority getPriority() {
		return priority;
	}

	public String getCategory() {
		return category;
	}

	public String getNote() {
		return note;
	}

	public boolean isDone() {
		return done;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}
}
