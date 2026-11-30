package com.example.taskmanager.service;

import com.example.taskmanager.dto.PageResponse;
import com.example.taskmanager.dto.TaskRequest;
import com.example.taskmanager.dto.TaskResponse;
import com.example.taskmanager.exception.InvalidStatusTransitionException;
import com.example.taskmanager.exception.ResourceNotFoundException;
import com.example.taskmanager.model.Task;
import com.example.taskmanager.model.TaskStatus;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    public synchronized TaskResponse create(TaskRequest request) {
        Task task = new Task();
        apply(task, request);
        task.setStatus(TaskStatus.TODO);
        return TaskResponse.from(repository.save(task));
    }

    public TaskResponse getById(Long id) {
        return TaskResponse.from(find(id));
    }

    public PageResponse<TaskResponse> list(TaskStatus status, String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        String key = (keyword == null || keyword.isBlank()) ? null : keyword.trim().toLowerCase(Locale.ROOT);

        List<Task> filtered = repository.findAll().stream()
                .filter(t -> status == null || t.getStatus() == status)
                .filter(t -> key == null || t.getTitle().toLowerCase(Locale.ROOT).contains(key))
                .sorted(Comparator.comparing(Task::getCreatedAt).reversed()
                        .thenComparing(Task::getId, Comparator.reverseOrder()))
                .toList();

        int total = filtered.size();
        int from = Math.min(safePage * safeSize, total);
        int to = Math.min(from + safeSize, total);
        List<TaskResponse> content = filtered.subList(from, to).stream().map(TaskResponse::from).toList();
        int totalPages = (int) Math.ceil(total / (double) safeSize);

        return new PageResponse<>(content, safePage, safeSize, total, totalPages);
    }

    public synchronized TaskResponse update(Long id, TaskRequest request) {
        Task task = find(id);
        apply(task, request);
        return TaskResponse.from(repository.save(task));
    }

    public synchronized TaskResponse updateStatus(Long id, TaskStatus newStatus) {
        Task task = find(id);
        TaskStatus current = task.getStatus();
        if (current == newStatus) {
            return TaskResponse.from(task);
        }
        if (!current.canMoveTo(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Cannot move task from " + current + " to " + newStatus
                            + ". Allowed: " + current.allowedNext());
        }
        task.setStatus(newStatus);
        return TaskResponse.from(repository.save(task));
    }

    public synchronized void delete(Long id) {
        find(id);
        repository.deleteById(id);
    }

    private Task find(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id " + id));
    }

    private void apply(Task task, TaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setDueDate(request.dueDate());
    }
}
