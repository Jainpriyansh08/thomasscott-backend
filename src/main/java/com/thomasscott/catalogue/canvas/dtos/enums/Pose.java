package com.thomasscott.catalogue.canvas.dtos.enums;

import com.fasterxml.jackson.annotation.JsonValue;

public enum Pose {
    ORIGINAL_IMAGE_POSE("originalImagePose"),
    FREE_POSE("freePose");
    private final String value;
    Pose(String value) { this.value = value; }
    @JsonValue public String getValue() { return value; }
} 
