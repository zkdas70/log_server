/**
 * @fileoverview Класс-обертка для упрощения HTTP-запросов с использованием Fetch API.
 * Инкапсулирует базовый URL, заголовки по умолчанию и логику обработки ответов.
 */

export default class RequestClient {
    /**
     * Статусы HTTP, которые считаются успешными для API-ответов.
     * @type {number[]}
     * @private
     */
    SUCCESS_STATUS_CODES = [200, 201, 202, 204];

    /**
     * Создает экземпляр RequestClient.
     * @constructor
     * @param {string} base_url - Базовый URL, который будет использоваться для всех запросов (например, 'https://api.myapp.com/v1').
     * @param {Object} [default_headers={}] - Объект с заголовками, которые будут применены ко всем запросам (например, { 'Authorization': 'Bearer token' }).
     * Заголовок 'Content-Type': 'application/json' добавляется по умолчанию, если не переопределен.
     */
    constructor(base_url, default_headers = {}) {
        /**
         * Базовый URL API.
         * @type {string}
         * @private
         */
        this._base_url = base_url;

        /**
         * Заголовки, которые будут включены в каждый запрос.
         * @type {Object}
         * @private
         */
        this._default_headers = {
            'Content-Type': 'application/json',
            ...default_headers,
        };
    }

    // ---

    /**
     * Формирует полный URL с добавлением параметров запроса.
     * @private
     * @param {string} endpoint - Конечная точка API.
     * @param {Object} [params={}] - Объект параметров запроса (например, {limit: 10, page: 2}).
     * @returns {string} - Полный URL для запроса.
     */
    _build_url(endpoint, params = {}) {
        let final_url = `${this._base_url}${endpoint}`;
        const query_keys = Object.keys(params);

        if (query_keys.length > 0) {
            // Используем URLSearchParams для безопасного форматирования параметров
            const query_params = new URLSearchParams(params).toString();

            // Проверяем, содержит ли endpoint уже вопросительный знак
            const separator = endpoint.includes('?') ? '&' : '?';

            final_url = `${final_url}${separator}${query_params}`;
        }

        return final_url;
    }

    /**
     * Внутренний метод для выполнения fetch-запроса, обработки общих настроек и ошибок.
     * @private
     * @param url - Полный, сформированный URL для запроса.
     * @param {Object} options - Объект настроек, специфичных для fetch (method, body и т.д.).
     * @returns {Promise<Object|null>} - Промис, который разрешается объектом JSON ответа или null в случае 204 No Content.
     * @throws {Error} - Выбрасывает ошибку при неудачном HTTP-статусе или ошибке сети.
     */
    async _request(url, options) {

        try {
            const response = await fetch(url, {
                ...options,
                headers: {
                    ...this._default_headers,
                    ...options.headers, // Позволяет переопределить заголовки по умолчанию
                },
            });

            // 1. Проверка успешного статуса
            if (!this.SUCCESS_STATUS_CODES.includes(response.status)) {
                // Пытаемся получить детали ошибки, если они есть
                const error_text = await response.text();
                const error_message = `Ошибка HTTP: ${response.status} ${response.statusText}. 
                                       URL: ${url}. 
                                       Детали: ${error_text.substring(0, 250)}...`;
                throw new Error(error_message);
            }

            // 2. Обработка 204 No Content
            if (response.status === 204) {
                return null;
            }

            // 3. Парсинг JSON
            // Проверяем Content-Type, чтобы избежать ошибки парсинга, если пришел не-JSON
            const content_type = response.headers.get('Content-Type');
            if (content_type && content_type.includes('application/json')) {
                const result = await response.json();
                return result;
            } else {
                // Возвращаем чистый текст или null, если не JSON
                const text_result = await response.text();
                return text_result ? {raw_response: text_result} : null;
            }

        } catch (error) {
            // Ошибки сети или ошибки, выброшенные выше
            console.error(`Ошибка при выполнении запроса к ${url}:`, error.message);
            throw error;
        }
    }

    // ---
    // Методы публичного API
    // ---

    /**
     * Отправляет **POST** запрос для создания нового ресурса.
     * @param {string} endpoint - Конечная точка API.
     * @param {Object} data - JavaScript-объект, который будет преобразован в JSON и отправлен в теле запроса.
     * @param params  {Object}  [params={}] - Объект параметров запроса.
     * @returns {Promise<Object>} - Промис, который разрешается объектом созданного ресурса.
     * @example
     * // Пример использования
     * const new_user = await client.post('/users', { name: 'Alice', email: 'a@example.com' });
     */
    post(endpoint, data, params = {}) {
        const options = {
            method: 'POST',
            body: JSON.stringify(data),
        };
        return this._request(this._build_url(endpoint, params), options);
    }

    /**
     * Отправляет **GET** запрос для получения данных.
     * @param {string} endpoint - Конечная точка API (может включать параметры запроса, например, '/posts?limit=10').
     * @param params  {Object}  [params={}] - Объект параметров запроса.
     * @returns {Promise<Object>} - Промис, который разрешается объектом или массивом данных.
     * @example
     * // Пример использования
     * const user_list = await client.get('/users');
     */
    get(endpoint, params = {}) {
        const options = {
            method: 'GET',
        };
        return this._request(this._build_url(endpoint, params), options);
    }

    /**
     * Отправляет **PUT** запрос для полной замены ресурса.
     * @param {string} endpoint - Конечная точка ресурса (например, '/users/1').
     * @param params  {Object}  [params={}] - Объект параметров запроса.
     * @param {Object} data - Полный объект данных для замены.
     * @returns {Promise<Object>}
     */
    put(endpoint, data, params = {}) {
        const options = {
            method: 'PUT',
            body: JSON.stringify(data),
        };
        return this._request(this._build_url(endpoint, params), options);
    }

    /**
     * Отправляет **DELETE** запрос для удаления ресурса.
     * @param {string} endpoint - Конечная точка ресурса для удаления (например, '/users/1').
     * @param params  {Object}  [params={}] - Объект параметров запроса.
     * @returns {Promise<null>} - Промис, который разрешается null (обычно соответствует 204 No Content).
     */
    delete(endpoint, params = {}) {
        const options = {
            method: 'DELETE',
        };
        return this._request(this._build_url(endpoint, params), options);
    }
}

