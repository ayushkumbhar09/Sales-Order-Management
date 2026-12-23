import { api, session } from '../api.js';
import { closeDialog, esc, field, listPage, money, openForm, table, toast } from '../ui.js';

export function parts(root) {
  const admin = session.isAdmin(); // only hides buttons; the server enforces the rule
  return listPage(root, {
    title: 'Parts and stock',
    action: admin ? { label: 'New part', run: (refresh) => edit(null, refresh) } : null,
    load: (search, page) => api(`/api/parts?search=${search}&page=${page}`),
    render(list, rows, refresh) {
      list.innerHTML = table(['Part', 'HSN', { label: 'Price', num: true }, { label: 'GST', num: true }, { label: 'In stock', num: true }, { label: 'Reorder at', num: true }, ...(admin ? [''] : [])],
        rows.map((p) => `<tr><td><b>${esc(p.name)}</b><small>${esc(p.partNumber)}</small></td><td>${esc(p.hsnCode)}</td><td class="num">${esc(money(p.unitPrice))}</td><td class="num">${esc(p.gstRate)}%</td><td class="num ${p.stockQuantity <= p.reorderLevel ? 'warn' : ''}">${esc(p.stockQuantity)}</td><td class="num">${esc(p.reorderLevel)}</td>${admin ? `<td><button class="link" data-edit="${p.id}">Edit</button> <button class="link" data-stock="${p.id}">Adjust stock</button></td>` : ''}</tr>`),
        'No parts match.');
      list.onclick = (e) => {
        const { edit: editId, stock } = e.target.dataset;
        const part = rows.find((p) => p.id === Number(editId ?? stock));
        if (part) (editId ? edit : adjust)(part, refresh);
      };
    },
  });
}

function edit(p, refresh) {
  openForm(p ? 'Edit part' : 'New part',
    field('Part number', 'partNumber', p?.partNumber, 'required maxlength="40"')
    + field('Name', 'name', p?.name, 'required maxlength="150"')
    + field('HSN code', 'hsnCode', p?.hsnCode, 'required pattern="[0-9]{4,8}" title="4 to 8 digits"')
    + field('Unit price (₹)', 'unitPrice', p?.unitPrice, 'required type="number" min="0.01" step="0.01"')
    + field('GST rate (%)', 'gstRate', p?.gstRate ?? 18, 'required type="number" min="0" max="40" step="0.01"')
    + field('Reorder level', 'reorderLevel', p?.reorderLevel ?? 0, 'required type="number" min="0" step="1"'),
    'Save part', async (v) => {
      const body = { ...v, unitPrice: Number(v.unitPrice), gstRate: Number(v.gstRate), reorderLevel: Number(v.reorderLevel) };
      await api(p ? `/api/parts/${p.id}` : '/api/parts', { method: p ? 'PUT' : 'POST', body });
      done('Part saved', refresh);
    });
}

function adjust(p, refresh) {
  openForm(`Adjust stock: ${p.name}`,
    `<p class="hint">${esc(p.stockQuantity)} in stock now. Use a minus number to remove stock.</p>`
    + field('Change', 'quantityChange', '', 'required type="number" step="1"')
    + field('Reason', 'reason', '', 'required maxlength="200" placeholder="Received from production"'),
    'Save change', async (v) => {
      await api(`/api/parts/${p.id}/stock`, { method: 'POST', body: { quantityChange: Number(v.quantityChange), reason: v.reason } });
      done('Stock updated', refresh);
    });
}

function done(message, refresh) {
  closeDialog();
  toast(message);
  refresh();
}
