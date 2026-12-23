// Every value from the server goes through esc() before it is put into HTML.
export const esc = (v) => String(v ?? '').replace(/[&<>"']/g, (c) => `&#${c.charCodeAt(0)};`);
export const money = (v) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR' }).format(v);
export const shortMoney = (v) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', notation: 'compact', maximumFractionDigits: 1 }).format(v);
export const date = (v) => new Date(`${v}T00:00`).toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' });
export const badge = (s) => `<span class="badge ${esc(s.toLowerCase())}">${esc(s[0] + s.slice(1).toLowerCase())}</span>`;

export function toast(message, isError = false) {
  const el = document.getElementById('toast');
  el.textContent = message;
  el.className = isError ? 'show error' : 'show';
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => { el.className = ''; }, 4500);
}

export function table(headers, rows, emptyText) {
  if (!rows.length) return `<p class="empty">${esc(emptyText)}</p>`;
  const head = headers.map((h) => `<th${h.num ? ' class="num"' : ''}>${esc(h.label ?? h)}</th>`).join('');
  return `<div class="scroll"><table><thead><tr>${head}</tr></thead><tbody>${rows.join('')}</tbody></table></div>`;
}

const dialog = document.getElementById('dialog');
export const closeDialog = () => dialog.close();
export function openDialog(title, html) {
  dialog.innerHTML = `<header><h2>${esc(title)}</h2><button type="button" class="link" data-close>Close</button></header>${html}`;
  dialog.querySelector('[data-close]').onclick = closeDialog;
  if (!dialog.open) dialog.showModal();
  return dialog;
}

export const field = (label, name, value = '', attrs = 'required') =>
  `<label>${esc(label)}<input name="${name}" value="${esc(value)}" ${attrs}></label>`;

/** Opens a form. onSubmit gets the values; if it fails, the message shows inside the form. */
export function openForm(title, fields, submitText, onSubmit) {
  const el = openDialog(title, `<form>${fields}<p class="form-error" role="alert"></p><button class="primary">${esc(submitText)}</button></form>`);
  const form = el.querySelector('form');
  form.onsubmit = async (event) => {
    event.preventDefault();
    const button = form.querySelector('button.primary');
    button.disabled = true;
    form.querySelector('.form-error').textContent = '';
    try {
      await onSubmit(Object.fromEntries(new FormData(form)), form);
    } catch (error) {
      form.querySelector('.form-error').textContent = error.message;
    } finally {
      button.disabled = false;
    }
  };
  return form;
}

/** A searchable, paged list. load(search, page) returns the server's page object. */
export function listPage(root, { title, action, load, render }) {
  root.innerHTML = `<header class="page-head"><h1>${esc(title)}</h1>${action ? `<button class="primary" id="add">${esc(action.label)}</button>` : ''}</header>
    <input type="search" id="search" placeholder="Search" aria-label="Search ${esc(title.toLowerCase())}">
    <div id="list"><p class="empty">Loading…</p></div><div class="pager" id="pager"></div>`;
  const list = root.querySelector('#list');
  const pager = root.querySelector('#pager');
  let search = '';
  let page = 0;
  let latest = 0;

  async function refresh() {
    const request = ++latest;
    try {
      const data = await load(encodeURIComponent(search), page);
      if (request !== latest) return; // a newer search has already started
      render(list, data.content, refresh);
      pager.innerHTML = data.totalPages > 1
        ? `<button data-step="-1" ${page === 0 ? 'disabled' : ''}>Previous</button><span>Page ${page + 1} of ${data.totalPages}</span><button data-step="1" ${page + 1 >= data.totalPages ? 'disabled' : ''}>Next</button>`
        : '';
    } catch (error) {
      list.innerHTML = `<p class="empty">${esc(error.message)}</p>`;
    }
  }

  pager.onclick = (e) => { if (e.target.dataset.step) { page += Number(e.target.dataset.step); refresh(); } };
  let timer;
  root.querySelector('#search').oninput = (e) => {
    clearTimeout(timer);
    timer = setTimeout(() => { search = e.target.value; page = 0; refresh(); }, 250);
  };
  if (action) root.querySelector('#add').onclick = () => action.run(refresh);
  return refresh();
}
