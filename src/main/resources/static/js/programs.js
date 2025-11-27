import RequestClient from './request_client.js';
import PagedTable from './paged_table.js';
import ProgramsDataProvider from './programs_provider.js';

// Инициализация зависимостей
const api_client = new RequestClient('/api/view/programs/');
const data_provider = new ProgramsDataProvider(api_client);

// Вспомогательные функции (Presentation Logic)
function create_name_string(nick, name) {
    if (!nick?.trim()) return 'нет';
    if (!name?.trim()) return nick;
    return `${nick} (${name})`;
}

// Лямбда отрисовки одной строки (передается в таблицу)
const row_renderer = (clone, program) => {
    clone.querySelector('.program-id').textContent = program.id;
    clone.querySelector('.program-name').textContent = program.program_name;

    clone.querySelector('.program-responsible').textContent =
        create_name_string(program.author_nickname, program.author_full_name);

    clone.querySelector('.program-author').textContent =
        create_name_string(program.responsible_nickname, program.responsible_full_name);

    clone.querySelector('.program-logs-link').href = `/logs/${program.id}/0/100`;
};

//  Создание таблицы
const programs_table = new PagedTable(
    {
        container: 'programs-container',
        message: 'no_programs_message',
        next_btn: 'btn_next_page',
        prev_btn: 'btn_prev_page',
        template: 'program-row-template'
    },
    data_provider,
    row_renderer
);

// --- Обработчики событий ---
function perform_search() {
    const query = document.getElementById('search_program_name').value;

    // 1. Обновляем состояние провайдера
    data_provider.set_search_query(query);

    // 2. Явно сбрасываем таблицу в начало (требование: таблица сама offset не сбрасывает)
    programs_table.reset_pagination();

    // 3. Загружаем данные
    programs_table.load();
}

function cancel_search() {
    document.getElementById('search_program_name').value = '';

    data_provider.set_search_query(null);
    programs_table.reset_pagination();
    programs_table.load();
}

// Привязка событий
document.getElementById('btn_search_programs').addEventListener('click', perform_search);
document.getElementById('btn_search_cancel').addEventListener('click', cancel_search);

document.getElementById('search_program_name').addEventListener('keyup', event => {
    if (event.key === 'Enter') perform_search();
});

document.getElementById('programs_limit').addEventListener('change', event => {
    programs_table.set_limit(event.target.value);
});

// Первая загрузка
programs_table.load();