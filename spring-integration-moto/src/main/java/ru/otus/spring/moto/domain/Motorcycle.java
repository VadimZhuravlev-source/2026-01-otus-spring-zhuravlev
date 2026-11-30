package ru.otus.spring.moto.domain;

import java.time.Instant;
import java.util.List;

/**
 * Собранный мотоцикл до заводских испытаний.
 */
public record Motorcycle(
        String orderId,
        MotorcycleModel model,
        String color,
        String vin,
        String frameNumber,
        String assemblyLine,
        int engineCc,
        List<InstalledPart> installedParts,
        int totalLaborMinutes,
        double partsCostCny,
        Instant assembledAt) {
}
