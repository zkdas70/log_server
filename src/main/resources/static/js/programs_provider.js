// programs_provider.js

export default class ProgramsDataProvider {
    constructor(request_client) {
        this._client = request_client;
        this._search_query = null; // Храним состояние поиска здесь
    }

    // Установка строки поиска.
    // Если query пустой или null — провайдер переключается в режим "все программы".
    set_search_query(query) {
        const trimmed = query ? query.trim() : '';
        this._search_query = trimmed.length > 0 ? trimmed : null;
    }

    // Единый интерфейс для таблицы
    fetch_data(limit, offset) {
        // Логика выбора API вынесена сюда (использование "лямбд" внутри метода)
        // Мы формируем параметры динамически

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