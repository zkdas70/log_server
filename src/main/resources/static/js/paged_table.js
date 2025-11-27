// paged_table.js

export default class PagedTable {
    /**
     * Класс обеспечивает универсальную логику постраничного вывода табличных данных.
     *
     * Основная задача — запрашивать данные у переданного провайдера, рендерить строки
     * по шаблону и управлять навигационными кнопками. Класс не знает структуры данных
     * и не вмешивается в логику фильтрации — он работает только с лимитом, оффсетом
     * и отрисовкой строк через внешний callback.
     *
     * @param {Object} dom_ids
     *    Объект с ID целевых DOM-узлов:
     *    - container: ID контейнера таблицы, куда будут добавляться строки.
     *    - message: ID элемента, отображающего сообщение об отсутствии данных.
     *    - next_btn: ID кнопки переключения на следующую страницу.
     *    - prev_btn: ID кнопки переключения на предыдущую страницу.
     *    - template: ID <template>, используемого для генерации строки.
     *
     * @param {Object} data_provider
     *    Объект, обязанный предоставлять метод:
     *    - fetch_data(limit, offset): Promise<Array<any>>
     *      Метод должен вернуть Promise, резолвящий массив данных.
     *
     * @param {Function} row_renderer
     *    Лямбда вида: (template_node, data_item) => void
     *    Используется для заполнения DOM-узла строки значениями.
     *    На вход получает клонированный template_node и конкретный объект данных.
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


    /**
     * Загружает данные для текущей страницы.
     *
     * Метод:
     * - включает состояние загрузки (блокирует кнопки);
     * - вызывает fetch_data(limit, offset) у провайдера;
     * - в случае успеха вызывает рендер;
     * - в случае ошибки — отображает пустое сообщение.
     *
     * Используется как внешним кодом, так и внутренними обработчиками кнопок.
     *
     * @returns {void}
     */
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

    /**
     * Сбрасывает пагинацию на начало (offset = 0).
     *
     * Метод не вызывает загрузку автоматически — это остается
     * на усмотрение внешнего кода (например, при смене фильтров).
     *
     * @returns {void}
     */
    reset_pagination() {
        this._current_offset = 0;
    }

    /**
     * Устанавливает новый лимит строк на страницу (не меняет offset).
     *
     * После изменения лимита:
     * - автоматически вызывается загрузка.
     *
     * @param {number|string} new_limit — Новый лимит строк.
     * @returns {void}
     */
    set_limit(new_limit) {
        this._current_limit = parseInt(new_limit, 10);
        this.load();
    }

    // --- Private Methods ---
    /**
     * Инициализирует обработчики навигационных кнопок.
     *
     * Назначает click-обработчики:
     * - Кнопка «вперед»: увеличивает offset на limit и вызывает load().
     * - Кнопка «назад»: уменьшает offset (не ниже нуля) и вызывает load().
     *
     * @returns {void}
     */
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

    /**
     * Выполняет отрисовку данных.
     *
     * Логика:
     * - очищает контейнер;
     * - если данных нет — отображает пустое сообщение;
     * - создает DocumentFragment для эффективного DOM-обновления;
     * - клонирует template для каждой строки и вызывает row_renderer();
     * - добавляет результат в контейнер;
     * - обновляет видимость кнопок навигации.
     *
     * @param {Array<any>} items — Массив данных для отображения.
     * @returns {void}
     */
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

    /**
     * Управляет отображением кнопок «вперед» и «назад» в зависимости от данных.
     *
     * Принципы:
     * - Кнопка «назад» показывается, если offset > 0.
     * - Кнопка «вперед» показывается только если количество полученных элементов
     *   равно лимиту (значит, теоретически есть следующая страница).
     *
     * @param {number} items_count — Количество элементов на текущей странице.
     * @returns {void}
     */
    _update_buttons_visibility(items_count) {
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

    /**
     * Отображает сообщение об отсутствии данных.
     *
     * Логика:
     * - очищает контейнер;
     * - показывает элемент message;
     * - скрывает обе кнопки.
     *
     * @returns {void}
     */
    _show_empty_message() {
        this._container.innerHTML = '';
        this._message.classList.remove('d-none');
        this._next_btn.classList.add('d-none');
        this._prev_btn.classList.add('d-none');
    }

    /**
     * Скрывает сообщение об отсутствии данных.
     *
     * @returns {void}
     */
    _hide_empty_message() {
        this._message.classList.add('d-none');
    }

    /**
     * Управляет состоянием загрузки.
     *
     * При is_loading = true:
     * - кнопки next/prev становятся disabled;
     * При false — снова активируются.
     *
     * Используется, чтобы предотвратить множественные запросы.
     *
     * @param {boolean} is_loading — Флаг состояния загрузки.
     * @returns {void}
     */
    _set_loading_state(is_loading) {
        if(this._next_btn) this._next_btn.disabled = is_loading;
        if(this._prev_btn) this._prev_btn.disabled = is_loading;
    }
}