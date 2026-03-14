package ru.netology.todocicd.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.netology.todocicd.dto.TaskRequest;
import ru.netology.todocicd.model.Task;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Unit-тесты для TaskService: CRUD в памяти.
 */
class TaskServiceTest {

    private TaskService taskService;

    @BeforeEach
    void setUp() {
        taskService = new TaskService();
    }

    @Test
    @DisplayName("findAll возвращает пустой список для нового сервиса")
    void findAllEmpty() {
        List<Task> all = taskService.findAll();
        assertThat(all).isEmpty();
    }

    @Test
    @DisplayName("create создаёт задачу с корректными полями и id")
    void createTask() {
        TaskRequest request = new TaskRequest("Купить молоко", false);
        Task created = taskService.create(request);
        assertThat(created.getId()).isEqualTo(1L);
        assertThat(created.getTitle()).isEqualTo("Купить молоко");
        assertThat(created.isCompleted()).isFalse();
        assertThat(created.getCreatedAt()).isNotNull();
    }

    @Test
    @DisplayName("findById возвращает задачу после create")
    void findByIdAfterCreate() {
        Task created = taskService.create(new TaskRequest("Задача", false));
        Optional<Task> found = taskService.findById(created.getId());
        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Задача");
    }

    @Test
    @DisplayName("findById возвращает empty для несуществующего id")
    void findByIdNotFound() {
        assertThat(taskService.findById(999L)).isEmpty();
    }

    @Test
    @DisplayName("update обновляет title и completed")
    void updateTask() {
        taskService.create(new TaskRequest("Старый заголовок", false));
        TaskRequest update = new TaskRequest("Новый заголовок", true);
        Optional<Task> updated = taskService.update(1L, update);
        assertThat(updated).isPresent();
        assertThat(updated.get().getTitle()).isEqualTo("Новый заголовок");
        assertThat(updated.get().isCompleted()).isTrue();
    }

    @Test
    @DisplayName("update возвращает empty для несуществующего id")
    void updateNotFound() {
        TaskRequest request = new TaskRequest("Любой", false);
        assertThat(taskService.update(999L, request)).isEmpty();
    }

    @Test
    @DisplayName("deleteById удаляет задачу и возвращает true")
    void deleteTask() {
        taskService.create(new TaskRequest("Удалить", false));
        boolean removed = taskService.deleteById(1L);
        assertThat(removed).isTrue();
        assertThat(taskService.findById(1L)).isEmpty();
    }

    @Test
    @DisplayName("deleteById возвращает false для несуществующего id")
    void deleteNotFound() {
        assertThat(taskService.deleteById(999L)).isFalse();
    }

    @Test
    @DisplayName("findAll возвращает все созданные задачи")
    void findAllMultiple() {
        taskService.create(new TaskRequest("Первая", false));
        taskService.create(new TaskRequest("Вторая", true));
        List<Task> all = taskService.findAll();
        assertThat(all).hasSize(2);
    }
}
