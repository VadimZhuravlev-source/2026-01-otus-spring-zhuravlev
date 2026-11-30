package ru.otus.spring.moto.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.stereotype.Component;
import ru.otus.spring.moto.config.MotoChannels;
import ru.otus.spring.moto.domain.AssemblyOrder;
import ru.otus.spring.moto.domain.Part;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.DoubleAdder;

/**
 * Второй подписчик канала аудита: статистика по заказам и комплектам.
 */
@Component
public class AssemblyStatistics {

    private static final Logger log = LoggerFactory.getLogger(AssemblyStatistics.class);

    private final AtomicInteger orders = new AtomicInteger();
    private final AtomicInteger parts = new AtomicInteger();
    private final DoubleAdder kitCostCny = new DoubleAdder();

    @ServiceActivator(inputChannel = MotoChannels.AUDIT)
    public void accept(AssemblyOrder order) {
        int orderCount = orders.incrementAndGet();
        int partCount = parts.addAndGet(order.parts().size());
        kitCostCny.add(order.parts().stream().mapToDouble(Part::priceCny).sum());

        log.info("[СТАТИСТИКА] Заказов: {}, деталей: {}, стоимость комплектов: {} CNY",
                orderCount, partCount, kitCostCny.sum());
    }

    public int orderCount() {
        return orders.get();
    }

    public int partCount() {
        return parts.get();
    }

    public double kitCostCny() {
        return kitCostCny.sum();
    }
}
