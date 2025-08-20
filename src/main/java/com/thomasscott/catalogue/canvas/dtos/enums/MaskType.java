package com.thomasscott.catalogue.canvas.dtos.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum MaskType {
    AUTO_APPAREL_SEGMENT("autoApparelSegment"),
    AUTO_SUBJECT_SEGMENT("autoSubjectSegment"),
    AUTO_HUMAN_SEGMENT("autoHumanSegment");
    private final String value;
    MaskType(String value) { this.value = value; }
    @JsonValue public String getValue() { return value; }
} 