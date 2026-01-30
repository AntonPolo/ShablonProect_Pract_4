# Практическая работа №4 — Паттерн «Одиночка»

Реализован вариант системы «Обращения студентов» с использованием паттерна **Одиночка** для:
- `ApplicationConfig` — централизованная конфигурация
- `NotificationAuditor` — аудит отправки уведомлений

## Структура
- `src/main/java/.../config/ApplicationConfig.java` — Одиночка конфигурации
- `src/main/java/.../audit/NotificationAuditor.java` — Одиночка аудита
- `src/test/resources/config.properties` — тестовая конфигурация
  …mvn test