import RequestClient from './request_client.js';
import PagedTable from './paged_table.js';


class GroupProgramsProvider {
    constructor(request_client) {
        this._client = request_client;
        this._search_query = null;


        const group_el = document.getElementById('group_id_getter');
        this._group_id = group_el.value || group_el.textContent;

        if (!this._group_id) {
            console.error('CRITICAL: group_id not found in #group_id_getter');
        }
    }


    set_search_query(query) {
        const trimmed = query ? query.trim() : '';
        this._search_query = trimmed.length > 0 ? trimmed : null;
    }

    fetch_data(limit, offset) {
        let endpoint;

        const payload = {
            'limit': limit,
            'offset': offset
        };

        if (this._search_query) {
            const encoded_query = encodeURIComponent(this._search_query);
            endpoint = `find_programs_in_group/${this._group_id}/${encoded_query}`;
        } else {
            endpoint = `get_group_programs/${this._group_id}`;
        }

        return this._client.post(endpoint, payload);
    }
}

const api_client = new RequestClient('/api/view/programs/');
const data_provider = new GroupProgramsProvider(api_client);

function create_name_string(nick, name) {
    if (!nick?.trim()) return 'нет';
    if (!name?.trim()) return nick;
    return `${nick} (${name})`;
}

const row_renderer = (clone, program) => {
    clone.querySelector('.program-id').textContent = program.id;
    clone.querySelector('.program-name').textContent = program.program_name;

    clone.querySelector('.program-responsible').textContent =
        create_name_string(program.author_nickname, program.author_full_name);

    clone.querySelector('.program-author').textContent =
        create_name_string(program.responsible_nickname, program.responsible_full_name);

    // Ссылка может отличаться? Если нет, оставляем так
    clone.querySelector('.program-logs-link').href = `/logs/${program.id}/0/100`;
};

// 4. Создание таблицы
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

// --- Обработчики событий (Controller Logic) ---

function perform_search() {
    const query = document.getElementById('search_program_name').value;

    data_provider.set_search_query(query);

    programs_table.reset_pagination();
    programs_table.load();
}

function cancel_search() {
    document.getElementById('search_program_name').value = '';

    data_provider.set_search_query(null);
    programs_table.reset_pagination();
    programs_table.load();
}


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