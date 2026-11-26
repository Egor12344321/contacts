const list = document.getElementById('contacts');
const form = document.getElementById('contact-form');
const heading = document.getElementById('form-title');
const addButton = document.getElementById('new-contact');
const saveButton = document.getElementById('save-contact');
const deleteButton = document.getElementById('delete-contact');
const cancelButton = document.getElementById('cancel');
const error = document.getElementById('error');
let selected = null;
let busy = false;

async function request(method = 'GET', id = '', body) {
  const response = await fetch('/api/contacts' + (id ? '/' + id : ''), {
    method,
    headers: body ? { 'Content-Type': 'application/json' } : undefined,
    body: body ? JSON.stringify(body) : undefined
  });
  if (!response.ok) {
    const problem = await response.json().catch(() => ({}));
    const message = response.status === 400
      ? 'Проверьте имя, почту и телефон.'
      : problem.detail || 'Ошибка HTTP ' + response.status;
    throw new Error(message);
  }
  return response.status === 204 ? null : response.json();
}

function openForm(contact) {
  selected = contact;
  form.reset();
  if (contact) {
    form.elements.name.value = contact.name;
    form.elements.email.value = contact.email;
    form.elements.phone.value = contact.phone;
  }
  heading.textContent = contact ? 'Детали контакта' : 'Новый контакт';
  saveButton.textContent = contact ? 'Обновить контакт' : 'Создать контакт';
  deleteButton.hidden = !contact;
  form.hidden = false;
  updateSelection();
}

function closeForm() {
  selected = null;
  form.hidden = true;
  error.textContent = '';
  updateSelection();
}

function updateSelection() {
  for (const button of list.querySelectorAll('button')) {
    button.classList.toggle('selected', button.dataset.id === selected?.id);
  }
}

async function refresh() {
  const contacts = await request();
  list.replaceChildren();
  if (!contacts.length) {
    const empty = document.createElement('p');
    empty.className = 'empty';
    empty.textContent = 'Список контактов пуст';
    list.append(empty);
    return;
  }
  for (const contact of contacts) {
    const button = document.createElement('button');
    button.className = 'row';
    button.type = 'button';
    button.dataset.id = contact.id;
    button.textContent = contact.name;
    button.addEventListener('click', () => run(async () => {
      openForm(await request('GET', contact.id));
    }));
    list.append(button);
  }
  updateSelection();
}

async function run(action) {
  if (busy) return;
  busy = true;
  error.textContent = '';
  try {
    await action();
  } catch (failure) {
    error.textContent = failure.message;
  } finally {
    busy = false;
  }
}

addButton.addEventListener('click', () => run(() => {
  openForm(null);
  form.elements.name.focus();
}));
cancelButton.addEventListener('click', () => run(closeForm));

form.addEventListener('submit', event => {
  event.preventDefault();
  void run(async () => {
    const data = Object.fromEntries(new FormData(form));
    const contact = selected
      ? await request('PUT', selected.id, data)
      : await request('POST', '', data);
    openForm(contact);
    await refresh();
  });
});

deleteButton.addEventListener('click', () => run(async () => {
  if (!selected) return;
  await request('DELETE', selected.id);
  closeForm();
  await refresh();
}));

void run(refresh);
