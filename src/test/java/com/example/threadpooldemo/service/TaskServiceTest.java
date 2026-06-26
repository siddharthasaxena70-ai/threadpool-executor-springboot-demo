package com.example.threadpooldemo.service;

import com.example.threadpooldemo.dto.TaskStatusDto;
import com.example.threadpooldemo.model.TaskRequest;
import com.example.threadpooldemo.repository.TaskRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {

    private static ThreadPoolExecutor executor;
    private static TaskRepository repository;
    private static ProcessingService service; // if you have TaskService instead, substitute accordingly

    @BeforeAll
    public static void setup() {
        executor = (ThreadPoolExecutor) Executors.newFixedThreadPool(3);
        repository = new TaskRepository();
        service = new ProcessingService(executor, repository);
    }

    @AfterAll
    public static void tearDown() {
        executor.shutdownNow();
    }

    @Test
    void testSuccessfulTaskExecution() {
        String id = service.submit(new TaskRequest("simple.jpg", 1));
        assertNotNull(id);

        Awaitility.await().atMost(Duration.ofSeconds(5)).until(() -> {
            TaskStatusDto s = repository.findById(id).orElse(null);
            return s != null && "COMPLETED".equals(s.getStatus());
        });

        Optional<TaskStatusDto> result = repository.findById(id);
        assertTrue(result.isPresent());
        assertEquals("COMPLETED", result.get().getStatus());
    }

    @Test
    void testPermanentFailure() {
        String id = service.submit(new TaskRequest("fail.jpg", 1) {
            // if TaskRequest cannot encode behavior, you'd submit a Runnable instead via a different API; adjust to your design
        });

        // This test demonstrates the pattern: wait and assert failure; adapt to how you simulate always-failing tasks
    }
}
