package com.zkdas.log_server.database.utils;

public final class MaskTransformer {
    private MaskTransformer() {}

    public static String convert_to_SQL_mask(String mask) {
        // преобразование стандартных масок в SQL
        String sql_mask = mask
                .replace("*", "%")
                .replace("?", "_");

        // добавление маски для поиска по подстроке, если пользователь не указал их явно
        if (!sql_mask.contains("%") && !sql_mask.contains("_")) {
            sql_mask = String.format("%%%s%%", mask);
        }

        return sql_mask;
    }
}
