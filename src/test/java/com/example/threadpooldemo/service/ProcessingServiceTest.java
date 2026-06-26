package com.example.threadpooldemo.service;

import com.example.threadpooldemo.dto.TaskStatusDto;
import com.example.threadpooldemo.model.TaskRequest;
import com.example.threadpooldemo.repository.TaskRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadPoolExecutor;

public class ProcessingServiceTest {

    private static ThreadPoolExecutor executor;
    private static ProcessingService service;
    private static TaskRepository repository;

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
    public void testSubmitAndComplete() {
        String id = service.submit(new TaskRequest("img-test-1.jpg", 2));
        Assertions.assertNotNull(id);

        // wait until repository contains a completed or interrupted status
        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> {
            TaskStatusDto s = repository.findById(id).orElse(null);
            return s != null && ("COMPLETED".equals(s.getStatus()) || "INTERRUPTED".equals(s.getStatus()));
        });

        TaskStatusDto status = repository.findById(id).orElse(null);
        Assertions.assertNotNull(status);
        Assertions.assertTrue("COMPLETED".equals(status.getStatus()) || "INTERRUPTED".equals(status.getStatus()));
    }

    @Test
    public void testCancel() throws Exception {
        String id = service.submit(new TaskRequest("img-cancel.jpg", 10));
        Assertions.assertNotNull(id);
        boolean cancelled = service.cancel(id);
        Assertions.assertTrue(cancelled);

        Awaitility.await().atMost(Duration.ofSeconds(10)).until(() -> {
            TaskStatusDto s = repository.findById(id).orElse(null);
            return s != null && ("CANCELLATION_REQUESTED".equals(s.getStatus()) || "CANCELLED".equals(s.getStatus()));
        });
        TaskStatusDto status = repository.findById(id).orElse(null);
        Assertions.assertNotNull(status);
    }

    @Test
    public void testCancelAfterCompletion_shouldMarkAsCancelled() {
        String id = service.submit(new TaskRequest("late-cancel.jpg", 1));
        Awaitility.await().atMost(Duration.ofSeconds(5))
                  .until(() -> {
                      TaskStatusDto s = repository.findById(id).orElse(null);
                      return s != null && "COMPLETED".equals(s.getStatus());
                  });

        boolean cancelled = service.cancel(id);
        // cancel() may return true even if completed; we assert repository updated as requested
        Assertions.assertTrue(cancelled);
        TaskStatusDto dto = repository.findById(id).orElse(null);
        Assertions.assertNotNull(dto);
        // depending on timing this may be CANCELLATION_REQUESTED or CANCELLED; assert at least CANCELLED if logic forces it
        // here we follow your acceptance: the test expects CANCELLED; if behavior is to mark CANCELLATION_REQUESTED first, adjust accordingly
        Assertions.assertEquals("CANCELLED", dto.getStatus());
    }
}
