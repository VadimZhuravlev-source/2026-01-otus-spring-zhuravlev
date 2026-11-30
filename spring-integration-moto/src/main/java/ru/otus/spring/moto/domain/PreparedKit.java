package ru.otus.spring.moto.domain;

import java.util.List;

/**
 * Комплект, подготовленный к сборке: рама окрашена, детали разложены по операциям.
 */
public record PreparedKit(
        String orderId,
        MotorcycleModel model,
        String color,
        String vin,
        String frameNumber,
        List<Part> parts,
        String note) {
}
