package com.example.todo.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.example.todo.model.Priority;
import com.example.todo.model.Task;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** 追加・編集フォームの入力内容。決まりに合わない入力は、画面にメッセージを出して止める */
public class TaskForm {

	@NotBlank(message = "やることを入力してください")
	@Size(max = 200, message = "やることは200文字以内で入力してください")
	private String title;

	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	private LocalDate due;

	@NotNull(message = "優先度を選んでください")
	private Priority priority = Priority.MID;

	@Size(max = 30, message = "分類は30文字以内で入力してください")
	private String category;

	@Size(max = 2000, message = "メモは2000文字以内で入力してください")
	private String note;

	/** 編集を始めるときに、今の内容をフォームに入れる */
	public static TaskForm from(Task task) {
		TaskForm form = new TaskForm();
		form.title = task.getTitle();
		form.due = task.getDue();
		form.priority = task.getPriority();
		form.category = task.getCategory();
		form.note = task.getNote();
		return form;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public LocalDate getDue() {
		return due;
	}

	public void setDue(LocalDate due) {
		this.due = due;
	}

	public Priority getPriority() {
		return priority;
	}

	public void setPriority(Priority priority) {
		this.priority = priority;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getNote() {
		return note;
	}

	public void setNote(String note) {
		this.note = note;
	}
}
