package ru.otus.spring.moto.domain;

/**
 * Результат установки одной комплектующей.
 */
public record InstalledPart(
        String orderId,
        PartType type,
        String partNumber,
        String station,
        int laborMinutes,
        double priceCny) {
}
