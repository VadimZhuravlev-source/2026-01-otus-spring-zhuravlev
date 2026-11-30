package ru.otus.spring.moto.domain;

/**
 * Результаты отдельных проверок на испытательном стенде.
 */
public record TestChecklist(
        boolean engineOk,
        boolean brakesOk,
        boolean lightsOk,
        int maxSpeedKmh,
        double powerHp) {
}
