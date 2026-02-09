# Образовательный портал

## Технологии

- Spring Boot 3.2.0
- Spring Security
- Spring Data JPA
- PostgreSQL
- Thymeleaf
- Docker & Docker Compose

## Запуск

### С помощью Docker Compose

```bash
docker-compose up --build
```

Приложение будет доступно по адресу: http://localhost:8080

### Локальный запуск

1. Запустить PostgreSQL:
```bash
docker-compose up postgres
```

2. Запустить приложение:
```bash
mvn spring-boot:run
```

## Тестовые пользователи

После первого запуска создаются следующие пользователи:

- **teacher** / **teacher** (Преподаватель)
- **student** / **student** (Студент)
- **student2** / **student2** (Студент)
- **student3** / **student3** (Студент)
- **teacher2** / **teacher2** (Преподаватель)
