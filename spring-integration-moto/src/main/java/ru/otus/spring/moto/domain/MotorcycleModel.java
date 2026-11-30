package ru.otus.spring.moto.domain;

/**
 * Модели эндуро, которые собираются на заводе.
 */
public enum MotorcycleModel {

    ENDURO_250("Эндуро 250", 250, "Линия A"),
    ENDURO_300("Эндуро 300", 300, "Линия B"),
    ENDURO_450("Эндуро 450", 450, "Линия C");

    private final String title;
    private final int engineCc;
    private final String assemblyLine;

    MotorcycleModel(String title, int engineCc, String assemblyLine) {
        this.title = title;
        this.engineCc = engineCc;
        this.assemblyLine = assemblyLine;
    }

    public String title() {
        return title;
    }

    public int engineCc() {
        return engineCc;
    }

    public String assemblyLine() {
        return assemblyLine;
    }
}
