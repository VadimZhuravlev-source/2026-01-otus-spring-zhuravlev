package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.context.IntegrationContextUtils;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;

/**
 * Централизованный обработчик ошибок интеграционного потока.
 */
@Component
public class IntegrationErrorHandler {

    private static final Logger log = LoggerFactory.getLogger(IntegrationErrorHandler.class);

    @ServiceActivator(inputChannel = IntegrationContextUtils.ERROR_CHANNEL_BEAN_NAME)
    public void handleError(Message<?> message) {
        Throwable cause = (Throwable) message.getHeaders().get("cause");
        log.error("Ошибка интеграционного потока: payload={}, cause={}",
                message.getPayload(),
                cause != null ? cause.getMessage() : "неизвестна",
                cause);
    }
}
