package ru.netology.todocicd.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.netology.todocicd.dto.TaskRequest;

import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Интеграционные тесты REST API: коды ответов и корректность данных.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @DisplayName("GET /tasks возвращает 200 и JSON-массив (список задач)")
    void getAllTasks() throws Exception {
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("POST /tasks создаёт задачу и возвращает 201 с телом")
    void createTask() throws Exception {
        TaskRequest request = new TaskRequest("Сделать ДЗ по CI/CD", false);
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.title").value("Сделать ДЗ по CI/CD"))
                .andExpect(jsonPath("$.completed").value(false))
                .andExpect(jsonPath("$.createdAt").exists());
    }

    @Test
    @DisplayName("POST /tasks с пустым title возвращает 400")
    void createTaskValidationEmptyTitle() throws Exception {
        TaskRequest request = new TaskRequest("", false);
        mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /tasks после создания возвращает список, содержащий созданную задачу")
    void getTasksAfterCreate() throws Exception {
        TaskRequest request = new TaskRequest("Купить молоко", false);
        mockMvc.perform(post("/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));
        mockMvc.perform(get("/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].title", hasItem("Купить молоко")));
    }

    @Test
    @DisplayName("GET /tasks/{id} возвращает 200 для существующей задачи")
    void getTaskById() throws Exception {
        TaskRequest request = new TaskRequest("Одна задача", false);
        String createResponse = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(get("/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.title").value("Одна задача"));
    }

    @Test
    @DisplayName("GET /tasks/{id} возвращает 404 для несуществующего id")
    void getTaskByIdNotFound() throws Exception {
        mockMvc.perform(get("/tasks/99999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("PUT /tasks/{id} обновляет задачу и возвращает 200")
    void updateTask() throws Exception {
        TaskRequest createReq = new TaskRequest("Исходный заголовок", false);
        String createResponse = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(createReq)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        TaskRequest updateReq = new TaskRequest("Обновлённый заголовок", true);
        mockMvc.perform(put("/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Обновлённый заголовок"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    @DisplayName("PUT /tasks/{id} возвращает 404 для несуществующего id")
    void updateTaskNotFound() throws Exception {
        TaskRequest request = new TaskRequest("Любой", false);
        mockMvc.perform(put("/tasks/99999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /tasks/{id} возвращает 204 и удаляет задачу")
    void deleteTask() throws Exception {
        TaskRequest request = new TaskRequest("Удаляемая", false);
        String createResponse = mockMvc.perform(post("/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Long id = objectMapper.readTree(createResponse).get("id").asLong();

        mockMvc.perform(delete("/tasks/" + id))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("DELETE /tasks/{id} возвращает 404 для несуществующего id")
    void deleteTaskNotFound() throws Exception {
        mockMvc.perform(delete("/tasks/99999"))
                .andExpect(status().isNotFound());
    }
}
