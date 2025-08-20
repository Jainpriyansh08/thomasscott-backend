package com.thomasscott.catalogue.security.entities;

import com.thomasscott.catalogue.security.enums.RoleEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoleEnumConverter implements AttributeConverter<RoleEnum, String> {
    @Override
    public String convertToDatabaseColumn(RoleEnum roleEnum) {
        return roleEnum != null ? roleEnum.toDatabaseValue() : null;
    }

    @Override
    public RoleEnum convertToEntityAttribute(String dbData) {
        return dbData != null ? RoleEnum.fromDatabaseValue(dbData) : null;
    }
} 