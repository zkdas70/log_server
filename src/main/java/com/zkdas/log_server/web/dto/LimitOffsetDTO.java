package com.zkdas.log_server.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

/**
 * DTO для передачи параметров постраничной выборки.
 * <p>
 * Используется для получения данных с ограничением количества записей
 * ({@code limit}) и смещением относительно начала списка ({@code offset}).
 * <p>
 * Поддерживает автоматическую сериализацию и десериализацию из/в JSON
 * через аннотации {@link JsonProperty}.
 * Пример JSON-запроса:
 * <pre>
 * {
 *   "limit": 20,
 *   "offset": 40
 * }
 * </pre>
 */
public class LimitOffsetDTO {
    /**
     * Максимальное количество возвращаемых записей.
     * <br>
     * Значение должно быть в диапазоне от 10 до 1_000.
     */
    @Min(10)
    @Max(1_000)
    @JsonProperty("limit")
    private int _limit;
    /**
     * Смещение относительно начала выборки.
     * <p>
     * Не может быть отрицательным.
     */
    @Min(0)
    @JsonProperty("offset")
    private int _offset;

    /**
     * Возвращает максимальное количество возвращаемых записей.
     *
     * @return значение параметра limit
     */
    @JsonProperty("limit")
    public int get_limit() {
        return this._limit;
    }

    /**
     * Возвращает смещение относительно начала выборки.
     *
     * @return значение параметра offset
     */
    @JsonProperty("offset")
    public int get_offset() {
        return this._offset;
    }

    /**
     * Устанавливает максимальное количество возвращаемых записей.
     *
     * @param limit значение параметра limit
     */
    @JsonProperty("limit")
    public void set_limit(int limit) {
        this._limit = limit;
    }

    /**
     * Устанавливает смещение относительно начала выборки.
     *
     * @param offset значение параметра offset
     */
    @JsonProperty("offset")
    public void set_offset(int offset) {
        this._offset = offset;
    }
}
