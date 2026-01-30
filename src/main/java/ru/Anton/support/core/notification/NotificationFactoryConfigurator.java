package ru.Anton.support.core.notification;

import ru.Anton.support.core.config.ApplicationConfig;
import ru.Anton.support.core.notification.integration.NotificationIntegrationFactory;
import ru.Anton.support.core.notification.integration.providerA.ProviderAFactory;
import ru.Anton.support.core.notification.integration.providerB.ProviderBFactory;

public class NotificationFactoryConfigurator {

    public static NotificationIntegrationFactory getFactory() {
        String provider = ApplicationConfig.getInstance().getNotificationProvider();
        switch (provider) {
            case "providera": return new ProviderAFactory();
            case "providerb": return new ProviderBFactory();
            default: throw new IllegalArgumentException("Unknown notification provider: " + provider);
        }
    }
}