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

## Production среда

Перед тем как развернуть приложение на production среде, убедитесь, что активирован профиль prod.
Для этого в основном файле конфигурации (application.properties) должно быть указано:

```
spring.profiles.active=prod
```
