package com.zkdas.log_server.database.utils;

import com.zkdas.log_server.database.entity.PermissionType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Конвертер для корректного сопоставления Java Enum (заглавные буквы)
* с нативным PostgreSQL Enum (строчные буквы).
        */
@Converter(autoApply = true)
public class PermissionTypeConverter implements AttributeConverter<PermissionType, String> {

    @Override
    public String convertToDatabaseColumn(PermissionType attribute) {
        if (attribute == null) {
            return null;
        }
        // Преобразование Java Enum name (например, "READ") в строчный формат для PostgreSQL (например, "read")
        return attribute.name().toLowerCase();
    }

    @Override
    public PermissionType convertToEntityAttribute(String db_data) {
        if (db_data == null) {
            return null;
        }
        // Преобразование строкового формата из БД (например, "read") обратно в Java Enum (например, READ)
        return PermissionType.valueOf(db_data.toUpperCase());

    }
}
