package ru.otus.spring.moto.domain;

import java.time.Instant;

/**
 * Мотоцикл, упакованный в транспортный ящик.
 */
public record CratedMotorcycle(
        TestedMotorcycle testedMotorcycle,
        String crateNumber,
        Instant packedAt) {
}
