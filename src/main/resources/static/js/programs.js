import RequestClient from './request_client.js';

class PagedTable {
    /**
     * @param {Object} dom_ids - Объект с ID элементов DOM
     * @param {Function} row_renderer - Функция (template_clone, item_data) -> void
     * @param {Function} data_fetcher - Функция (limit, offset, search_query) -> Promise<Array>
     * @param {number} initial_limit - Начальный лимит записей
     */
    constructor(dom_ids, row_renderer, data_fetcher, initial_limit = 100) {
        // DOM элементы
        this._container = document.getElementById(dom_ids.container_id);
        this._message = document.getElementById(dom_ids.message_id);
        this._next_btn = document.getElementById(dom_ids.next_btn_id);
        this._prev_btn = document.getElementById(dom_ids.prev_btn_id);
        this._template = document.getElementById(dom_ids.template_id);

        // Коллбеки (Стратегии)
        this._row_renderer = row_renderer;
        this._data_fetcher = data_fetcher;

        // Состояние
        this._offset = 0;
        this._limit = initial_limit;
        this._search_query = null;

        // Привязка контекста для обработчиков событий
        this._init_listeners();
    }

    // --- Public API ---

    // Загрузить данные (сброс к началу)
    reload() {
        this._offset = 0;
        this._fetch_and_render();
    }

    // Установить строку поиска и обновить
    search(query) {
        this._search_query = query.trim() === '' ? null : query.trim();
        this._offset = 0;
        this._fetch_and_render();
    }

    // Изменить лимит отображения
    set_limit(new_limit) {
        this._limit = parseInt(new_limit, 10);
        this._fetch_and_render();
    }

    // --- Private Logic ---

    _init_listeners() {
        if (this._next_btn) {
            this._next_btn.addEventListener('click', () => this._next_page());
        }
        if (this._prev_btn) {
            this._prev_btn.addEventListener('click', () => this._prev_page());
        }
    }

    _next_page() {
        this._offset += this._limit;
        this._fetch_and_render();
    }

    _prev_page() {
        this._offset -= this._limit;
        if (this._offset < 0) this._offset = 0;
        this._fetch_and_render();
    }

    _fetch_and_render() {
        // Вызов внешней функции для получения данных
        this._data_fetcher(this._limit, this._offset, this._search_query)
            .then(data => {
                this._render(data);
            })
            .catch(error => {
                console.error('Table Error:', error);
                this._show_empty_message(); // Или отдельная обработка ошибок
            });
    }

    _clear() {
        this._container.innerHTML = '';
    }

    _show_empty_message() {
        this._clear();
        this._message.classList.remove('d-none');
        this._update_buttons(0);
    }

    _hide_empty_message() {
        this._message.classList.add('d-none');
    }

    _render(items) {
        this._clear();

        if (!items || items.length === 0) {
            this._show_empty_message();
            return;
        }

        this._hide_empty_message();

        const fragment = document.createDocumentFragment();

        items.forEach(item => {
            const clone = this._template.content.cloneNode(true);
            // Делегируем заполнение данных внешнему рендереру
            this._row_renderer(clone, item);
            fragment.appendChild(clone);
        });

        this._container.appendChild(fragment);
        this._update_buttons(items.length);
    }

    _update_buttons(items_count) {
        // Кнопка "Назад"
        if (this._offset > 0) {
            this._prev_btn.classList.remove('d-none');
        } else {
            this._prev_btn.classList.add('d-none');
        }

        // Кнопка "Вперед"
        // Если пришло меньше элементов, чем лимит, значит это последняя страница
        if (items_count === this._limit) {
            this._next_btn.classList.remove('d-none');
        } else {
            this._next_btn.classList.add('d-none');
        }
    }
}


// --- Настройка специфики "Программ" ---

const CLIENT = new RequestClient('/api/view/programs/');

// 1. Вспомогательная функция для форматирования (Domain Logic)
function format_user_name(nick, name) {
    if (!nick || !nick.trim()) return 'нет';
    if (!name || !name.trim()) return nick;
    return `${nick} (${name})`;
}

// 2. Стратегия рендеринга строки (View Logic)
const PROGRAM_RENDERER = (clone, program) => {
    clone.querySelector('.program-id').textContent = program.id;
    clone.querySelector('.program-name').textContent = program.program_name;

    clone.querySelector('.program-responsible').textContent =
        format_user_name(program.author_nickname, program.author_full_name);

    clone.querySelector('.program-author').textContent =
        format_user_name(program.responsible_nickname, program.responsible_full_name);

    clone.querySelector('.program-logs-link').href = `/logs/${program.id}/0/100`;
};

// 3. Стратегия получения данных (Data Logic / Lambdas)
// Здесь реализуется логика "генерации строки" запроса
const PROGRAM_FETCHER = (limit, offset, search_query) => {
    // Если есть поисковый запрос, используем один endpoint, если нет — другой
    if (search_query) {
        return CLIENT.post(`find_programs/${search_query}`, {
            'limit': limit,
            'offset': offset
        });
    } else {
        return CLIENT.post('get_programs', {
            'limit': limit,
            'offset': offset
        });
    }
};

// --- Инициализация ---

// Создаем экземпляр таблицы
const programs_table = new PagedTable(
    {
        container_id: 'programs-container',
        message_id: 'no_programs_message',
        next_btn_id: 'btn_next_page',
        prev_btn_id: 'btn_prev_page',
        template_id: 'program-row-template'
    },
    PROGRAM_RENDERER,
    PROGRAM_FETCHER,
    100 // initial limit
);

// Первая загрузка
programs_table.reload();

// --- Привязка внешних контролов управления ---

document.getElementById('btn_search_programs')
    .addEventListener('click', () => {
        const val = document.getElementById('search_program_name').value;
        programs_table.search(val);
    });

document.getElementById('btn_search_cancel')
    .addEventListener('click', () => {
        document.getElementById('search_program_name').value = '';
        programs_table.search(''); // Пустая строка сбросит поиск
    });

document.getElementById('search_program_name')
    .addEventListener('keyup', event => {
        if (event.key === 'Enter') {
            programs_table.search(event.target.value);
        }
    });

document.getElementById('programs_limit')
    .addEventListener('change', event => {
        programs_table.set_limit(event.target.value);
    });