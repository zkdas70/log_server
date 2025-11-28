import RequestClient from './request_client.js';
import PagedTable from './paged_table.js';

/**
 * @description Вспомогательная функция для создания полезной нагрузки для поиска.
 * @param {number} limit - Максимальное количество элементов для возврата.
 * @param {number} offset - Смещение для пагинации.
 * @param {string|null} search_query - Строка поиска (если null, поиск не активен).
 * @returns {Object} Объект полезной нагрузки для POST-запроса.
 */
function payload_search_creator(limit, offset, search_query){
    return  {
        'limit': limit,
        'offset': offset,
        'search_query': search_query,
    };
}

/**
 * @description Карта конфигураций для различных режимов поиска.
 * Ключ — это имя режима (state), значение — конфигурация (url, payload_creator, about).
 */
const global_state_map = {
    'logger-name':{
        url: 'by-logger-name',
        payload_creator: payload_search_creator,
        about: 'Поиск по полному или частичному имени логгера.'
    },
    'filename-mask':{
        url: 'by-filename-mask',
        payload_creator: payload_search_creator,
        about: 'Поиск по маске имени исходного файла.'
    },
    'method-name-mask':{
        url: 'by-method-name-mask',
        payload_creator: payload_search_creator,
        about: 'Поиск по маске имени метода/функции.'
    },
    'message-mask':{
        url: 'by-message-mask',
        payload_creator: payload_search_creator,
        about: 'Поиск по маске текста сообщения лога.'
    },
    'json-param-mask':{
        url: 'by-json-param-mask',
        payload_creator: payload_search_creator,
        about: 'Поиск по значению внутри JSON-параметров лога.'
    },
    'id':{
        url: 'all', // Конечная точка для получения всего списка без поиска
        payload_creator: (limit, offset, search_query) => {
            return  {
                'limit': limit,
                'offset': offset,
            };
        },
        about: 'Отображение всех логов в хронологическом порядке.'
    },
}

/**
 * @description Карта соответствия уровней логов и классов стилизации Bootstrap.
 */
const LOG_LEVEL_CLASSES = {
    'ERROR': 'bg-danger',
    'FATAL': 'bg-danger',
    'WARN': 'bg-warning text-dark',
    'INFO': 'bg-info text-dark',
    'DEBUG': 'bg-secondary',
    'TRACE': 'bg-light text-dark',
    'DEFAULT': 'bg-primary'
};

/**
 * @description Класс-провайдер данных, который инкапсулирует логику поиска и состояния.
 */
export class MapDataProvider {

    constructor(request_client, state_map, state) {
        /** @type {RequestClient} */
        this._client = request_client;
        /** @type {Object} */
        this._state_map = state_map;
        /** @type {string|null} */
        this._search_query = null;
        /** @type {string} */
        this._state = state
    }

    /**
     * @description Устанавливает поисковый запрос. Если строка пуста, запрос сбрасывается в null.
     * @param {string} query - Новая поисковая строка.
     */
    set_search_query(query) {
        const trimmed = query ? query.trim() : '';
        this._search_query = trimmed.length > 0 ? trimmed : null;
    }

    /**
     * @description Устанавливает текущий режим поиска (ключ из global_state_map).
     * @param {string} state - Новый режим.
     */
    set_state(state) {
        this._state = state
    }

    /**
     * @description Запрашивает данные с учетом текущего режима поиска (state) и запроса.
     * @param {number} limit - Лимит.
     * @param {number} offset - Смещение.
     * @returns {Promise<Object>} Результат HTTP-запроса.
     */
    fetch_data(limit, offset) {
        // Получение конфигурации для текущего состояния (режима поиска)
        const state_config = this._state_map[this._state];
        // URL-сегмент для конечной точки
        const endpoint = state_config.url;
        // Создание полезной нагрузки с учетом лимита, смещения и поискового запроса
        const payload = state_config.payload_creator(limit, offset, this._search_query);

        // Отправка POST-запроса на соответствующую конечную точку
        return this._client.post(endpoint, payload);
    }
}


// --- Инициализация и настройки ---

// Получение ID текущей программы из скрытого элемента (предполагаем наличие)
const group_el = document.getElementById('program_id_getter');
const group_id = (group_el && group_el.value) || (group_el && group_el.textContent) || 'default_app_id';

// DOM-элементы управления
const search_log_text_el = document.getElementById('search_log_text');
const search_mode_toolbar_el = document.getElementById('search_mode_toolbar');
const search_type_description_el = document.getElementById('search_type_description');
const logs_limit_select = document.getElementById('logs_limit');
const btn_search_logs = document.getElementById('btn_search_logs');
const btn_search_cancel = document.getElementById('btn_search_cancel');


// Инициализация HTTP-клиента и провайдера данных
const api_client = new RequestClient(`/api/view/search_logs/${group_id}/`);
// Изначальное состояние — просмотр всех логов ('id' - по умолчанию)
const data_provider = new MapDataProvider(api_client, global_state_map, 'id')


/**
 * @description Лямбда отрисовки одной строки (передается в PagedTable).
 * @param {Node} clone - Клонированный узел строки шаблона.
 * @param {Object} log - Объект данных лога.
 */
const row_renderer = (clone, log) => {
    // Временная заглушка для корректного отображения даты
    clone.querySelector('.log-timestamp').textContent = new Date(log.timestamp ).toLocaleString("ru-RU", {
        year: "numeric",
        month: "2-digit",
        day: "2-digit",
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
    });

    const level_badge = clone.querySelector('.log-level-badge');
    const level = (log.level || 'INFO').toUpperCase();
    const level_class = LOG_LEVEL_CLASSES[level] || LOG_LEVEL_CLASSES['DEFAULT'];

    level_badge.textContent = log.level;
    // Добавление класса bg-* и rounded-pill для стилизации бейджа
    level_class.split(' ').forEach(c => level_badge.classList.add(c));
    level_badge.classList.add('rounded-pill');

    clone.querySelector('.log-logger-name').textContent = log.logger_name;

    clone.querySelector('.log-message').textContent = log.message;

    // Корректировка селектора: использование класса .log-source
    clone.querySelector('.log-source').textContent = `${log.filename || '-'} - ${log.line_number || '-'} - ${log.method_name || '-'}`;

    // TODO: Добавить обработчик клика для кнопки "Детали"
};

// Создание таблицы
const programs_table = new PagedTable(
    {
        container: 'logs_container',
        message: 'no_logs_message',
        next_btn: 'btn_next_page',
        prev_btn: 'btn_prev_page',
        template: 'log-row-template'
    },
    data_provider,
    row_renderer
);

// --- Обработчики событий (Controller Logic) ---


/**
 * @description Получает текущий выбранный режим поиска из радио-кнопок.
 * @returns {string} Значение (value) выбранной радио-кнопки.
 */
function get_current_search_mode() {
    if (!search_mode_toolbar_el) {

        // Если ни один режим не выбран, принудительная установка 'message-mask' как дефолт
        data_provider.set_state('message-mask');

        // Визуальный выбор radio button для 'message-mask'
        const default_mode_radio = document.getElementById('mode_message_mask');
        if (default_mode_radio) {
            default_mode_radio.checked = true;
            update_search_description('message-mask');
        }
    }

    const checked_radio = search_mode_toolbar_el.querySelector('input[name="search_mode_radio"]:checked');
    return checked_radio ? checked_radio.value : null;
}

/**
 * @description Обновляет описание выбранного режима поиска на UI.
 * @param {string} mode - Текущий режим поиска.
 */
function update_search_description(mode) {
    const mode_info = global_state_map[mode];
    search_type_description_el.textContent = mode_info ? mode_info.about : 'Выберите режим поиска.';
}

/**
 * @description Обрабатывает изменение режима поиска через радио-кнопки.
 * @param {Event} event - Событие.
 */
function handle_search_mode_change(event) {
    if (event.target.matches('input[name="search_mode_radio"]')) {
        const new_state = event.target.value;
        data_provider.set_state(new_state);
        update_search_description(new_state);

        // если поле поиска не пусто, сразу запуск поиска
        if (search_log_text_el && search_log_text_el.value.trim().length > 0) {
            perform_search();
        }
    }
}

/**
 * @description Выполняет поиск по текущему запросу и режиму.
 */
function perform_search() {
    const query = search_log_text_el.value;

    if (!query.trim()) {
        // Если поле пустое, сброс поиска и возвращаемся к полному списку
        cancel_search();
        return;
    }

    // перед запросом считывание актуального режима поиска из ui
    const current_mode = get_current_search_mode();

    data_provider.set_state(current_mode);


    data_provider.set_search_query(query);

    // Сброс пагинации и запуск загрузки
    programs_table.reset_pagination();
    programs_table.load();
    }


/**
 * @description Отменяет поиск и возвращается к общему списку логов.
 */
function cancel_search() {
    // Очистка поля ввода
    search_log_text_el.value = '';

    data_provider.set_search_query(null);
    data_provider.set_state('id');

    // сброс пагинации и запуск загрузки
    programs_table.reset_pagination();
    programs_table.load();
}

/**
 * @description Обрабатывает изменение лимита строк в таблице.
 */
function handle_limit_change() {
    const new_limit = logs_limit_select.value;
    programs_table.set_limit(new_limit);
}


// --- Привязка обработчиков ---

// Инициализация описания по умолчанию
update_search_description(data_provider._state);

//  Поиск и отмена
btn_search_logs.addEventListener('click', perform_search);
btn_search_cancel.addEventListener('click', cancel_search);
// Нажатие Enter в поле поиска
search_log_text_el.addEventListener('keypress', (e) => {
    if (e.key === 'Enter') {
        e.preventDefault();
        perform_search();
    }
});


//  Смена режима поиска
search_mode_toolbar_el.addEventListener('change', handle_search_mode_change);

// Смена лимита
logs_limit_select.addEventListener('change', handle_limit_change);

// Начальная загрузка таблицы
programs_table.load();