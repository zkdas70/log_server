package com.zkdas.log_server.database.entity.permission;

/**
 * Определение Java-перечисления, соответствующего PostgreSQL-типу 'permission_type'.
 */
public enum PermissionType {
    READ,
    WRITE,
    ADMIN;

    public String convert_to_db_column(){
        return this.name().toLowerCase();
    }

    public static PermissionType convert_from_db_column(String column){
        return PermissionType.valueOf(column.toUpperCase());
    }
}
