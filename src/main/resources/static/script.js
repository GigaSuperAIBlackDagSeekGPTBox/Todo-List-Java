const API_URL = 'http://localhost:8080/todo';
const AUTH_URL = 'http://localhost:8080/auth';

// --- ВСПОМОГАТЕЛЬНАЯ ФУНКЦИЯ ДЛЯ ЗАПРОСОВ С ТОКЕНОМ ---
// Все запросы к /todo теперь идут через неё, чтобы прокидывать Bearer токен
async function authFetch(url, options = {}) {
    const token = localStorage.getItem('token');
    const headers = {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
    };
    const response = await fetch(url, { ...options, headers: { ...headers, ...options.headers } });
    
    if (response.status === 401) {
        logout();
        throw new Error("Не авторизован");
    }
    return response;
}

// --- ЛОГИКА АВТОРИЗАЦИИ ---
let isLogin = true;

function toggleAuth() {
    isLogin = !isLogin;
    document.getElementById('authTitle').innerText = isLogin ? 'Вход' : 'Регистрация';
    const emailField = document.getElementById('email');
    // Показываем email только при регистрации
    emailField.style.display = isLogin ? 'none' : 'block';
    document.getElementById('toggleText').innerText = isLogin ? 'Нет аккаунта? Зарегистрироваться' : 'Уже есть аккаунт? Войти';
}

async function handleAuth() {
    const usernameValue = document.getElementById('username').value;
    const passwordValue = document.getElementById('password').value;
    const emailValue = document.getElementById('email').value;

    let body;
    let endpoint;

    if (isLogin) {
        // ВХОД: твой контроллер ждет /auth/signin
        endpoint = '/signin'; 
        body = {
            username: usernameValue,
            password: passwordValue
        };
    } else {
        // РЕГИСТРАЦИЯ: твой контроллер ждет /auth/signup
        endpoint = '/signup';
        body = {
            username: usernameValue,
            email: emailValue,
            password: passwordValue
        };
    }

    try {
        const response = await fetch(AUTH_URL + endpoint, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        });

        if (response.ok) {
            // Если это вход, сохраняем токен
            if (isLogin) {
                const data = await response.json();
                localStorage.setItem('token', data.token);
                showApp();
            } else {
                // Если регистрация (возвращает просто строку), переключаем на вход
                alert("Регистрация успешна! Теперь войдите.");
                toggleAuth();
            }
        } else {
            const errorText = await response.text();
            alert('Ошибка: ' + errorText);
        }
    } catch (e) {
        console.error("Ошибка сети:", e);
    }
}

function logout() {
    localStorage.removeItem('token');
    document.getElementById('authContainer').style.display = 'flex';
    document.getElementById('appContainer').style.display = 'none';
}

function showApp() {
    document.getElementById('authContainer').style.display = 'none';
    document.getElementById('appContainer').style.display = 'block';
    fetchTodos();
}

// --- ФУНКЦИОНАЛ ЗАДАЧ (ТВОЙ СТАРЫЙ + ТОКЕН) ---

async function fetchTodos() {
    try {
        const response = await authFetch(API_URL);
        const todos = await response.json();
        renderTodos(todos);
    } catch (err) { console.error("Ошибка загрузки:", err); }
}

async function createTodo() {
    const titleInput = document.getElementById('titleName');
    const descInput = document.getElementById('description');
    if (!titleInput.value.trim()) return;

    await authFetch(API_URL, {
        method: 'POST',
        body: JSON.stringify({ titleName: titleInput.value, description: descInput.value })
    });

    titleInput.value = ''; descInput.value = '';
    fetchTodos();
}

async function doneTodo(id) {
    await authFetch(`${API_URL}/${id}/status/done`, { method: 'PATCH' });
    fetchTodos();
}

async function cancelTodo(id) {
    await authFetch(`${API_URL}/${id}/status/cancel`, { method: 'PATCH' });
    fetchTodos();
}

async function deleteTodo(id) {
    if (!confirm("Удалить задачу навсегда?")) return;
    await authFetch(`${API_URL}/${id}`, { method: 'DELETE' });
    fetchTodos();
}

async function saveEdit() {
    const id = document.getElementById('editId').value;
    const title = document.getElementById('editTitle').value;
    const desc = document.getElementById('editDesc').value;

    if (!title.trim()) return;

    await authFetch(`${API_URL}/${id}`, {
        method: 'PUT',
        body: JSON.stringify({ titleName: title, description: desc })
    });
    closeEditModal();
    fetchTodos();
}

async function searchByTitle() {
    const title = document.getElementById('searchTitle').value.trim();
    if (!title) { fetchTodos(); return; }
    const response = await authFetch(`${API_URL}/search?title=${encodeURIComponent(title)}`);
    const todos = await response.json();
    renderTodos(todos);
}

// --- ОТРИСОВКА (ТВОЙ СТИЛЬ) ---

function renderTodos(todos) {
    const container = document.getElementById('todoList');
    container.innerHTML = '';

    if (!todos || todos.length === 0) {
        container.innerHTML = `<p style="text-align:center; color:#7f8c8d; margin-top:20px;">Задач пока нет</p>`;
        return;
    }

    const priorityMap = { 'todo': 1, 'done': 2, 'cancelled': 3 };
    const sortedTodos = [...todos].sort((a, b) => {
        const priorityA = priorityMap[(a.status || 'todo').toLowerCase()] || 99;
        const priorityB = priorityMap[(b.status || 'todo').toLowerCase()] || 99;
        return priorityA - priorityB;
    });

    sortedTodos.forEach(todo => {
        const lowStatus = (todo.status || 'todo').toLowerCase();
        const isDone = lowStatus === 'done';
        const isCancelled = lowStatus === 'cancelled';
        
        let cardClass = 'card-todo';
        if (isDone) cardClass = 'card-done';
        if (isCancelled) cardClass = 'card-cancelled';

        const card = document.createElement('div');
        card.className = `todo-card ${cardClass}`;
        card.innerHTML = `
            <div class="todo-info">
                <strong style="${(isDone || isCancelled) ? 'text-decoration: line-through; opacity: 0.6;' : ''}">
                    ${todo.titleName}
                </strong>
                <p>${todo.description || 'Нет описания'}</p>
                <span class="status-tag">Статус: ${todo.status}</span>
            </div>
            <div class="actions">
                ${(isDone || isCancelled) ? `
                    <button class="btn-action btn-delete" title="Удалить" onclick="deleteTodo(${todo.id})">✕</button>
                ` : `
                    <button class="btn-action btn-edit" title="Редактировать" 
                            onclick="openEditModal(${todo.id}, '${todo.titleName.replace(/'/g, "\\'")}', '${(todo.description || '').replace(/'/g, "\\'")}')">
                        ✎
                    </button>
                    <button class="btn-action btn-complete" title="Выполнить" onclick="doneTodo(${todo.id})">✓</button>
                    <button class="btn-action btn-delete" title="Отменить" onclick="cancelTodo(${todo.id})">✕</button>
                `}
            </div>
        `;
        container.appendChild(card);
    });
}

// --- МОДАЛКИ И ИНИЦИАЛИЗАЦИЯ ---

function openEditModal(id, title, desc) {
    document.getElementById('editId').value = id;
    document.getElementById('editTitle').value = title;
    document.getElementById('editDesc').value = desc;
    document.getElementById('editModal').style.display = 'flex';
}

function closeEditModal() {
    document.getElementById('editModal').style.display = 'none';
}

function checkEmptySearch(input) { if (input.value.trim() === "") fetchTodos(); }

window.onload = () => {
    const token = localStorage.getItem('token');
    if (token) {
        showApp();
    } else {
        document.getElementById('authContainer').style.display = 'flex';
    }
};

window.onclick = (event) => {
    const modal = document.getElementById('editModal');
    if (event.target == modal) closeEditModal();
};