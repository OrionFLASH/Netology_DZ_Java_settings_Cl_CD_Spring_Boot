# Многостадийная сборка: стадия сборки и стадия выполнения
# Образы Eclipse Temurin (OpenJDK) — https://hub.docker.com/_/eclipse-temurin

# ---- Стадия сборки ----
FROM maven:3.8.6-eclipse-temurin-17 AS builder
WORKDIR /app

# Копируем pom.xml и загружаем зависимости (кэш слоя при неизменном pom)
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Копируем исходники и собираем проект без тестов (тесты уже пройдены в CI)
COPY src ./src
RUN mvn package -B -DskipTests

# ---- Стадия выполнения ----
FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

# curl для HEALTHCHECK (минимальный образ без curl по умолчанию)
RUN apt-get update && apt-get install -y --no-install-recommends curl && rm -rf /var/lib/apt/lists/*

# Копируем JAR из стадии builder (Spring Boot упаковывает в один *-SNAPSHOT.jar или todo-cicd-*.jar)
COPY --from=builder /app/target/*.jar app.jar

# Команда запуска приложения
CMD ["java", "-jar", "app.jar"]

# Проверка доступности приложения (порт 8080)
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD curl -f http://localhost:8080/tasks || exit 1
