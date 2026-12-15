package com.example.todo.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.example.todo.model.Priority;
import com.example.todo.model.Task;
import com.example.todo.model.TaskRepository;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:controller-test")
@AutoConfigureMockMvc
class TaskControllerTest {

	@Autowired
	MockMvc mvc;

	@Autowired
	TaskRepository repository;

	@BeforeEach
	void clear() {
		repository.deleteAll();
	}

	@Test
	void トップは一覧に移動する() throws Exception {
		mvc.perform(get("/")).andExpect(redirectedUrl("/tasks"));
	}

	@Test
	void 追加すると保存されて一覧に戻る() throws Exception {
		mvc.perform(post("/tasks").param("title", "  レポートを出す  ").param("due", "2026-12-20")
				.param("priority", "HIGH").param("category", "大学").param("note", "").param("filter", "done"))
				.andExpect(status().is3xxRedirection())
				.andExpect(flash().attribute("message", "追加しました"));
		Task task = repository.findAll().get(0);
		assertThat(task.getTitle()).isEqualTo("レポートを出す");
		assertThat(task.getDue()).isEqualTo(LocalDate.of(2026, 12, 20));
		assertThat(task.getPriority()).isEqualTo(Priority.HIGH);
		assertThat(task.getNote()).isEmpty();
		mvc.perform(get("/tasks")).andExpect(content().string(containsString("レポートを出す")));
	}

	@Test
	void 入力が正しくないと保存せずにメッセージを出す() throws Exception {
		mvc.perform(post("/tasks").param("title", "   ").param("priority", "MID"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("やることを入力してください")));
		mvc.perform(post("/tasks").param("title", "a").param("due", "2026-99-99").param("priority", "MID"))
				.andExpect(content().string(containsString("期限の日付が正しくありません")));
		mvc.perform(post("/tasks").param("title", "x".repeat(201)).param("priority", "MID"))
				.andExpect(content().string(containsString("200文字以内")));
		mvc.perform(post("/tasks").param("title", "a").param("priority", "NONE"))
				.andExpect(content().string(containsString("優先度が正しくありません")));
		assertThat(repository.count()).isZero();
	}

	@Test
	void 完了と絞り込み() throws Exception {
		Task task = save("買い物", null);
		save("掃除", null);
		mvc.perform(post("/tasks/" + task.getId() + "/toggle").param("filter", "open").param("q", "買"))
				.andExpect(redirectedUrl("/tasks?filter=open&q=%E8%B2%B7#task-" + task.getId()));
		assertThat(repository.findById(task.getId()).orElseThrow().isDone()).isTrue();
		mvc.perform(get("/tasks").param("filter", "done"))
				.andExpect(content().string(containsString("買い物")))
				.andExpect(content().string(not(containsString("掃除"))));
		mvc.perform(get("/tasks").param("q", "掃"))
				.andExpect(content().string(containsString("掃除")))
				.andExpect(content().string(not(containsString("買い物"))));
	}

	@Test
	void 編集() throws Exception {
		Task task = save("旧い題名", null);
		mvc.perform(get("/tasks").param("edit", task.getId().toString()))
				.andExpect(content().string(containsString("value=\"旧い題名\"")))
				.andExpect(content().string(containsString(">保存</button>")));
		mvc.perform(post("/tasks/" + task.getId()).param("title", "").param("priority", "MID"))
				.andExpect(status().isOk())
				.andExpect(content().string(containsString("やることを入力してください")));
		mvc.perform(post("/tasks/" + task.getId()).param("title", "新しい題名").param("priority", "LOW").param("due", ""))
				.andExpect(flash().attribute("message", "保存しました"));
		Task saved = repository.findById(task.getId()).orElseThrow();
		assertThat(saved.getTitle()).isEqualTo("新しい題名");
		assertThat(saved.getPriority()).isEqualTo(Priority.LOW);
	}

	@Test
	void 削除() throws Exception {
		Task task = save("消すタスク", null);
		mvc.perform(post("/tasks/" + task.getId() + "/delete"))
				.andExpect(flash().attribute("message", "「消すタスク」を削除しました"));
		assertThat(repository.count()).isZero();
		mvc.perform(post("/tasks/" + task.getId() + "/delete")).andExpect(status().isNotFound());
		mvc.perform(get("/tasks").param("edit", "999")).andExpect(status().isNotFound());
	}

	@Test
	void 題名のHTMLはそのまま文字として表示される() throws Exception {
		save("<script>alert(1)</script>", null);
		mvc.perform(get("/tasks"))
				.andExpect(content().string(containsString("&lt;script&gt;alert(1)&lt;/script&gt;")))
				.andExpect(content().string(not(containsString("<script>alert"))));
	}

	@Test
	void ほかのサイトやホスト名からの操作は断る() throws Exception {
		mvc.perform(post("/tasks").header("Origin", "https://evil.example").param("title", "x").param("priority", "MID"))
				.andExpect(status().isForbidden());
		mvc.perform(get("/tasks").header("Host", "evil.example")).andExpect(status().isForbidden());
		mvc.perform(post("/tasks").header("Origin", "http://localhost").param("title", "x").param("priority", "MID"))
				.andExpect(status().is3xxRedirection());
		assertThat(repository.count()).isEqualTo(1);
	}

	private Task save(String title, LocalDate due) {
		return repository.save(new Task(title, due, Priority.MID, "", ""));
	}
}
