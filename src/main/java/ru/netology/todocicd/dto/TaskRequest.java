package ru.netology.todocicd.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO для создания и обновления задачи.
 * Используется для валидации входящих данных (POST /tasks и PUT /tasks/{id}).
 */
public class TaskRequest {

    /** Заголовок задачи; не пустой, макс. 500 символов */
    @NotBlank(message = "Заголовок задачи не может быть пустым")
    @Size(max = 500, message = "Заголовок не должен превышать 500 символов")
    private String title;

    /** Признак выполнения (для обновления) */
    private boolean completed;

    public TaskRequest() {
    }

    public TaskRequest(String title, boolean completed) {
        this.title = title;
        this.completed = completed;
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
}
