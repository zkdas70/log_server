import RequestClient from './request_client.js';


function render_programs(programs) {
    const container = document.getElementById("programs-container");
    container.innerHTML = ""; // очистка таблицы

    console.log(programs)

    const template = document.getElementById("program-row-template");

    programs.forEach(program => {
        const clone = template.content.cloneNode(true);

        clone.querySelector(".program-id").textContent = program.id;
        clone.querySelector(".program-name").textContent = program.programName;
        clone.querySelector(".program-responsible").textContent =
            program.responsibleNickname || 'нет';
        clone.querySelector(".program-author").textContent =
            program.authorNickname || 'нет';
        clone.querySelector(".program-logs-link").href = `/logs/${program.id}/0/100`;

        container.appendChild(clone);
    });
}


// 1. Создание экземпляра клиента
const client = new RequestClient('/api/view/programs/');


// 2. Отправка запроса и обработка данных
client.post('get_programs', {'limit': 100, 'offset': 0})
    .then(data => {
        render_programs(data);
    })
    .catch(error => {
        console.error('Ошибка при получении программ:', error);
    });
