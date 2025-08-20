package com.thomasscott.catalogue.security.enums;

public enum RoleEnum {
    ADMIN,
    CREATOR,
    LISTER;

    public String toDatabaseValue() {
        return "ROLE_" + this.name();
    }

    public static RoleEnum fromDatabaseValue(String dbValue) {
        return RoleEnum.valueOf(dbValue.replace("ROLE_", ""));
    }
}
