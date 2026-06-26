package com.example.threadpooldemo.model;

import java.time.LocalDateTime;

import com.example.threadpool.model.TaskStatus;

public class TaskResult {
	private String taskId;
	private TaskStatus status;
	private String message;
	private int attempts;
	private LocalDateTime lastAttemptTime;

	public TaskResult(String taskId, TaskStatus status, String message, int attempts) {
		this.taskId = taskId;
		this.status = status;
		this.message = message;
		this.attempts = attempts;
		this.lastAttemptTime = LocalDateTime.now();
	}

	// Getters and setters
	public String getTaskId() {
		return taskId;
	}

	public TaskStatus getStatus() {
		return status;
	}

	public String getMessage() {
		return message;
	}

	public int getAttempts() {
		return attempts;
	}

	public LocalDateTime getLastAttemptTime() {
		return lastAttemptTime;
	}

	public void setStatus(TaskStatus status) {
		this.status = status;
	}

	public void incrementAttempts() {
		this.attempts++;
	}
}
