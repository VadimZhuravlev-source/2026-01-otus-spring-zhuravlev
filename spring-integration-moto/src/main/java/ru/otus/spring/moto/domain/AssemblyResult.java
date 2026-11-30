package ru.otus.spring.moto.domain;

import java.time.Instant;
import java.util.List;

/**
 * Результат, который получает вызывающий код из MessagingGateway.
 */
public record AssemblyResult(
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
        TestReport testReport,
        String crateNumber,
        AssemblyStatus status,
        String note,
        Instant finishedAt) {

    /**
     * Заказ отклонён на входном контроле.
     */
    public static AssemblyResult rejected(AssemblyOrder order, String reason) {
        return new AssemblyResult(
                order.orderId(),
                order.model(),
                order.color(),
                null,
                null,
                null,
                0,
                List.of(),
                0,
                0.0,
                null,
                null,
                AssemblyStatus.REJECTED,
                reason,
                Instant.now());
    }

    /**
     * Успешно собранный и упакованный мотоцикл.
     */
    public static AssemblyResult from(CratedMotorcycle crated) {
        TestedMotorcycle tested = crated.testedMotorcycle();
        Motorcycle motorcycle = tested.motorcycle();

        return new AssemblyResult(
                motorcycle.orderId(),
                motorcycle.model(),
                motorcycle.color(),
                motorcycle.vin(),
                motorcycle.frameNumber(),
                motorcycle.assemblyLine(),
                motorcycle.engineCc(),
                motorcycle.installedParts(),
                motorcycle.totalLaborMinutes(),
                motorcycle.partsCostCny(),
                tested.report(),
                crated.crateNumber(),
                AssemblyStatus.READY_FOR_SHIPMENT,
                "Сборка завершена, испытания пройдены, мотоцикл упакован",
                crated.packedAt());
    }
}
