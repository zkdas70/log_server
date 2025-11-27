// programs_provider.js

export default class ProgramsDataProvider {
    /**
     * Провайдер данных программ.
     *
     * Класс инкапсулирует единую логику взаимодействия с API, поддерживает
     * два режима выборки:
     * - получение полного списка программ;
     * - поиск программ по строке.
     *
     * Внешняя таблица (PagedTable) вызывает метод fetch_data(limit, offset),
     * а провайдер сам решает, какой API-метод использовать в зависимости
     * от текущего состояния строки поиска.
     *
     * @param {Object} request_client
     *    Клиент, предоставляющий метод post(url, payload): Promise<any>.
     *    Ожидается, что он возвращает Promise, резолвящий массив данных.
     */
    constructor(request_client) {
        /**
         * Внутренний HTTP-клиент, через который выполняются запросы.
         * @type {Object}
         */
        this._client = request_client;

        /**
         * Текущая поисковая строка.
         * Если null — активен режим получения полного списка.
         * Значение формируется методом set_search_query().
         * @type {string|null}
         */
        this._search_query = null;
    }

    /**
     * Устанавливает поисковый запрос.
     *
     * Правила обработки:
     * - пустая или null-строка переводит провайдер в режим полного списка;
     * - непустая строка используется для поиска;
     * - строка предварительно очищается trim();
     *
     * @param {string|null} query — поисковый текст.
     * @returns {void}
     */
    set_search_query(query) {
        const trimmed = query ? query.trim() : '';
        this._search_query = trimmed.length > 0 ? trimmed : null;
    }

    /**
     * Унифицированный интерфейс получения данных.
     *
     * Ожидается, что таблица (PagedTable) вызывает этот метод при
     * каждом запросе данных. Провайдер сам выбирает нужный API-endpoint.
     *
     * Логика:
     * - если есть _search_query — вызывается API поиска: find_programs/{query};
     * - иначе вызывается API получения полного списка: get_programs;
     * - limit и offset передаются в теле POST-запроса.
     *
     * @param {number} limit — максимальное число элементов на страницу.
     * @param {number} offset — смещение относительно начала.
     * @returns {Promise<any>} Promise, резолвящий массив программ.
     */
    fetch_data(limit, offset) {
        let endpoint;
        const payload = {
            'limit': limit,
            'offset': offset
        };

        if (this._search_query) {
            // Режим поиска
            endpoint = `find_programs/${this._search_query}`;
        } else {
            // Режим просмотра всех
            endpoint = 'get_programs';
        }

        return this._client.post(endpoint, payload);
    }
}