package ru.otus.spring.moto.config;

/**
 * Имена каналов, используемых в процессе сборки.
 */
public final class MotoChannels {

    /** Входной канал: заказы на сборку из MessagingGateway. */
    public static final String ASSEMBLY_ORDERS = "assemblyOrdersChannel";

    /** Канал аудита (publish-subscribe): аудит и статистика получают копию сообщения. */
    public static final String AUDIT = "assemblyAuditChannel";

    /** Канал для заказов с некомплектным или бракованным набором деталей. */
    public static final String REWORK = "reworkChannel";

    private MotoChannels() {
    }
}
