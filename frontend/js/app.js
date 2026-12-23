import { api, session } from './api.js';
import { closeDialog, esc, field, openForm, toast } from './ui.js';
import { dashboard } from './pages/dashboard.js';
import { orders } from './pages/orders.js';
import { invoices } from './pages/invoices.js';
import { customers } from './pages/customers.js';
import { parts } from './pages/parts.js';

const routes = { dashboard, orders, invoices, customers, parts };
const root = document.getElementById('page');

function renderAccount() {
  const user = session.get();
  const account = document.getElementById('account');
  account.innerHTML = user
    ? `<span>${esc(user.fullName)}</span><button class="link">Sign out</button>`
    : '<button class="link">Sign in</button>';
  account.querySelector('button').onclick = () => {
    if (!user) return signIn();
    session.clear();
    location.hash = '#/dashboard';
    renderAccount();
  };
}

function signIn() {
  const form = openForm('Sign in',
    `<p class="hint">Just looking? Use the demo account.</p>
     ${field('Username', 'username', '', 'required autocomplete="username"')}
     ${field('Password', 'password', '', 'required type="password" autocomplete="current-password"')}`,
    'Sign in', async (values) => {
      session.set(await api('/api/auth/login', { method: 'POST', body: values }));
      closeDialog();
      toast('Signed in');
      renderAccount();
      route();
    });
  const demo = document.createElement('button');
  demo.type = 'button';
  demo.textContent = 'Use demo account';
  demo.onclick = () => {
    form.username.value = 'demo';
    form.password.value = 'demo1234';
    form.requestSubmit();
  };
  form.append(demo);
}

function route() {
  const name = location.hash.replace('#/', '') || 'dashboard';
  const page = routes[name] ? name : 'dashboard'; // the dashboard is the landing page
  document.querySelectorAll('#nav a').forEach((a) => {
    if (a.hash === `#/${page}`) a.setAttribute('aria-current', 'page');
    else a.removeAttribute('aria-current');
  });
  closeDialog();
  if (page !== 'dashboard' && !session.get()) {
    root.innerHTML = '<div class="gate"><h1>Sign in to continue</h1><p>The dashboard is open to everyone. Orders, invoices, customers and parts need an account.</p><button class="primary">Sign in</button></div>';
    root.querySelector('button').onclick = signIn;
    signIn();
    return;
  }
  routes[page](root);
}

window.addEventListener('hashchange', route);
window.addEventListener('session-ended', () => { renderAccount(); route(); toast('Your session ended. Sign in again.', true); });
renderAccount();
route();
