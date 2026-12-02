/**
 * ReClaim Common Application, Auth Session & Demo Orchestrator
 */

const API_BASE = '/api';

window.reclaimUser = null;

// Toast Notification
function showToast(message, type = 'info') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  let icon = 'ℹ️';
  if (type === 'success') icon = '✅';
  if (type === 'danger') icon = '⚠️';
  if (type === 'warning') icon = '🔔';

  toast.innerHTML = `<span>${icon}</span> <div>${message}</div>`;
  container.appendChild(toast);

  setTimeout(() => {
    toast.style.opacity = '0';
    toast.style.transform = 'translateX(100%)';
    toast.style.transition = 'all 0.3s ease';
    setTimeout(() => toast.remove(), 300);
  }, 4000);
}

// Fetch Wrapper with error handling
async function fetchJson(endpoint, options = {}) {
  try {
    const res = await fetch(`${API_BASE}${endpoint}`, {
      credentials: 'same-origin',
      headers: {
        'Content-Type': 'application/json',
        ...(options.headers || {})
      },
      ...options
    });

    if (!res.ok) {
      const err = await res.json().catch(() => ({ message: res.statusText }));
      throw new Error(err.message || 'Server error');
    }
    return await res.json();
  } catch (error) {
    console.error(`API Error on ${endpoint}:`, error);
    showToast(error.message, 'danger');
    throw error;
  }
}

async function fetchCurrentSession() {
  try {
    const res = await fetch(`${API_BASE}/auth/me`, { credentials: 'same-origin' });
    if (!res.ok) return null;
    const data = await res.json();
    window.reclaimUser = data.authenticated ? data : null;
    return window.reclaimUser;
  } catch (e) {
    window.reclaimUser = null;
    return null;
  }
}

window.reclaimAuthReady = fetchCurrentSession();

async function signOutReclaim() {
  try {
    await fetch(`${API_BASE}/auth/logout`, { method: 'POST', credentials: 'same-origin' });
  } catch (e) {
    console.warn(e);
  }
  window.reclaimUser = null;
  showToast('Signed out', 'info');
  setTimeout(() => {
    window.location.href = '/login.html';
  }, 300);
}

// Reset Demo Data
async function resetDemoData() {
  if (!confirm("Reset all ReClaim demo data back to clean initial showcase state?")) return;
  try {
    showToast("Resetting demo database...", "info");
    const res = await fetchJson('/demo/reset', { method: 'POST' });
    showToast(res.message || "Demo database reset!", "success");
    setTimeout(() => window.location.reload(), 1000);
  } catch (err) {
    showToast("Failed to reset demo: " + err.message, "danger");
  }
}

function getRoleDisplayName(role) {
  switch (role) {
    case 'CUSTOMER': return 'Customer';
    case 'REPAIR_CENTRE': return 'Repair Tech';
    case 'LIFECYCLE_PARTNER': return 'Recycler Staff';
    case 'ADMIN': return 'Auditor / Admin';
    default: return role;
  }
}

// Update Navbar Links dynamically based on authenticated user's role
function updateNavbarForRole(user) {
  const navUl = document.querySelector('.navbar .nav-links');
  if (!navUl) return;

  const path = window.location.pathname;
  const active = (p) => (path === p || (p === '/index.html' && path === '/')) ? 'class="active"' : '';

  let items = `
    <li><a href="/index.html" ${active('/index.html')}>Home</a></li>
    <li><a href="/scanner.html" ${active('/scanner.html')}>🔍 QR Scanner</a></li>
  `;

  if (user && user.role === 'CUSTOMER') {
    items += `<li><a href="/customer.html" ${active('/customer.html')}>👤 My Garage</a></li>`;
  } else if (user && user.role === 'REPAIR_CENTRE') {
    items += `<li><a href="/repair-centre.html" ${active('/repair-centre.html')}>🔧 Repair Portal</a></li>`;
  } else if (user && user.role === 'LIFECYCLE_PARTNER') {
    items += `<li><a href="/partner.html" ${active('/partner.html')}>♻️ Recycler Portal</a></li>`;
  } else if (user && user.role === 'ADMIN') {
    items += `<li><a href="/admin.html" ${active('/admin.html')}>🛡️ Auditor Admin</a></li>`;
  }

  if (user) {
    items += `
      <li>
        <a href="/login.html" style="background:#f1f5f9; color:#0f172a; font-size:0.82rem;">
          👤 ${user.name.split(' ')[0]} (${getRoleDisplayName(user.role)})
        </a>
      </li>
      <li><a href="#" onclick="signOutReclaim(); return false;" style="color:#b91c1c;">Sign Out</a></li>
    `;
  } else {
    items += `<li><a href="/login.html" ${active('/login.html')} style="background:#0284c7; color:#fff;">🔑 Sign In</a></li>`;
  }

  navUl.innerHTML = items;
}

// Enforce Page-Level Role Access Control
async function requirePageRole(allowedRoles, portalTitle, roleDesc, suggestedEmail) {
  const user = await window.reclaimAuthReady;
  if (user && allowedRoles.includes(user.role)) {
    return user;
  }

  const main = document.querySelector('main.page-container');
  if (main) {
    const currentStatus = user
      ? `You are currently signed in as <strong>${user.name}</strong> (<code>${getRoleDisplayName(user.role)}</code>).`
      : `You are not signed in yet.`;

    main.innerHTML = `
      <div class="card" style="max-width:620px; margin:40px auto; text-align:center; padding:36px 24px;">
        <div style="font-size:3rem; margin-bottom:10px;">🔒</div>
        <h1 style="font-size:1.5rem; font-weight:800; color:var(--dark); margin-bottom:8px;">
          Restricted Portal: ${portalTitle}
        </h1>
        <p style="font-size:0.95rem; color:var(--text-muted); margin-bottom:16px;">
          ${roleDesc}
        </p>
        <div style="background:#f8fafc; border:1px solid var(--border); border-radius:8px; padding:12px; font-size:0.85rem; margin-bottom:20px;">
          ${currentStatus}
        </div>
        <div style="display:flex; justify-content:center; gap:10px; flex-wrap:wrap;">
          <a href="/login.html?redirect=${encodeURIComponent(window.location.pathname)}" class="btn btn-primary">
            🔑 Sign In with Authorized Account
          </a>
          ${suggestedEmail ? `
            <button onclick="demoSignInAndReload('${suggestedEmail}')" class="btn btn-outline">
              ⚡ Quick Demo Login (${suggestedEmail})
            </button>
          ` : ''}
          <a href="/index.html" class="btn btn-outline">← Back Home</a>
        </div>
      </div>
    `;
  }
  return null;
}

async function demoSignInAndReload(email) {
  try {
    await fetchJson('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email, password: 'password123' })
    });
    window.location.reload();
  } catch (e) {
    // toast shown
  }
}

// Render Top Presenter Bar
function initDemoBar(user) {
  const currentRole = user ? user.role : 'GUEST';
  const bar = document.createElement('div');
  bar.className = 'demo-presenter-bar';
  bar.innerHTML = `
    <div class="demo-bar-inner">
      <div class="demo-title-badge">
        <span>⚡</span> <span>DEMO FLOW</span>
      </div>
      <div class="demo-steps-nav">
        <a href="/admin.html#register" class="demo-step-btn" title="Admin registers device & QR">1. Register</a>
        <a href="/passport.html?token=REC-MBP-9011" class="demo-step-btn" title="Scan QR & View Passport">2. Passport</a>
        <a href="/repair-centre.html" class="demo-step-btn" title="Repair Tech logs replaced part">3. Log Repair</a>
        <a href="/customer.html#disputes" class="demo-step-btn" title="Customer confirms or disputes">4. Confirm/Dispute</a>
        <a href="/passport.html?token=REC-MBP-9011&buyerMode=true" class="demo-step-btn" title="Buyer privacy view & tamper audit">5. Buyer / Audit</a>
        <a href="/customer.html#circular" class="demo-step-btn" title="Customer requests recycling/donation">6. Circular EOL</a>
        <a href="/partner.html" class="demo-step-btn" title="Recycler harvests & issues certificate">7. Recycler Cert</a>
      </div>
      <div class="demo-role-switcher">
        <label style="font-size:0.75rem; color:#a5b4fc; font-weight:600;">Switch Account:</label>
        <select class="demo-role-select" id="demo-role-select" onchange="switchDemoAccount(this.value)">
          <option value="GUEST" ${currentRole === 'GUEST' ? 'selected' : ''}>🌐 Public / Guest</option>
          <option value="alex.j@gmail.com" ${user && user.email === 'alex.j@gmail.com' ? 'selected' : ''}>👤 Customer (Alex)</option>
          <option value="sarah.m@gmail.com" ${user && user.email === 'sarah.m@gmail.com' ? 'selected' : ''}>👤 Customer (Sarah)</option>
          <option value="apex@repairs.com" ${currentRole === 'REPAIR_CENTRE' ? 'selected' : ''}>🔧 Repair Tech (Apex)</option>
          <option value="ecocycle@partner.org" ${currentRole === 'LIFECYCLE_PARTNER' ? 'selected' : ''}>♻️ Recycler (EcoCycle)</option>
          <option value="admin@reclaim.org" ${currentRole === 'ADMIN' ? 'selected' : ''}>🛡️ Auditor (Admin)</option>
        </select>
        <button class="demo-btn-danger" onclick="resetDemoData()" title="Reset database to initial state">↺ Reset</button>
      </div>
    </div>
  `;
  document.body.insertBefore(bar, document.body.firstChild);
}

async function switchDemoAccount(emailOrGuest) {
  if (emailOrGuest === 'GUEST') {
    await signOutReclaim();
    return;
  }
  try {
    const user = await fetchJson('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ email: emailOrGuest, password: 'password123' })
    });
    if (user.role === 'CUSTOMER') window.location.href = '/customer.html';
    else if (user.role === 'REPAIR_CENTRE') window.location.href = '/repair-centre.html';
    else if (user.role === 'LIFECYCLE_PARTNER') window.location.href = '/partner.html';
    else if (user.role === 'ADMIN') window.location.href = '/admin.html';
  } catch (e) {
    // Error toast shown
  }
}

// Document Ready
document.addEventListener('DOMContentLoaded', async () => {
  const user = await window.reclaimAuthReady;
  updateNavbarForRole(user);
  initDemoBar(user);
});
