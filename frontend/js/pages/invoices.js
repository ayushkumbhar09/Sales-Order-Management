import { api } from '../api.js';
import { date, esc, listPage, money, openDialog, table, toast } from '../ui.js';

export function invoices(root) {
  return listPage(root, {
    title: 'Invoices',
    load: (search, page) => api(`/api/invoices?search=${search}&page=${page}`),
    render(list, rows) {
      list.innerHTML = table(['Invoice', 'Order', 'Customer', 'Date', { label: 'Total with GST', num: true }],
        rows.map((i) => `<tr><td><button class="link" data-id="${i.id}">${esc(i.invoiceNumber)}</button></td><td>${esc(i.orderNumber)}</td><td>${esc(i.customerName)}</td><td class="date">${esc(date(i.invoiceDate))}</td><td class="num">${esc(money(i.totalAmount))}</td></tr>`),
        'No invoices match.');
      list.onclick = (e) => { if (e.target.dataset.id) showInvoice(e.target.dataset.id); };
    },
  });
}

async function showInvoice(id) {
  try {
    const i = await api(`/api/invoices/${id}`);
    const taxes = [['CGST', i.cgstAmount], ['SGST', i.sgstAmount], ['IGST', i.igstAmount]].filter(([, v]) => v > 0);
    const el = openDialog('Tax invoice', `<article class="invoice">
      <div class="parties">
        <div><b>${esc(i.seller.name)}</b><br>${esc(i.seller.address)}<br>GSTIN ${esc(i.seller.gstin)}</div>
        <div><b>${esc(i.invoiceNumber)}</b><br>${esc(date(i.invoiceDate))}<br>Order ${esc(i.orderNumber)}</div>
        <div>Bill to<br><b>${esc(i.customerName)}</b><br>${esc(i.customerAddress)}<br>GSTIN ${esc(i.customerGstin)}</div>
      </div>
      ${table(['Part', 'HSN', { label: 'Qty', num: true }, { label: 'Price', num: true }, { label: 'Taxable', num: true }, { label: 'GST', num: true }],
        i.items.map((x) => `<tr><td>${esc(x.partName)}<small>${esc(x.partNumber)}</small></td><td>${esc(x.hsnCode)}</td><td class="num">${esc(x.quantity)}</td><td class="num">${esc(money(x.unitPrice))}</td><td class="num">${esc(money(x.taxableAmount))}</td><td class="num">${esc(money(x.taxAmount))}<small>${esc(x.gstRate)}%</small></td></tr>`), '')}
      <dl class="sums"><div><dt>Taxable amount</dt><dd>${esc(money(i.taxableAmount))}</dd></div>
        ${taxes.map(([n, v]) => `<div><dt>${n}</dt><dd>${esc(money(v))}</dd></div>`).join('')}
        <div class="grand"><dt>Total</dt><dd>${esc(money(i.totalAmount))}</dd></div></dl>
      <p class="hint">Demo document with sample data. Not a valid tax invoice.</p></article>
      <div class="actions"><button class="primary" id="print">Print or save as PDF</button></div>`);
    el.querySelector('#print').onclick = () => window.print();
  } catch (error) { toast(error.message, true); }
}
