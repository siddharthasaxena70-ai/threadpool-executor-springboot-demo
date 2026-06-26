package com.example.threadpooldemo.service;

import java.util.Collection;

import org.springframework.stereotype.Service;

import com.example.threadpooldemo.dto.TaskStatusDto;
import com.example.threadpooldemo.repository.TaskRepository;
import com.example.threadpooldemo.retry.RetryableTaskExecutor;

@Service
public class TaskService {

	private final RetryableTaskExecutor retryableTaskExecutor;
	private final TaskRepository taskRepository;

	public TaskService(RetryableTaskExecutor retryableTaskExecutor, TaskRepository taskRepository) {
		this.retryableTaskExecutor = retryableTaskExecutor;
		this.taskRepository = taskRepository;
	}

	public String createTask(Runnable task) {
		return retryableTaskExecutor.submitTask(task);
	}

	public TaskStatusDto getTask(String taskId) {
		return taskRepository.findById(taskId);
	}

	public Collection<TaskStatusDto> getAllTasks() {
		return taskRepository.findAll();
	}
}
