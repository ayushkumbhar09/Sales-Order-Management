import { api } from '../api.js';
import { badge, date, esc, money, shortMoney, table } from '../ui.js';

const RETRY_MS = 5000;
const MAX_TRIES = 36; // about three minutes, enough for a sleeping free server to start

export async function dashboard(root) {
  root.innerHTML = '<header class="page-head"><h1>Dashboard</h1></header><p class="empty" id="wait">Loading…</p>';
  const wait = root.querySelector('#wait');
  for (let attempt = 1; ; attempt++) {
    try {
      const data = await api('/api/dashboard');
      if (wait.isConnected) render(root, data);
      return;
    } catch (error) {
      if (!wait.isConnected) return; // the user moved to another page
      const waking = error.status === 0 || error.status >= 500;
      if (!waking || attempt >= MAX_TRIES) { wait.textContent = `${error.message} Reload the page to try again.`; return; }
      wait.textContent = 'Starting the server. On free hosting this can take a minute or two…';
      await new Promise((done) => setTimeout(done, RETRY_MS));
    }
  }
}

function render(root, d) {
  const max = Math.max(...d.monthlyRevenue.map((m) => m.amount), 1);
  const bars = d.monthlyRevenue.map((m) => {
    const name = new Date(`${m.month}-01T00:00`).toLocaleDateString('en-IN', { month: 'short' });
    return `<li title="${esc(money(m.amount))}"><b>${esc(shortMoney(m.amount))}</b><i style="--share:${m.amount / max}"></i><span>${esc(name)}</span></li>`;
  }).join('');
  const stages = ['CREATED', 'CONFIRMED', 'INVOICED', 'CANCELLED']
    .map((s) => `<li>${badge(s)}<b>${esc(d.ordersByStatus[s])}</b></li>`).join('');
  const recent = d.recentOrders.map((o) => `<tr><td>${esc(o.orderNumber)}</td><td>${esc(o.customerName)}</td><td class="date">${esc(date(o.orderDate))}</td><td>${badge(o.status)}</td><td class="num">${esc(money(o.totalAmount))}</td></tr>`);
  const low = d.lowStockParts.map((p) => `<li><div><b>${esc(p.name)}</b><span>${esc(p.partNumber)}</span></div><div class="num"><b>${esc(p.stockQuantity)} left</b><span>reorder at ${esc(p.reorderLevel)}</span></div></li>`).join('');

  root.innerHTML = `
    <header class="page-head"><h1>Dashboard</h1><p>Sample data for a made-up company</p></header>
    <section class="overview">
      <div class="revenue">
        <h2>Invoiced this month, with GST</h2>
        <p class="figure">${esc(money(d.revenueThisMonth))}</p>
        <ol class="bars" aria-label="Invoiced amount for the last six months">${bars}</ol>
      </div>
      <div class="pipeline">
        <h2>Orders by stage</h2>
        <ul class="stages">${stages}</ul>
        <dl><div><dt>Open orders</dt><dd>${esc(d.openOrders)}</dd></div><div><dt>Customers</dt><dd>${esc(d.totalCustomers)}</dd></div><div><dt>Low stock parts</dt><dd>${esc(d.lowStockCount)}</dd></div></dl>
      </div>
    </section>
    <section class="split">
      <div><h2>Recent orders</h2>${table(['Order', 'Customer', 'Date', 'Status', { label: 'Before GST', num: true }], recent, 'No orders yet.')}</div>
      <div><h2>Reorder soon</h2>${low ? `<ul class="low">${low}</ul>` : '<p class="empty">All parts are above their reorder level.</p>'}</div>
    </section>`;
}
