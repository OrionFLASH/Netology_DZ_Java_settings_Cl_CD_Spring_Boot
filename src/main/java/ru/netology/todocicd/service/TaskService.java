package ru.netology.todocicd.service;

import org.springframework.stereotype.Service;
import ru.netology.todocicd.dto.TaskRequest;
import ru.netology.todocicd.model.Task;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Сервис управления задачами в памяти (in-memory).
 * Потокобезопасное хранилище на ConcurrentHashMap и AtomicLong для id.
 */
@Service
public class TaskService {

    private final Map<Long, Task> storage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    /**
     * Возвращает список всех задач.
     */
    public List<Task> findAll() {
        return List.copyOf(storage.values());
    }

    /**
     * Ищет задачу по id.
     */
    public Optional<Task> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    /**
     * Создаёт новую задачу. createdAt устанавливается в текущую дату.
     */
    public Task create(TaskRequest request) {
        long id = idGenerator.getAndIncrement();
        Task task = new Task(id, request.getTitle(), request.isCompleted(), LocalDate.now());
        storage.put(id, task);
        return task;
    }

    /**
     * Обновляет задачу по id. Если не найдена — возвращает Optional.empty().
     */
    public Optional<Task> update(Long id, TaskRequest request) {
        Task existing = storage.get(id);
        if (existing == null) {
            return Optional.empty();
        }
        existing.setTitle(request.getTitle());
        existing.setCompleted(request.isCompleted());
        return Optional.of(existing);
    }

    /**
     * Удаляет задачу по id. Возвращает true, если задача была удалена.
     */
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
