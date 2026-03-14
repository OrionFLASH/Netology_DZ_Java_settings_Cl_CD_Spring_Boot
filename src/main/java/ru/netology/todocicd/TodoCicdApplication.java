package ru.netology.todocicd;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Точка входа Spring Boot приложения — REST API для управления задачами (TODO-лист).
 * Запуск встроенного сервера и сканирование компонентов.
 */
@SpringBootApplication
public class TodoCicdApplication {

    public static void main(String[] args) {
        SpringApplication.run(TodoCicdApplication.class, args);
    }
}
