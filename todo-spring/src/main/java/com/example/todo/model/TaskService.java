package com.example.todo.model;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** タスクに関する処理（ビジネスロジック）をまとめる */
@Service
@Transactional
public class TaskService {

	/** 未完了が先。その中は期限が近い順（期限なしは最後）、同じなら優先度の高い順 */
	private static final Comparator<Task> ORDER = Comparator.comparing(Task::isDone)
			.thenComparing(Task::getDue, Comparator.nullsLast(Comparator.naturalOrder()))
			.thenComparing(Task::getPriority)
			.thenComparing(Task::getCreatedAt);

	private final TaskRepository repository;

	public TaskService(TaskRepository repository) {
		this.repository = repository;
	}

	/** 絞り込みと検索をして、並べ替えた一覧を返す */
	@Transactional(readOnly = true)
	public List<Task> search(TaskFilter filter, String word, LocalDate today) {
		return repository.findAll().stream()
				.filter(task -> filter.matches(task, today))
				.filter(task -> task.contains(word))
				.sorted(ORDER)
				.toList();
	}

	/** 絞り込みごとの件数 */
	@Transactional(readOnly = true)
	public Map<TaskFilter, Long> countByFilter(LocalDate today) {
		List<Task> all = repository.findAll();
		Map<TaskFilter, Long> counts = new EnumMap<>(TaskFilter.class);
		for (TaskFilter filter : TaskFilter.values()) {
			counts.put(filter, all.stream().filter(task -> filter.matches(task, today)).count());
		}
		return counts;
	}

	@Transactional(readOnly = true)
	public long countOverdue(LocalDate today) {
		return repository.findAll().stream().filter(task -> task.isOverdue(today)).count();
	}

	/** 入力候補に出す分類の一覧 */
	@Transactional(readOnly = true)
	public List<String> categories() {
		return repository.findAll().stream()
				.map(Task::getCategory)
				.filter(category -> !category.isEmpty())
				.distinct()
				.sorted()
				.toList();
	}

	@Transactional(readOnly = true)
	public Task find(Long id) {
		return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
	}

	public Task create(String title, LocalDate due, Priority priority, String category, String note) {
		return repository.save(new Task(title, due, priority, category, note));
	}

	// find で取り出したタスクを変えると、処理の終わりにデータベースへ自動で反映される
	public void update(Long id, String title, LocalDate due, Priority priority, String category, String note) {
		find(id).update(title, due, priority, category, note);
	}

	public void toggleDone(Long id) {
		find(id).toggleDone();
	}

	/** 削除して、消したタスクを返す（メッセージに題名を出すため） */
	public Task delete(Long id) {
		Task task = find(id);
		repository.delete(task);
		return task;
	}
}
