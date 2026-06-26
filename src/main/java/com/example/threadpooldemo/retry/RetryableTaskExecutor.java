package com.example.threadpooldemo.retry;

import java.util.UUID;
import java.util.concurrent.ExecutorService;

import org.springframework.stereotype.Component;

import com.example.threadpool.model.TaskStatus;
import com.example.threadpooldemo.config.RetryConfig;
import com.example.threadpooldemo.model.TaskResult;
import com.example.threadpooldemo.repository.TaskRepository;

@Component
public class RetryableTaskExecutor {

	private final ExecutorService executor;
	private final RetryConfig retryConfig;
	private final TaskRepository taskRepository;

	public RetryableTaskExecutor(ExecutorService executor, RetryConfig retryConfig, TaskRepository taskRepository) {
		this.executor = executor;
		this.retryConfig = retryConfig;
		this.taskRepository = taskRepository;
	}

	public String submitTask(Runnable task) {
		String taskId = UUID.randomUUID().toString();
		TaskResult result = new TaskResult(taskId, TaskStatus.PENDING, "Task created", 0);
		taskRepository.save(result);

		executor.submit(() -> executeWithRetry(task, result));
		return taskId;
	}

	private void executeWithRetry(Runnable task, TaskResult result) {
		int attempt = 0;
		while (attempt < retryConfig.getMaxAttempts()) {
			try {
				result.setStatus(TaskStatus.RUNNING);
				taskRepository.save(result);

				task.run();
				result.setStatus(TaskStatus.COMPLETED);
				result.incrementAttempts();
				result = new TaskResult(result.getTaskId(), TaskStatus.COMPLETED, "Completed successfully",
						attempt + 1);
				taskRepository.save(result);
				return;

			} catch (Exception e) {
				attempt++;
				result.incrementAttempts();
				result.setStatus(TaskStatus.FAILED_TEMPORARY);
				result = new TaskResult(result.getTaskId(), TaskStatus.FAILED_TEMPORARY, e.getMessage(), attempt);
				taskRepository.save(result);

				if (attempt >= retryConfig.getMaxAttempts()) {
					result.setStatus(TaskStatus.FAILED_PERMANENTLY);
					taskRepository.save(result);
					return;
				}

				try {
					Thread.sleep(retryConfig.getRetryDelayMillis());
				} catch (InterruptedException ignored) {
				}
			}
		}
	}
}
