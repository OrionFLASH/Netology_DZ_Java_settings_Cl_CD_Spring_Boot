# TODO-лист: Spring Boot REST API и CI/CD

Учебный проект по теме «Настройка CI/CD для Spring Boot» (Нетология). Реализовано одно задание: Spring Boot приложение с REST API для управления задачами (TODO-лист) и полный CI/CD пайплайн с автоматическим деплоем на виртуальную машину.

## Структура проекта

- **`src/main/java/ru/netology/todocicd/`** — исходный код приложения:
  - `TodoCicdApplication.java` — точка входа Spring Boot
  - `model/Task.java` — модель задачи
  - `dto/TaskRequest.java` — DTO для создания/обновления с валидацией
  - `service/TaskService.java` — сервис хранения задач в памяти
  - `controller/TaskController.java` — REST API (CRUD)
  - `exception/ValidationExceptionHandler.java` — обработка ошибок валидации
- **`src/test/java/`** — тесты (сервис и контроллер), покрытие ≥ 70%
- **`.github/workflows/ci-cd.yml`** — пайплайн GitHub Actions: сборка, тесты, JAR-артефакт, Docker-образ, деплой на VM
- **`Dockerfile`** — многостадийная сборка: стадия builder (maven:3.8.6-eclipse-temurin-17), стадия выполнения (eclipse-temurin:17-jre-jammy), HEALTHCHECK
- **`Docs/`** — формулировка задания и исходные материалы

## Требования

- Java 17 (для сборки и CI; локально рекомендуется 17, т.к. проверка покрытия JaCoCo настроена под эту версию)
- Maven 3.8+

## Установка и запуск

1. Клонировать репозиторий и перейти в каталог проекта.
2. Сборка и тесты:
   ```bash
   mvn clean package
   ```
3. Запуск приложения:
   ```bash
   mvn spring-boot:run
   ```
   Либо запуск JAR:
   ```bash
   java -jar target/todo-cicd-1.0.0.jar
   ```
4. Приложение доступно по адресу: **http://localhost:8080**

## API и сценарии проверки

| Метод    | URL           | Описание                    |
|----------|---------------|-----------------------------|
| GET      | /tasks        | Список всех задач          |
| GET      | /tasks/{id}   | Задача по id               |
| POST     | /tasks        | Создать задачу (тело JSON) |
| PUT      | /tasks/{id}   | Обновить задачу             |
| DELETE   | /tasks/{id}   | Удалить задачу              |

**Пример создания задачи (POST /tasks):**
```json
{
  "title": "Купить молоко",
  "completed": false
}
```

**Пример ответа (структура задачи):**
```json
{
  "id": 1,
  "title": "Купить молоко",
  "completed": false,
  "createdAt": "2025-03-14"
}
```

Проверка: после запуска вызвать `GET http://localhost:8080/tasks` (должен вернуться пустой массив или список задач). Создать задачу через POST с телом выше — ответ 201 и объект с `id` и `createdAt`. Обновить через PUT, удалить через DELETE.

## Тестирование

- Запуск тестов и отчёт по покрытию:
  ```bash
  mvn test
  ```
- Отчёт JaCoCo: `target/site/jacoco/index.html`
- Ограничение: покрытие по строкам ≥ 70% (проверка при `mvn verify`)

## CI/CD

Пайплайн запускается при push в ветку `main`.

1. **build-and-test:** JDK 17 (Temurin), кэш Maven, сборка, тесты, загрузка JAR как артефакта.
2. **docker-build:** вход в Docker Hub по секретам, сборка образа и push (тег `latest` и по SHA коммита).
3. **deploy:** SSH на VM, `docker pull`, остановка/удаление старого контейнера `todo-app`, запуск нового на порту 8080.
4. **notify:** вывод результата этапов (успех/ошибка).

Секреты в настройках репозитория (Settings → Secrets and variables → Actions):

- `DOCKER_USERNAME`, `DOCKER_PASSWORD` — Docker Hub
- `VM_HOST`, `VM_USER`, `VM_SSH_KEY` — хост, пользователь и приватный ключ SSH для VM
- при нестандартном порте SSH — `VM_SSH_PORT` (по умолчанию 22)

На VM должны быть установлены Docker и OpenSSH, открыты порты (22 для SSH и 8080 для приложения). Пример настройки (Ubuntu):

```bash
sudo apt update && sudo apt install -y docker.io openssh-server
sudo ufw allow 8080/tcp
sudo ufw allow 22/tcp
sudo ufw enable
```

Пользователь для деплоя должен иметь право запуска Docker (например, в группе `docker`).

## Docker (локально)

- Сборка образа:
  ```bash
  docker build -t todo-cicd .
  ```
- Запуск контейнера:
  ```bash
  docker run -p 8080:8080 --name todo-app todo-cicd
  ```
- Проверка: `GET http://localhost:8080/tasks`

## Основные переменные и функции

| Элемент | Назначение |
|--------|------------|
| `Task` | Модель задачи: id, title, completed, createdAt |
| `TaskRequest` | DTO для POST/PUT с валидацией (@NotBlank, @Size) |
| `TaskService` | Хранение в памяти (ConcurrentHashMap), create/update/delete/findById/findAll |
| `TaskController` | REST-эндпоинты /tasks и /tasks/{id} |
| `ValidationExceptionHandler` | Обработка MethodArgumentNotValidException → 400 и текст ошибок |

## История версий

- **1.0.0** — Реализовано приложение: REST API CRUD, валидация, хранение в памяти. Добавлены тесты (сервис и контроллер), JaCoCo ≥ 70%. Настроен CI/CD: GitHub Actions (сборка, кэш Maven, артефакт JAR, уведомление), многостадийный Dockerfile (maven:3.8.6-eclipse-temurin-17, eclipse-temurin:17-jre-jammy) с HEALTHCHECK, этап деплоя на VM по SSH. Документация в README и каталог Docs с формулировкой задания. Проверка на соответствие заданию: образы и этапы пайплайна приведены к требованиям ТЗ.
