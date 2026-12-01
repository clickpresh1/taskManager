let allTasks = [];
let userMap = {};
let currentFilter = 'ALL';
let editingTaskId = null;

function getSession() {
    return {
        auth: sessionStorage.getItem('auth'),
        username: sessionStorage.getItem('username')
    };
}

function authHeaders(json = false) {
    const { auth } = getSession();
    const headers = { 'Authorization': auth };
    if (json) headers['Content-Type'] = 'application/json';
    return headers;
}

async function login() {
    const user = document.getElementById('username').value.trim();
    const pass = document.getElementById('password').value;
    if (!user || !pass) return alert('Enter username and password.');

    const token = 'Basic ' + btoa(user + ':' + pass);
    const res = await fetch('/api/tasks', { headers: { 'Authorization': token } });
    if (!res.ok) return alert('Login failed (' + res.status + ').');

    sessionStorage.setItem('auth', token);
    sessionStorage.setItem('username', user);
    allTasks = await res.json();
    await initDashboard();
}

async function handleRegisterClick() {
    const emailWrap = document.getElementById('emailWrap');
    if (emailWrap.classList.contains('hidden')) {
        emailWrap.classList.remove('hidden');
        return;
    }

    const username = document.getElementById('username').value.trim();
    const email = document.getElementById('email').value.trim();
    const password = document.getElementById('password').value;
    if (!username || !email || !password) return alert('Fill in all fields.');

    const res = await fetch('/api/users', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, email, password })
    });

    if (res.ok) {
        alert('Account created! Logging in...');
        await login();
    } else {
        const err = await res.json().catch(() => ({}));
        alert('Registration failed: ' + (err.message || res.status));
    }
}

async function initDashboard() {
    const { username } = getSession();
    document.getElementById('authSection').classList.add('hidden');
    document.getElementById('appSection').classList.remove('hidden');
    document.getElementById('logoutBtn').classList.remove('hidden');
    document.getElementById('userStatus').textContent = 'Signed in as ' + username;

    const usersRes = await fetch('/api/users', { headers: authHeaders() });
    if (usersRes.ok) {
        const users = await usersRes.json();
        userMap = {};
        const datalist = document.getElementById('teamList');
        datalist.innerHTML = '';
        users.forEach(u => {
            userMap[u.id] = u.username;
            const opt = document.createElement('option');
            opt.value = u.username;
            datalist.appendChild(opt);
        });
    }
    renderTasks();
}

async function loadTasks() {
    const res = await fetch('/api/tasks', { headers: authHeaders() });
    if (res.ok) {
        allTasks = await res.json();
        renderTasks();
    }
}

function startEdit(task) {
    editingTaskId = task.id;
    document.getElementById('formHeading').textContent = 'Edit Task #' + task.id;
    document.getElementById('submitTaskBtn').textContent = 'Save Changes';
    document.getElementById('cancelEditBtn').classList.remove('hidden');

    document.getElementById('taskTitle').value = task.title || '';
    document.getElementById('taskDesc').value = task.description || '';
    document.getElementById('taskAssignee').value = userMap[task.assignedTo] || '';
    document.getElementById('taskPriority').value = task.priority || 'MEDIUM';
    document.getElementById('taskDueDate').value = task.dueDate || '';

    window.scrollTo({ top: 0, behavior: 'smooth' });
}

function resetForm() {
    editingTaskId = null;
    document.getElementById('formHeading').textContent = 'New Task';
    document.getElementById('submitTaskBtn').textContent = '+ Add Task';
    document.getElementById('cancelEditBtn').classList.add('hidden');

    document.getElementById('taskTitle').value = '';
    document.getElementById('taskDesc').value = '';
    document.getElementById('taskAssignee').value = '';
    document.getElementById('taskPriority').value = 'MEDIUM';
    document.getElementById('taskDueDate').value = '';
}

async function saveTaskForm() {
    const title = document.getElementById('taskTitle').value.trim();
    if (!title) return alert('Task title is required.');

    const existing = editingTaskId ? allTasks.find(t => t.id === editingTaskId) : null;

    const payload = {
        title,
        description: document.getElementById('taskDesc').value.trim(),
        assignedUsername: document.getElementById('taskAssignee').value.trim() || null,
        priority: document.getElementById('taskPriority').value,
        dueDate: document.getElementById('taskDueDate').value || null,
        completed: existing ? existing.completed : false
    };

    const url = editingTaskId ? '/api/tasks/' + editingTaskId : '/api/tasks';
    const method = editingTaskId ? 'PUT' : 'POST';

    const res = await fetch(url, {
        method,
        headers: authHeaders(true),
        body: JSON.stringify(payload)
    });

    if (res.ok) {
        resetForm();
        await loadTasks();
    } else {
        const err = await res.json().catch(() => ({}));
        alert('Could not save task: ' + (err.message || res.status));
    }
}

async function toggleComplete(taskId) {
    const task = allTasks.find(t => t.id === taskId);
    if (!task) return;

    const res = await fetch('/api/tasks/' + taskId, {
        method: 'PUT',
        headers: authHeaders(true),
        body: JSON.stringify({ ...task, completed: !task.completed })
    });
    if (res.ok) await loadTasks();
}

async function deleteTask(taskId) {
    if (!confirm('Delete this task?')) return;
    const res = await fetch('/api/tasks/' + taskId, {
        method: 'DELETE',
        headers: authHeaders()
    });
    if (res.ok) {
        if (editingTaskId === taskId) resetForm();
        await loadTasks();
    } else if (res.status === 403) {
        alert('Only the task creator can delete this task.');
    }
}

function setFilter(filter, btn) {
    currentFilter = filter;
    document.querySelectorAll('.tab').forEach(t => t.classList.remove('active'));
    btn.classList.add('active');
    renderTasks();
}

function formatAssignee(id) {
    if (!id) return 'Unassigned';
    return userMap[id] ? '@' + userMap[id] : 'User #' + id;
}

function renderTasks() {
    const list = document.getElementById('taskList');
    list.innerHTML = '';

    const filtered = allTasks.filter(t => {
        if (currentFilter === 'PENDING') return !t.completed;
        if (currentFilter === 'COMPLETED') return t.completed;
        return true;
    });

    if (filtered.length === 0) {
        const empty = document.createElement('p');
        empty.style.color = 'var(--muted)';
        empty.style.textAlign = 'center';
        empty.textContent = 'No tasks in this view.';
        list.appendChild(empty);
        return;
    }

    filtered.forEach(t => {
        const item = document.createElement('div');
        item.className = t.completed ? 'task-item done' : 'task-item';

        const left = document.createElement('div');
        left.className = 'task-left';

        const checkbox = document.createElement('input');
        checkbox.type = 'checkbox';
        checkbox.checked = t.completed;
        checkbox.onchange = () => toggleComplete(t.id);

        const content = document.createElement('div');
        const titleEl = document.createElement('div');
        titleEl.className = 'task-title';
        titleEl.textContent = t.title;
        content.appendChild(titleEl);

        if (t.description) {
            const descEl = document.createElement('div');
            descEl.className = 'task-desc';
            descEl.textContent = t.description;
            content.appendChild(descEl);
        }

        const meta = document.createElement('div');
        meta.className = 'meta';

        const badge = document.createElement('span');
        badge.className = 'badge ' + (t.priority || 'MEDIUM');
        badge.textContent = t.priority || 'MEDIUM';
        meta.appendChild(badge);

        const assigneeTag = document.createElement('span');
        assigneeTag.className = 'tag';
        assigneeTag.textContent = 'Assigned: ' + formatAssignee(t.assignedTo);
        meta.appendChild(assigneeTag);

        if (t.dueDate) {
            const dueTag = document.createElement('span');
            dueTag.className = 'tag';
            dueTag.textContent = 'Due: ' + t.dueDate;
            meta.appendChild(dueTag);
        }

        content.appendChild(meta);
        left.appendChild(checkbox);
        left.appendChild(content);

        const actions = document.createElement('div');
        actions.className = 'task-actions';

        const editBtn = document.createElement('button');
        editBtn.className = 'edit';
        editBtn.textContent = 'Edit';
        editBtn.onclick = () => startEdit(t);

        const delBtn = document.createElement('button');
        delBtn.className = 'danger';
        delBtn.textContent = 'Delete';
        delBtn.onclick = () => deleteTask(t.id);

        actions.appendChild(editBtn);
        actions.appendChild(delBtn);

        item.appendChild(left);
        item.appendChild(actions);
        list.appendChild(item);
    });
}

function logout() {
    sessionStorage.clear();
    location.reload();
}

window.addEventListener('DOMContentLoaded', async () => {
    if (getSession().auth) {
        await loadTasks();
        if (allTasks) await initDashboard();
    }
});
