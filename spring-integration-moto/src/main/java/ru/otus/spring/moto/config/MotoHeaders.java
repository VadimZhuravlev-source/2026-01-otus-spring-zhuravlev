package ru.otus.spring.moto.config;

/**
 * Заголовки сообщений, которые переносят контекст заказа через split/aggregate.
 */
public final class MotoHeaders {

    /** Идентификатор заказа, он же ключ корреляции при агрегации. */
    public static final String ORDER_ID = "motoOrderId";

    public static final String MODEL = "motoModel";
    public static final String COLOR = "motoColor";
    public static final String VIN = "motoVin";
    public static final String FRAME_NUMBER = "motoFrameNumber";
    public static final String ASSEMBLY_LINE = "motoAssemblyLine";
    public static final String ENGINE_CC = "motoEngineCc";

    private MotoHeaders() {
    }
}
