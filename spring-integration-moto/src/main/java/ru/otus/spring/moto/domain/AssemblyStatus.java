package ru.otus.spring.moto.domain;

/**
 * Итоговый статус заказа на сборку.
 */
public enum AssemblyStatus {

    REJECTED("Отклонён на входном контроле"),
    READY_FOR_SHIPMENT("Готов к отгрузке");

    private final String title;

    AssemblyStatus(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
