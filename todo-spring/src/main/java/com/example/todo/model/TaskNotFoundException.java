package com.example.todo.model;

/** 指定されたタスクがないとき */
public class TaskNotFoundException extends RuntimeException {

	public TaskNotFoundException(Long id) {
		super("タスクが見つかりません: " + id);
	}
}
