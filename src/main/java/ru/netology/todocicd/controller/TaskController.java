package ru.netology.todocicd.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.netology.todocicd.dto.TaskRequest;
import ru.netology.todocicd.model.Task;
import ru.netology.todocicd.service.TaskService;

import java.util.List;

/**
 * REST API для CRUD операций с задачами (TODO-лист).
 * Эндпоинты: POST /tasks, GET /tasks, PUT /tasks/{id}, DELETE /tasks/{id}.
 */
@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    /**
     * GET /tasks — возвращает список всех задач.
     */
    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.findAll();
    }

    /**
     * GET /tasks/{id} — возвращает задачу по id или 404.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Task> getTask(@PathVariable Long id) {
        return taskService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /tasks — создаёт новую задачу. Валидация через @Valid.
     */
    @PostMapping
    public ResponseEntity<Task> createTask(@Valid @RequestBody TaskRequest request) {
        Task created = taskService.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /tasks/{id} — обновляет задачу. При отсутствии — 404.
     */
    @PutMapping("/{id}")
    public ResponseEntity<Task> updateTask(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        return taskService.update(id, request)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /tasks/{id} — удаляет задачу. При отсутствии — 404.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        if (taskService.deleteById(id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}
