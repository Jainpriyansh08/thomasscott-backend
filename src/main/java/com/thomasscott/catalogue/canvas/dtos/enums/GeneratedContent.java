package com.thomasscott.catalogue.canvas.dtos.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum GeneratedContent {
    FREE_CREATION("freeCreation"),
    REFER_TO_ORIGIN("referToOrigin");
    private final String value;
    GeneratedContent(String value) { this.value = value; }
    @JsonValue public String getValue() { return value; }
} 