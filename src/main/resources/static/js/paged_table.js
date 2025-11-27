// paged_table.js

export default class PagedTable {
    /**
     * @param {Object} dom_ids - ID элементов {container, message, next_btn, prev_btn, template}
     * @param {Object} data_provider - Объект с методом fetch_data(limit, offset)
     * @param {Function} row_renderer - Лямбда (template_node, data_item) => void
     */
    constructor(dom_ids, data_provider, row_renderer) {
        this._container = document.getElementById(dom_ids.container);
        this._message = document.getElementById(dom_ids.message);
        this._next_btn = document.getElementById(dom_ids.next_btn);
        this._prev_btn = document.getElementById(dom_ids.prev_btn);
        this._template = document.getElementById(dom_ids.template);

        // Зависимости
        this._provider = data_provider;
        this._render_row_callback = row_renderer;

        // Внутреннее состояние
        this._current_offset = 0;
        this._current_limit = 100;

        this._init_controls();
    }

    // --- Public API ---

    // Основной метод загрузки. Вызывается извне, когда нужно обновить таблицу.
    // Таблица просто берет текущий offset и просит данные у провайдера.
    load() {
        this._set_loading_state(true);

        this._provider.fetch_data(this._current_limit, this._current_offset)
            .then(data => {
                this._render(data);
                this._set_loading_state(false);
            })
            .catch(error => {
                console.error('Table load error:', error);
                this._show_empty_message();
                this._set_loading_state(false);
            });
    }

    // Явный сброс пагинации в начало (вызывается извне при смене фильтров поиска)
    reset_pagination() {
        this._current_offset = 0;
    }

    set_limit(new_limit) {
        this._current_limit = parseInt(new_limit, 10);
        // При смене лимита логично сбросить оффсет, но это можно вынести и наружу
        this._current_offset = 0;
        this.load();
    }

    // --- Private Methods ---

    _init_controls() {
        if (this._next_btn) {
            this._next_btn.addEventListener('click', () => {
                this._current_offset += this._current_limit;
                this.load();
            });
        }
        if (this._prev_btn) {
            this._prev_btn.addEventListener('click', () => {
                this._current_offset -= this._current_limit;
                if (this._current_offset < 0) this._current_offset = 0;
                this.load();
            });
        }
    }

    _render(items) {
        this._container.innerHTML = '';

        if (!items || items.length === 0) {
            this._show_empty_message();
            return;
        }

        this._hide_empty_message();
        const fragment = document.createDocumentFragment();

        items.forEach(item => {
            const clone = this._template.content.cloneNode(true);
            this._render_row_callback(clone, item);
            fragment.appendChild(clone);
        });

        this._container.appendChild(fragment);
        this._update_buttons_visibility(items.length);
    }

    _update_buttons_visibility(items_count) {
        // Логика кнопок зависит только от данных и лимита
        if (this._current_offset > 0) {
            this._prev_btn.classList.remove('d-none');
        } else {
            this._prev_btn.classList.add('d-none');
        }

        if (items_count === this._current_limit) {
            this._next_btn.classList.remove('d-none');
        } else {
            this._next_btn.classList.add('d-none');
        }
    }

    _show_empty_message() {
        this._container.innerHTML = '';
        this._message.classList.remove('d-none');
        this._next_btn.classList.add('d-none');
        this._prev_btn.classList.add('d-none');
    }

    _hide_empty_message() {
        this._message.classList.add('d-none');
    }

    _set_loading_state(is_loading) {
        // Опционально: можно блокировать кнопки во время загрузки
        if(this._next_btn) this._next_btn.disabled = is_loading;
        if(this._prev_btn) this._prev_btn.disabled = is_loading;
    }
}