package ru.otus.spring.moto.domain;

/**
 * Типы комплектующих и операции, на которых они устанавливаются.
 */
public enum PartType {

    FRAME("Рама", "Сварочно-покрасочный участок", 15),
    ENGINE("Двигатель", "Моторный участок", 90),
    FRONT_FORK("Передняя вилка", "Участок подвески", 35),
    REAR_SHOCK("Задний амортизатор", "Участок подвески", 20),
    WHEEL_SET("Колёса в сборе", "Участок колёс", 30),
    BRAKE_SYSTEM("Тормозная система", "Участок тормозов", 40),
    ELECTRICS("Электрика и приборы", "Электроучасток", 60),
    PLASTICS("Пластик и графика", "Участок пластика", 25),
    EXHAUST("Выхлопная система", "Слесарный участок", 20),
    CHAIN_KIT("Цепь и звёзды", "Слесарный участок", 15);

    private final String title;
    private final String station;
    private final int laborMinutes;

    PartType(String title, String station, int laborMinutes) {
        this.title = title;
        this.station = station;
        this.laborMinutes = laborMinutes;
    }

    public String title() {
        return title;
    }

    public String station() {
        return station;
    }

    public int laborMinutes() {
        return laborMinutes;
    }
}
