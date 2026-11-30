package ru.otus.spring.moto.domain;

/**
 * Сессия испытаний: мотоцикл и накопленный чек-лист проверок.
 */
public record TestSession(
        Motorcycle motorcycle,
        TestChecklist checklist) {
}
