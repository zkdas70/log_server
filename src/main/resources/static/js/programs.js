import RequestClient from './request_client.js';

class ProgramsTable {
    constructor(container_id, message_id, next_btn_id, prev_btn_id, template_id) {
        this._container = document.getElementById(container_id);
        this._message = document.getElementById(message_id);
        this._next_btn = document.getElementById(next_btn_id);
        this._prev_btn = document.getElementById(prev_btn_id);
        this._template = document.getElementById(template_id);
    }

    // очистить таблицу
    clear() {
        this._container.innerHTML = '';
    }

    // показать, что программ нет
    show_empty_message() {
        this.clear();
        this._message.classList.remove('d-none');
        this._next_btn.classList.add('d-none');
        this._prev_btn.classList.add('d-none');
    }

    // скрыть сообщение
    hide_empty_message() {
        this._message.classList.add('d-none');
    }

    // отрисовать данные
    render(programs, limit) {
        this.clear();

        if (!programs || programs.length === 0) {
            this.show_empty_message();
            return;
        }

        this.hide_empty_message();


        function create_mane_string(nick , name) {
            if (!nick.trim()) {
                return 'нет'
            }

            if (!name.trim()){
                return nick
            }

            return `${nick} (${name})`
        }

        programs.forEach(program => {
            const clone = this._template.content.cloneNode(true);

            clone.querySelector('.program-id').textContent = program.id;
            clone.querySelector('.program-name').textContent = program.program_name;
            clone.querySelector('.program-responsible').textContent = create_mane_string(program.author_nickname ,program.author_full_name);
            clone.querySelector('.program-author').textContent = create_mane_string(program.responsible_nickname ,program.responsible_full_name);
            clone.querySelector('.program-logs-link').href =
                `/logs/${program.id}/0/100`;

            this._container.appendChild(clone);
        });

        // кнопка назад
        if (current_offset > 0) {
            this._prev_btn.classList.remove('d-none');
        } else {
            this._prev_btn.classList.add('d-none');
        }

        // кнопка вперёд
        if (programs.length === limit) {
            this._next_btn.classList.remove('d-none');
        } else {
            this._next_btn.classList.add('d-none');
        }
    }
}



// состояние
let current_offset = 0;
let current_limit = 100;
let last_search_value = null;

// инициализация таблицы
const programs_table = new ProgramsTable(
    'programs-container',
    'no_programs_message',
    'btn_next_page',
    'btn_prev_page',
    'program-row-template'
);


// клиент
const client = new RequestClient('/api/view/programs/');


// загрузка всех программ
function load_all() {
    last_search_value = null;
    current_offset = 0;

    client.post('get_programs', {
        'limit': current_limit,
        'offset': current_offset
    })
        .then(data => programs_table.render(data, current_limit))
        .catch(error => console.error('Ошибка при получении программ:', error));
}


// поиск
function search_programs() {
    const name = document.getElementById('search_program_name').value.trim();
    last_search_value = name;
    current_offset = 0;

    client.post(`find_programs/${name}`, {
        'limit': current_limit,
        'offset': current_offset
    })
        .then(data => programs_table.render(data, current_limit))
        .catch(error => console.error('Ошибка при поиске программ:', error));
}


// следующая страница
function load_next_page() {
    current_offset += current_limit;

    if (last_search_value === null) {
        client.post('get_programs', {
            'limit': current_limit,
            'offset': current_offset
        })
            .then(data => programs_table.render(data, current_limit))
            .catch(error => console.error('Ошибка при получении программ:', error));
    } else {
        client.post(`find_programs/${last_search_value}`, {
            'limit': current_limit,
            'offset': current_offset
        })
            .then(data => programs_table.render(data, current_limit))
            .catch(error => console.error('Ошибка при поиске программ:', error));
    }
}

// назад
function load_prev_page() {
    current_offset -= current_limit;
    if (current_offset < 0) current_offset = 0;

    if (last_search_value === null) {
        client.post('get_programs', {
            'limit': current_limit,
            'offset': current_offset
        })
            .then(data => programs_table.render(data, current_limit, current_offset))
            .catch(error => console.error('Ошибка:', error));
    } else {
        client.post(`find_programs/${last_search_value}`, {
            'limit': current_limit,
            'offset': current_offset
        })
            .then(data => programs_table.render(data, current_limit, current_offset))
            .catch(error => console.error('Ошибка:', error));
    }
}

document.getElementById('btn_search_programs')
    .addEventListener('click', search_programs);

document.getElementById('btn_search_cancel')
    .addEventListener('click', () => {
        document.getElementById('search_program_name').value = '';
        load_all();
    });

document.getElementById('search_program_name')
    .addEventListener('keyup', event => {
        if (event.key === 'Enter') {
            search_programs();
        }
    });

document.getElementById('programs_limit')
    .addEventListener('change', event => {
        current_limit = parseInt(event.target.value, 10);

        if (last_search_value === null) {
            load_all();
        } else {
            search_programs();
        }
    });

document.getElementById('btn_next_page')
    .addEventListener('click', load_next_page);

document.getElementById('btn_prev_page')
    .addEventListener('click', load_prev_page);


// первая загрузка
load_all();

