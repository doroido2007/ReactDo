package com.example.todo.model;

import org.springframework.data.jpa.repository.JpaRepository;

/** データベースの読み書き。基本的な操作（保存・検索・削除）はSpringが自動で用意する */
public interface TaskRepository extends JpaRepository<Task, Long> {
}
