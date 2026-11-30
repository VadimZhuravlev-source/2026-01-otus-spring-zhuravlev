package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import ru.otus.spring.moto.config.MotoChannels;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.Part;

/**
 * Аудит поступивших заказов. Подписан на publish-subscribe канал аудита.
 */
@Component
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    @ServiceActivator(inputChannel = MotoChannels.AUDIT)
    public void audit(Message<AssemblyOrder> message) {
        AssemblyOrder order = message.getPayload();
        double kitCost = order.parts().stream().mapToDouble(Part::priceCny).sum();

        log.info("[АУДИТ] Заказ {}: «{}» в цвете «{}», деталей {}, стоимость комплекта {} CNY",
                order.orderId(), order.model().title(), order.color(), order.parts().size(), kitCost);
    }
}
