package com.thomasscott.catalogue.core.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum Gender {
    MEN("Men"),
    WOMEN("Women"),
    KIDS_BOYS("Kids - Boys"),
    KIDS_GIRLS("Kids - Girls");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    @JsonValue
    public String getLabel() {
        return label;
    }

    @JsonCreator
    public static Gender fromLabel(String label) {
        for (Gender g : Gender.values()) {
            if (g.label.equalsIgnoreCase(label)) {
                return g;
            }
        }
        throw new IllegalArgumentException("Unknown gender: " + label);
    }
}
