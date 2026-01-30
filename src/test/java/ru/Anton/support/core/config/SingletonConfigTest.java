package ru.Anton.support.core.config;

import org.junit.jupiter.api.*;
import ru.Anton.support.core.RequestService;
import ru.Anton.support.core.audit.NotificationAuditor;
import ru.Anton.support.core.config.ApplicationConfig;
import ru.Anton.support.core.repository.RequestSource;
import ru.Anton.support.core.Request;

import static org.junit.jupiter.api.Assertions.*;

public class SingletonConfigTest {

    // Вспомогательный мок для RequestSource
    private static RequestSource mockSource() {
        return new RequestSource() {
            @Override public boolean exists(String s, String t) { return false; }
            @Override public int save(Request r) { return 1; }
        };
    }

    // === Тест 1: Одиночка возвращает один и тот же экземпляр ===
    @Test
    public void testApplicationConfigIsSingleton() {
        ApplicationConfig c1 = ApplicationConfig.getInstance();
        ApplicationConfig c2 = ApplicationConfig.getInstance();
        assertSame(c1, c2);
    }

    // === Тест 2: Конфиг читает правильные значения из тестового файла ===
    @Test
    public void testConfigReadsCorrectValues() {
        ApplicationConfig config = ApplicationConfig.getInstance();
        assertEquals("providerb", config.getNotificationProvider());
        assertTrue(config.isAuditEnabled());
    }

    // === Тест 3: Аудит записывает сообщения ===
    @Test
    public void testAuditRecordsAreLogged() {
        NotificationAuditor auditor = NotificationAuditor.getInstance();
        auditor.log("Test message");
        assertFalse(auditor.getRecords().isEmpty());
        assertTrue(auditor.getRecords().get(0).contains("Test message"));
    }

    // === Тест 4: Интеграция — аудит вызывается при обработке запроса ===
    @Test
    public void testRequestServiceTriggersAudit() {
        RequestService service = new RequestService(mockSource());
        String result = service.process("S1", "test topic", "text", "email", false);
        assertEquals("Request accepted", result);

        NotificationAuditor auditor = NotificationAuditor.getInstance();
        assertFalse(auditor.getRecords().isEmpty());
        assertTrue(auditor.getRecords().stream()
                .anyMatch(msg -> msg.contains("Sent to S1")));
    }

    // === Тест 5: Проблема изоляции (состояние сохраняется между тестами) ===
    @Test
    public void testStateLeakageBetweenTests() {
        // Этот тест сам по себе не ломается, но показывает РИСК:
        // если другой тест изменит состояние Одиночки (например, через Reflection),
        // то это повлияет на все последующие тесты.
        // В реальном проекте это требует ручного сброса — что хрупко и неочевидно.
        NotificationAuditor auditor = NotificationAuditor.getInstance();
        int before = auditor.getRecords().size();
        // Предположим, предыдущий тест оставил записи...
        // Мы не можем гарантировать чистое состояние без reset().
        // Это и есть проблема глобального состояния.
        assertTrue(before >= 0); // заглушка-проверка
    }

    // === ВАЖНО: сброс состояния НЕ реализован намеренно ===
    // Это демонстрирует слабость Одиночки: тесты не изолированы без дополнительных усилий.
}