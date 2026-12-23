import { api } from '../api.js';
import { closeDialog, esc, field, listPage, openForm, table, toast } from '../ui.js';

export function customers(root) {
  return listPage(root, {
    title: 'Customers',
    action: { label: 'New customer', run: (refresh) => edit(null, refresh) },
    load: (search, page) => api(`/api/customers?search=${search}&page=${page}`),
    render(list, rows, refresh) {
      list.innerHTML = table(['Name', 'GSTIN', 'Contact', 'Address', ''],
        rows.map((c) => `<tr><td><b>${esc(c.name)}</b></td><td>${esc(c.gstin)}</td><td>${esc(c.email)}<small>${esc(c.phone)}</small></td><td>${esc(c.address)}</td><td><button class="link" data-id="${c.id}">Edit</button></td></tr>`),
        'No customers match.');
      list.onclick = (e) => { if (e.target.dataset.id) edit(rows.find((c) => c.id === Number(e.target.dataset.id)), refresh); };
    },
  });
}

function edit(c, refresh) {
  openForm(c ? 'Edit customer' : 'New customer',
    field('Name', 'name', c?.name, 'required maxlength="150"')
    + field('GSTIN', 'gstin', c?.gstin, 'required maxlength="15" placeholder="27ABCDE1234F1Z5" style="text-transform:uppercase"')
    + field('Email', 'email', c?.email, 'type="email" maxlength="150"')
    + field('Phone', 'phone', c?.phone, 'maxlength="20"')
    + field('Address', 'address', c?.address, 'required maxlength="300"'),
    'Save customer', async (v) => {
      const body = { ...v, gstin: v.gstin.trim().toUpperCase(), email: v.email || null, phone: v.phone || null };
      await api(c ? `/api/customers/${c.id}` : '/api/customers', { method: c ? 'PUT' : 'POST', body });
      closeDialog();
      toast('Customer saved');
      refresh();
    });
}
