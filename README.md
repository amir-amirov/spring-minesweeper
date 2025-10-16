# 🧩 Minesweeper

Проект полностью контейнеризован — для запуска достаточно установить **Docker** и использовать одну команду.

## Технологии

- **Java 17**
- **Spring Boot 3.3.3**
- **Gradle**
- **PostgreSQL**
- **Docker & Docker Compose**
- **Lombok**
- **Springdoc OpenAPI (Swagger UI)**

## Требования

Перед запуском убедись, что установлены:

- script.js имеет API_URL "http://localhost:8080" для локального тестирования.
- [Docker](https://docs.docker.com/get-docker/)
- [Docker Compose](https://docs.docker.com/compose/)

---

## Запуск проекта

1. Собери и запусти контейнеры:

   ```bash
   docker-compose up
   ```

2. После запуска приложение будет доступно по адресу:
   ```
   http://localhost:8080
   ```
