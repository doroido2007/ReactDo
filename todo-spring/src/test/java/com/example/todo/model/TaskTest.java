package com.example.todo.model;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

class TaskTest {

	private final LocalDate today = LocalDate.of(2026, 12, 16);

	@Test
	void 期限の表示() {
		assertThat(task(today).dueLabel(today)).isEqualTo("今日まで");
		assertThat(task(LocalDate.of(2026, 12, 20)).dueLabel(today)).isEqualTo("12月20日(日)");
		assertThat(task(LocalDate.of(2026, 12, 1)).dueLabel(today)).isEqualTo("12月1日(火) 期限切れ");
		assertThat(task(LocalDate.of(2027, 1, 22)).dueLabel(today)).isEqualTo("2027年1月22日(金)");
		assertThat(task(null).dueLabel(today)).isEmpty();
	}

	@Test
	void 期限の色分けと期限切れ() {
		Task over = task(LocalDate.of(2026, 12, 1));
		assertThat(over.dueClass(today)).isEqualTo("over");
		assertThat(over.isOverdue(today)).isTrue();
		assertThat(task(today).dueClass(today)).isEqualTo("today");
		over.toggleDone();
		assertThat(over.dueClass(today)).isEmpty();
		assertThat(over.isOverdue(today)).isFalse();
	}

	@Test
	void 絞り込み() {
		Task open = task(null);
		Task dueToday = task(today);
		Task done = task(LocalDate.of(2026, 12, 1));
		done.toggleDone();
		assertThat(TaskFilter.OPEN.matches(open, today)).isTrue();
		assertThat(TaskFilter.OPEN.matches(done, today)).isFalse();
		assertThat(TaskFilter.TODAY.matches(dueToday, today)).isTrue();
		assertThat(TaskFilter.TODAY.matches(open, today)).isFalse();
		assertThat(TaskFilter.TODAY.matches(done, today)).isFalse();
		assertThat(TaskFilter.DONE.matches(done, today)).isTrue();
		assertThat(TaskFilter.from("done")).isEqualTo(TaskFilter.DONE);
		assertThat(TaskFilter.from("unknown")).isEqualTo(TaskFilter.OPEN);
	}

	@Test
	void 検索は大文字小文字を区別しない() {
		Task task = new Task("Unityの教材", null, Priority.MID, "勉強", "C#");
		assertThat(task.contains("unity")).isTrue();
		assertThat(task.contains("勉強")).isTrue();
		assertThat(task.contains("c#")).isTrue();
		assertThat(task.contains("React")).isFalse();
	}

	private Task task(LocalDate due) {
		return new Task("テスト", due, Priority.MID, null, null);
	}
}
