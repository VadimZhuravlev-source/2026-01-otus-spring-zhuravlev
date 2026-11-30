package ru.otus.spring.moto.domain;

import java.util.List;

/**
 * Комплект, закреплённый за конкретной сборочной линией.
 */
public record LineKit(
        String orderId,
        MotorcycleModel model,
        String color,
        String vin,
        String frameNumber,
        String assemblyLine,
        int engineCc,
        List<Part> parts) {
}
