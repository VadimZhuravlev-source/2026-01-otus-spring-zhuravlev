package ru.otus.spring.moto.domain;

/**
 * Качество комплектующей, определённое на входном контроле.
 */
public enum QualityGrade {

    A("A — отличное"),
    B("B — рабочее"),
    C("C — брак / требуется доработка");

    private final String title;

    QualityGrade(String title) {
        this.title = title;
    }

    public String title() {
        return title;
    }
}
