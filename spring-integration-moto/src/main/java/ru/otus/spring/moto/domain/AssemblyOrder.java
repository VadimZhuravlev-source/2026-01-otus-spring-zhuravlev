package ru.otus.spring.moto.domain;

import java.util.List;

/**
 * Заказ дилера на сборку мотоцикла.
 */
public record AssemblyOrder(
        String orderId,
        MotorcycleModel model,
        String color,
        List<Part> parts) {
}
