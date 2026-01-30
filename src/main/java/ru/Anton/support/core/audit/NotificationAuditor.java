package ru.Anton.support.core.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NotificationAuditor {
    private static volatile NotificationAuditor instance;
    private final List<String> records;

    private NotificationAuditor() {
        this.records = Collections.synchronizedList(new ArrayList<>());
    }

    public static NotificationAuditor getInstance() {
        if (instance == null) {
            synchronized (NotificationAuditor.class) {
                if (instance == null) {
                    instance = new NotificationAuditor();
                }
            }
        }
        return instance;
    }

    public void log(String message) {
        records.add(message);
    }

    // Для тестов — получение записей
    public List<String> getRecords() {
        return new ArrayList<>(records); // копия для потокобезопасности
    }
}