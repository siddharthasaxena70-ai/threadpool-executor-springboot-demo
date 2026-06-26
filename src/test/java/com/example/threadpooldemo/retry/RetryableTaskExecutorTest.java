package com.example.threadpooldemo.retry;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.example.threadpool.model.TaskStatus;
import com.example.threadpooldemo.config.RetryConfig;
import com.example.threadpooldemo.dto.TaskStatusDto;
import com.example.threadpooldemo.model.TaskResult;
import com.example.threadpooldemo.repository.TaskRepository;

public class RetryableTaskExecutorTest {

	private RetryableTaskExecutor executor;
	private TaskRepository taskRepository;
	private RetryConfig retryConfig;

	@BeforeEach
	void setup() {
		retryConfig = new RetryConfig();
		retryConfig.setMaxAttempts(3);
		retryConfig.setRetryDelayMillis(200);

		// Wrap the TaskRepository to expose Optional<TaskResult> API
		taskRepository = new TaskRepository() {
			@Override
			public Optional<TaskResult> findById(String id) {
				// Convert your existing find logic to Optional<TaskResult>
				var dto = super.find(id); // your repo returns TaskStatusDto
				if (dto == null)
					return Optional.empty();

				// Convert TaskStatusDto → TaskResult manually
				TaskResult result = new TaskResult();
				result.setId(dto.getId());
				result.setStatus(TaskStatus.valueOf(dto.getStatus().toUpperCase()));
				result.setThreadName(dto.getAssignedThread());
				return Optional.of(result);
			}
		};

		executor = new RetryableTaskExecutor(Executors.newSingleThreadExecutor(), retryConfig, taskRepository);
	}

	@Test
	void testTaskSucceedsFirstAttempt() throws InterruptedException {
		String id = executor.submitTask(() -> {
			// success immediately
		});
		Thread.sleep(1000);
		Optional<TaskResult> res = taskRepository.findById(id);
		assertTrue(res.isPresent());
		assertTrue(res.get().getStatus() == TaskStatus.COMPLETED);
	}

	@Test
	void testTaskFailsAllRetries() throws InterruptedException {
		String id = executor.submitTask(() -> {
			throw new RuntimeException("Simulated failure");
		});

		Thread.sleep(2000);
		Optional<TaskResult> res = taskRepository.findById(id);
		assertTrue(res.isPresent());
		assertTrue(res.get().getStatus() == TaskStatus.FAILED_PERMANENTLY,
				"Should mark as FAILED_PERMANENTLY after max retries");
	}

	@Test
	void testTaskSucceedsAfterRetries() throws InterruptedException {
		final int[] attempts = { 0 };
		String id = executor.submitTask(() -> {
			attempts[0]++;
			if (attempts[0] < 3)
				throw new RuntimeException("fail " + attempts[0]);
		});

		Thread.sleep(2000);
		Optional<TaskStatusDto> res = taskRepository.findById(id);
		assertTrue(res.isPresent());
		assertTrue(res.get().getStatus() == TaskStatus.COMPLETED, "Should eventually succeed after retries");
	}
}
