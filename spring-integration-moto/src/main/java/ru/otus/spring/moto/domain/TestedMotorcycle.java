package ru.otus.spring.moto.domain;

/**
 * Мотоцикл, успешно прошедший заводские испытания.
 */
public record TestedMotorcycle(
        Motorcycle motorcycle,
        TestReport report) {
}
