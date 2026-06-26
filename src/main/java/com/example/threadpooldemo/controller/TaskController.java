package com.example.threadpooldemo.controller;

import java.util.Collection;
import java.util.Optional;

import org.springframework.web.bind.annotation.*;

import com.example.threadpooldemo.dto.TaskStatusDto;
import com.example.threadpooldemo.model.TaskRequest;
import com.example.threadpooldemo.service.ProcessingService;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

	private final ProcessingService processingService;

	public TaskController(ProcessingService processingService) {
		this.processingService = processingService;
	}

	@PostMapping("/submit")
	public String submitTask(@RequestBody TaskRequest request) {
		return processingService.submit(request);
	}

	@GetMapping("/{taskId}")
	public Optional<TaskStatusDto> getTask(@PathVariable String taskId) {
		return processingService.getStatus(taskId);
	}

	@GetMapping
	public Collection<TaskStatusDto> getAllTasks() {
		return processingService.listAll();
	}

	@PostMapping("/{taskId}/cancel")
	public boolean cancelTask(@PathVariable String taskId) {
		return processingService.cancel(taskId);
	}
}
