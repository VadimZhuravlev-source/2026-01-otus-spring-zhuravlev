package ru.otus.spring.moto.domain;

/**
 * Итоговый протокол заводских испытаний.
 */
public record TestReport(
        boolean passed,
        boolean engineOk,
        boolean brakesOk,
        boolean lightsOk,
        int maxSpeedKmh,
        double powerHp,
        String comment) {
}
