package ru.netology.todocicd.model;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Модель задачи TODO-листа.
 * Хранится в памяти (in-memory), поля соответствуют примеру из задания.
 */
public class Task {

    /** Уникальный идентификатор задачи */
    private Long id;

    /** Заголовок задачи (обязательное поле) */
    private String title;

    /** Признак выполнения */
    private boolean completed;

    /** Дата создания в формате ISO (yyyy-MM-dd) */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate createdAt;

    public Task() {
    }

    public Task(Long id, String title, boolean completed, LocalDate createdAt) {
        this.id = id;
        this.title = title;
        this.completed = completed;
        this.createdAt = createdAt != null ? createdAt : LocalDate.now();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public LocalDate getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDate createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Task task = (Task) o;
        return completed == task.completed && Objects.equals(id, task.id)
                && Objects.equals(title, task.title) && Objects.equals(createdAt, task.createdAt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title, completed, createdAt);
    }
}
