package ru.otus.spring.moto.domain;

/**
 * Комплектующая из набора для сборки.
 */
public record Part(
        String partNumber,
        PartType type,
        String manufacturer,
        QualityGrade grade,
        boolean incomingInspectionPassed,
        double priceCny) {
}
