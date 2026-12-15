package com.example.todo.controller;

import java.time.LocalDate;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import com.example.todo.model.Priority;
import com.example.todo.model.Task;
import com.example.todo.model.TaskFilter;
import com.example.todo.model.TaskNotFoundException;
import com.example.todo.model.TaskService;

/**
 * 画面からの操作を受け付ける。
 * 処理は TaskService（Model）に任せ、結果を templates/tasks.html（View）に渡す。
 */
@Controller
public class TaskController {

	private final TaskService service;

	public TaskController(TaskService service) {
		this.service = service;
	}

	/** フォームの入力の前後の空白を取り除き、空欄は null として扱う */
	@InitBinder({ "newTask", "editTask" })
	void trimInput(WebDataBinder binder) {
		binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
	}

	@GetMapping("/")
	String home() {
		return "redirect:/tasks";
	}

	/** 一覧。edit を付けると、そのタスクを編集する形で表示する */
	@GetMapping("/tasks")
	String list(@RequestParam(defaultValue = "open") String filter, @RequestParam(defaultValue = "") String q,
			@RequestParam(required = false) Long edit, Model model) {
		model.addAttribute("newTask", new TaskForm());
		if (edit != null) {
			model.addAttribute("editTask", TaskForm.from(service.find(edit)));
		}
		return showList(model, filter, q, edit);
	}

	@PostMapping("/tasks")
	String create(@Validated @ModelAttribute("newTask") TaskForm form, BindingResult result,
			@RequestParam(defaultValue = "open") String filter, Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			return showList(model, filter, "", null);
		}
		Task task = service.create(form.getTitle(), form.getDue(), form.getPriority(), form.getCategory(), form.getNote());
		redirect.addFlashAttribute("message", "追加しました");
		// 追加したタスクが必ず見えるようにする
		return redirectToList(filter.equals("all") ? "all" : "open", "", task.getId());
	}

	@PostMapping("/tasks/{id}")
	String update(@PathVariable Long id, @Validated @ModelAttribute("editTask") TaskForm form, BindingResult result,
			@RequestParam(defaultValue = "open") String filter, @RequestParam(defaultValue = "") String q,
			Model model, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			model.addAttribute("newTask", new TaskForm());
			return showList(model, filter, q, id);
		}
		service.update(id, form.getTitle(), form.getDue(), form.getPriority(), form.getCategory(), form.getNote());
		redirect.addFlashAttribute("message", "保存しました");
		return redirectToList(filter, q, id);
	}

	@PostMapping("/tasks/{id}/toggle")
	String toggle(@PathVariable Long id, @RequestParam(defaultValue = "open") String filter,
			@RequestParam(defaultValue = "") String q) {
		service.toggleDone(id);
		return redirectToList(filter, q, id);
	}

	@PostMapping("/tasks/{id}/delete")
	String delete(@PathVariable Long id, @RequestParam(defaultValue = "open") String filter,
			@RequestParam(defaultValue = "") String q, RedirectAttributes redirect) {
		Task task = service.delete(id);
		redirect.addFlashAttribute("message", "「" + task.getTitle() + "」を削除しました");
		return redirectToList(filter, q, null);
	}

	@ExceptionHandler(TaskNotFoundException.class)
	@ResponseStatus(HttpStatus.NOT_FOUND)
	String notFound() {
		return "not-found";
	}

	/** 一覧の表示に必要なデータを Model に入れて、View の名前を返す */
	private String showList(Model model, String filterKey, String q, Long editId) {
		LocalDate today = LocalDate.now();
		TaskFilter filter = TaskFilter.from(filterKey);
		model.addAttribute("tasks", service.search(filter, q, today));
		model.addAttribute("filter", filter);
		model.addAttribute("filters", TaskFilter.values());
		model.addAttribute("counts", service.countByFilter(today));
		model.addAttribute("remaining", service.countByFilter(today).get(TaskFilter.OPEN));
		model.addAttribute("overdue", service.countOverdue(today));
		model.addAttribute("categories", service.categories());
		model.addAttribute("priorities", Priority.values());
		model.addAttribute("q", q);
		model.addAttribute("today", today);
		model.addAttribute("editId", editId);
		return "tasks";
	}

	/** 操作のあとは一覧に戻す（再読み込みで同じ操作が繰り返されないようにする） */
	private String redirectToList(String filter, String q, Long anchorId) {
		UriComponentsBuilder url = UriComponentsBuilder.fromPath("/tasks").queryParam("filter", TaskFilter.from(filter).getKey());
		if (!q.isEmpty()) {
			url.queryParam("q", q);
		}
		if (anchorId != null) {
			url.fragment("task-" + anchorId);
		}
		return "redirect:" + url.encode().build().toUriString();
	}
}
