import RequestClient from './request_client.js';
import PagedTable from './paged_table.js';

export default class MapDataProvider {


    constructor(request_client, state_map, state) {
        /**
         * Внутренний HTTP-клиент, через который выполняются запросы.
         * @type {RequestClient}
         */
        this._client = request_client;

        /**
         * @type {Map<String, Object>}
         */
        this._state_map = state_map;

        /**
         * Текущая поисковая строка.
         * Если null — активен режим получения полного списка.
         * Значение формируется методом set_search_query().
         * @type {string|null}
         */
        this._search_query = null;


        this._state = state
    }

    set_search_query(query) {
        const trimmed = query ? query.trim() : '';
        this._search_query = trimmed.length > 0 ? trimmed : null;
    }

    set_state(state) {
        this._state = state
    }


    fetch_data(limit, offset) {
        return this._client.post('', this._state_map[this._state].payload_creator(limit, offset, this._search_query));
    }
}

function payload_search_creator(limit, offset, search_query){
    return  {
        'limit': limit,
        'offset': offset,
        'search_query': search_query,
    };
}


const global_state_map = {
    'logger-name':{
        url: 'by-logger-name',
        payload_creator: payload_search_creator,
        about: 'В данном режиме поиск по осуществляется по '
    },
    'filename-mask':{
        url: 'by-filename-mask',
        payload_creator: payload_search_creator,
        about: 'В данном режиме поиск по осуществляется по '
    },
    'method-name-mask':{
        url: 'by-method-name-mask',
        payload_creator: payload_search_creator,
        about: 'В данном режиме поиск по осуществляется по '
    },
    'message-mask':{
        url: 'by-message-mask',
        payload_creator: payload_search_creator,
        about: 'В данном режиме поиск по осуществляется по '
    },
    'json-param-mask':{
        url: 'by-json-param-mask',
        payload_creator: payload_search_creator,
        about: 'В данном режиме поиск по осуществляется по '
    },
    'id':{
        url: 'all',
        payload_creator: (limit, offset, search_query) => {
            return  {
                'limit': limit,
                'offset': offset,
            };
        },
        about: 'В данном режиме поиск по осуществляется по '
    },
}

// получение id текущей программы
const group_el = document.getElementById('program_id_getter');
const group_id = group_el.value || group_el.textContent;

const api_client = new RequestClient(`/api/view/search_logs/${group_id}/`);
const data_provider = new MapDataProvider(api_client, global_state_map, 'id')

// Лямбда отрисовки одной строки (передается в таблицу)
const row_renderer = (clone, log) => {
    clone.querySelector('.log-timestamp').textContent = log.date;
    clone.querySelector('.log-level-badge').textContent = log.level;

    clone.querySelector('.log-logger-name').textContent = log.logger_name;

    clone.querySelector('.log-message').textContent = log.message;

    clone.querySelector('log-source').textContent = `${log.filename} - ${log.line_number} - ${log.method_name}`;
};

//  Создание таблицы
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

function perform_search() {
    const query = document.getElementById('search_program_name').value;

    data_provider.set_search_query(query);
    data_provider.set_state() // надо брать из выбранного состояния

    programs_table.reset_pagination();
    programs_table.load();
}

function cancel_search() {
    document.getElementById('search_program_name').value = '';

    data_provider.set_search_query(null);
    data_provider.set_state('id');

    programs_table.reset_pagination();
    programs_table.load();
}
