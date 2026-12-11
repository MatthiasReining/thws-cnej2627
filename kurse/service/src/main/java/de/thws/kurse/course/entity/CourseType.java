package de.thws.kurse.course.entity;

import java.util.Arrays;
import java.util.Optional;

public enum CourseType {
    FWPM,
    HAUPTFACH;

    /// Kein Treffer für fehlende oder unbekannte Werte — die Validierung meldet das als Verstoß.
    public static Optional<CourseType> parse(String value) {
        return Arrays.stream(values())
                .filter(type -> type.name().equals(value))
                .findFirst();
    }

    public boolean isLimited() {
        return this == FWPM;
    }
}
