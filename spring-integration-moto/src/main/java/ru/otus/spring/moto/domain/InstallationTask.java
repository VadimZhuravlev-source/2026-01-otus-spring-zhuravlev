package ru.otus.spring.moto.domain;

/**
 * Одна монтажная операция: установить конкретную деталь.
 */
public record InstallationTask(
        String orderId,
        Part part) {
}
