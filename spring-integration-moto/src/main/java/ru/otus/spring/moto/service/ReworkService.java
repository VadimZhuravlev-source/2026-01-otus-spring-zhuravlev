package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.stereotype.Component;
import ru.otus.spring.moto.config.MotoChannels;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.AssemblyResult;

/**
 * Обработчик заказов, отброшенных фильтром входного контроля.
 *
 * <p>Возвращает результат в gateway, чтобы вызывающий код сразу получил
 * причину отказа, а не ждал таймаут ответа.</p>
 */
@Component
public class ReworkService {

    private static final Logger log = LoggerFactory.getLogger(ReworkService.class);

    private final KitInspectionService kitInspectionService;

    public ReworkService(KitInspectionService kitInspectionService) {
        this.kitInspectionService = kitInspectionService;
    }

    @ServiceActivator(inputChannel = MotoChannels.REWORK)
    public AssemblyResult rework(AssemblyOrder order) {
        String reason = kitInspectionService.rejectionReason(order);
        log.warn("Заказ {}: отправлен на доработку — {}", order.orderId(), reason);
        return AssemblyResult.rejected(order, reason);
    }
}
