import RequestClient from './request_client.js';


function render_programs(programs) {
    // очистка таблицы
    const container = document.getElementById("programs-container");
    const no_programs_message = document.getElementById("no_programs_message");

    container.innerHTML = "";

    // если результат пуст — выводится сообщение
    if (!programs || programs.length === 0) {
        no_programs_message.classList.remove("d-none");
        return;
    }

    no_programs_message.classList.add("d-none");

    const template = document.getElementById("program-row-template");

    // построение строк таблицы
    programs.forEach(program => {
        const clone = template.content.cloneNode(true);

        clone.querySelector(".program-id").textContent = program.id;
        clone.querySelector(".program-name").textContent = program.program_name;
        clone.querySelector(".program-responsible").textContent =
            program.responsible_nickname || 'нет';
        clone.querySelector(".program-author").textContent =
            program.author_nickname || 'нет';
        clone.querySelector(".program-logs-link").href = `/logs/${program.id}/0/100`;

        container.appendChild(clone);
    });
}


// создание клиента
const client = new RequestClient('/api/view/programs/');

// загрузка всех программ
function load_all() {
    client.post('get_programs', {'limit': 100, 'offset': 0})
        .then(data => {
            render_programs(data);
        })
        .catch(error => {
            console.error('Ошибка при получении программ:', error);
        });
}

load_all();

// поиск программ
function search_programs() {
    const name = document.getElementById('search_program_name').value.trim();

    client.post(`find_programs/${name}`, {
        'limit': 100,
        'offset': 0
    })
        .then(data => {
            render_programs(data);
        })
        .catch(error => {
            console.error('Ошибка при поиске программ:', error);
        });
}

document.getElementById('btn_search_cancel')
    .addEventListener('click', load_all);

// привязка к кнопке
document.getElementById('btn_search_programs')
    .addEventListener('click', search_programs);

// поиск по Enter
document.getElementById('search_program_name')
    .addEventListener('keyup', event => {
        if (event.key === 'Enter') {
            search_programs();
        }
    });
