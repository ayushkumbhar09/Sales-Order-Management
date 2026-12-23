import { api } from '../api.js';
import { badge, closeDialog, date, esc, listPage, money, openDialog, openForm, table, toast } from '../ui.js';

export function orders(root) {
  return listPage(root, {
    title: 'Orders',
    action: { label: 'New order', run: newOrder },
    load: (search, page) => api(`/api/orders?search=${search}&page=${page}`),
    render(list, rows, refresh) {
      list.innerHTML = table(['Order', 'Customer', 'Date', 'Status', { label: 'Before GST', num: true }],
        rows.map((o) => `<tr><td><button class="link" data-id="${o.id}">${esc(o.orderNumber)}</button></td><td>${esc(o.customerName)}</td><td class="date">${esc(date(o.orderDate))}</td><td>${badge(o.status)}</td><td class="num">${esc(money(o.totalAmount))}</td></tr>`),
        'No orders match.');
      list.onclick = (e) => { if (e.target.dataset.id) showOrder(e.target.dataset.id, refresh); };
    },
  });
}

async function showOrder(id, refresh) {
  try {
    draw(await api(`/api/orders/${id}`));
  } catch (error) { toast(error.message, true); }

  function draw(o) {
    const actions = {
      CREATED: [['confirm', 'Confirm order', 'primary'], ['cancel', 'Cancel order', '']],
      CONFIRMED: [['invoice', 'Create invoice', 'primary'], ['cancel', 'Cancel order', '']],
    }[o.status] ?? [];
    const el = openDialog(o.orderNumber, `
      <p>${esc(o.customerName)}, ${esc(date(o.orderDate))} ${badge(o.status)}</p>
      ${table(['Part', { label: 'Qty', num: true }, { label: 'Price', num: true }, { label: 'Total', num: true }],
        o.items.map((i) => `<tr><td>${esc(i.partName)}<small>${esc(i.partNumber)}</small></td><td class="num">${esc(i.quantity)}</td><td class="num">${esc(money(i.unitPrice))}</td><td class="num">${esc(money(i.lineTotal))}</td></tr>`), '')}
      <p class="total">Total before GST <b>${esc(money(o.totalAmount))}</b></p>
      <div class="actions">${actions.map(([a, label, c]) => `<button class="${c}" data-action="${a}">${label}</button>`).join('')}</div>`);
    el.querySelector('.actions').onclick = async (e) => {
      const action = e.target.dataset.action;
      if (!action) return;
      e.target.disabled = true;
      try {
        const result = await api(`/api/orders/${o.id}/${action}`, { method: 'POST' });
        refresh();
        if (action === 'invoice') {
          closeDialog();
          toast(`Invoice ${result.invoiceNumber} created`);
          location.hash = '#/invoices';
        } else {
          toast(action === 'confirm' ? 'Order confirmed and stock deducted' : 'Order cancelled');
          draw(result);
        }
      } catch (error) {
        toast(error.message, true);
        e.target.disabled = false;
      }
    };
  }
}

async function newOrder(refresh) {
  let customers;
  let parts;
  try {
    [customers, parts] = await Promise.all([api('/api/customers?size=100'), api('/api/parts?size=100')]);
  } catch (error) { return toast(error.message, true); }

  const byId = new Map(parts.content.map((p) => [String(p.id), p]));
  const options = parts.content.map((p) => `<option value="${p.id}">${esc(p.partNumber)}, ${esc(p.name)} (${esc(p.stockQuantity)} in stock)</option>`).join('');
  const line = `<div class="line"><select aria-label="Part" data-part>${options}</select><input type="number" aria-label="Quantity" data-qty min="1" max="100000" value="1" required><button type="button" class="link" data-remove>Remove</button></div>`;

  const form = openForm('New order', `
    <label>Customer<select name="customerId">${customers.content.map((c) => `<option value="${c.id}">${esc(c.name)}</option>`).join('')}</select></label>
    <fieldset><legend>Parts</legend><div id="lines">${line}</div><button type="button" class="link" id="more">Add another part</button></fieldset>
    <p class="total">Total before GST <b id="sum"></b></p>`,
  'Create order', async (values) => {
    const items = readLines().map((l) => ({ partId: Number(l.partId), quantity: l.quantity }));
    const order = await api('/api/orders', { method: 'POST', body: { customerId: Number(values.customerId), items } });
    refresh();
    toast(`${order.orderNumber} created`);
    showOrder(order.id, refresh);
  });

  const lines = form.querySelector('#lines');
  const readLines = () => [...lines.children].map((el) => ({ partId: el.querySelector('[data-part]').value, quantity: Number(el.querySelector('[data-qty]').value) }));
  const update = () => {
    form.querySelector('#sum').textContent = money(readLines().reduce((sum, l) => sum + (byId.get(l.partId)?.unitPrice ?? 0) * l.quantity, 0));
    lines.querySelectorAll('[data-remove]').forEach((b) => { b.hidden = lines.children.length === 1; });
  };
  form.oninput = update;
  lines.onclick = (e) => { if ('remove' in e.target.dataset) { e.target.closest('.line').remove(); update(); } };
  form.querySelector('#more').onclick = () => {
    const used = new Set(readLines().map((l) => l.partId));
    lines.insertAdjacentHTML('beforeend', line);
    const next = parts.content.find((p) => !used.has(String(p.id)));
    if (next) lines.lastElementChild.querySelector('[data-part]').value = next.id;
    update();
  };
  update();
}
