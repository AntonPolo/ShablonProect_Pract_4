package ru.Anton.support.core;

import ru.Anton.support.core.audit.NotificationAuditor;
import ru.Anton.support.core.config.ApplicationConfig;
import ru.Anton.support.core.notification.DefaultNotificationService;
import ru.Anton.support.core.notification.NotificationFactoryConfigurator;
import ru.Anton.support.core.notification.NotificationService;
import ru.Anton.support.core.notification.integration.NotificationIntegrationFactory;
import ru.Anton.support.core.repository.RequestSource;

public class RequestService {
    private final RequestSource source;
    private final NotificationService notificationService;

    public RequestService(RequestSource source) {
        this.source = source;
        NotificationIntegrationFactory factory = NotificationFactoryConfigurator.getFactory();
        this.notificationService = new DefaultNotificationService(factory.createMessengerClient());
    }

    public String process(String studentId, String topic, String text, String contact, boolean urgent) {
        if (source.exists(studentId, topic)) {
            return "Already exists";
        }
        source.save(new Request(studentId, topic, text, "new"));
        notificationService.send(studentId, "Your request is accepted");

        // === Аудит через Одиночку (глобальный доступ) ===
        if (ApplicationConfig.getInstance().isAuditEnabled()) {
            NotificationAuditor.getInstance().log("Sent to " + studentId + ": request accepted");
        }

        return "Request accepted";
    }
}