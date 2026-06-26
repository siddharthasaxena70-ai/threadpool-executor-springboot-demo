package com.example.threadpooldemo.repository;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Repository;
import com.example.threadpooldemo.dto.TaskStatusDto;

@Repository
public class TaskRepository {

    private final Map<String, TaskStatusDto> store = new ConcurrentHashMap<>();

    public void save(TaskStatusDto dto) {
        store.put(dto.getId(), dto);
    }

    public Optional<TaskStatusDto> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public Collection<TaskStatusDto> findAll() {
        return store.values();
    }

    public void updateStatus(String id, String status, String threadName) {
        TaskStatusDto dto = store.get(id);
        if (dto != null) {
            dto.setStatus(status);
            dto.setAssignedThread(threadName);
        }
    }

    public boolean exists(String id) {
        return store.containsKey(id);
    }
}
