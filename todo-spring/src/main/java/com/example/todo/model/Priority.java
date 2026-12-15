package com.example.todo.model;

/** 優先度。並べたときは、ここに書いた順（高→中→低）になる */
public enum Priority {
	HIGH("高"),
	MID("中"),
	LOW("低");

	private final String label;

	Priority(String label) {
		this.label = label;
	}

	public String getLabel() {
		return label;
	}
}
