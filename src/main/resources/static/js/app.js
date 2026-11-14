/**
 * ReClaim Common Application & Demo Orchestrator
 */

const API_BASE = '/api';

// Current active demo persona
let currentPersona = localStorage.getItem('reclaim_persona') || 'CUSTOMER';
let currentUserEmail = localStorage.getItem('reclaim_user_email') || 'alex.j@gmail.com';
let currentUserId = localStorage.getItem('reclaim_user_id') || '2';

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

// Render Top Presenter Bar
function initDemoBar() {
  const bar = document.createElement('div');
  bar.className = 'demo-presenter-bar';
  bar.innerHTML = `
    <div class="demo-bar-inner">
      <div class="demo-title-badge">
        <span>⚡</span> <span>LIVE DEMO RUNNER</span>
      </div>
      <div class="demo-steps-nav">
        <a href="/admin.html#register" class="demo-step-btn" title="0:00 Register Laptop">1. Register</a>
        <a href="/passport.html?token=REC-MBP-9011" class="demo-step-btn" title="0:40 Scan QR & Passport">2. Scan & Passport</a>
        <a href="/repair-centre.html" class="demo-step-btn" title="1:15 Log Repair & Parts">3. Log Repair</a>
        <a href="/customer.html#disputes" class="demo-step-btn" title="2:00 Confirm / Dispute">4. Confirm/Dispute</a>
        <a href="/passport.html?token=REC-MBP-9011#ledger" class="demo-step-btn" title="2:40 Verify & Tamper">5. Tamper & Verify</a>
        <a href="/customer.html#circular" class="demo-step-btn" title="3:20 Circular EOL">6. Circular EOL</a>
        <a href="/passport.html?token=REC-DELL-9530" class="demo-step-btn" title="4:20 Final Certificate">7. Certificate</a>
      </div>
      <div class="demo-role-switcher">
        <label style="font-size:0.75rem; color:#a5b4fc; font-weight:600;">Role:</label>
        <select class="demo-role-select" id="demo-role-select" onchange="switchPersona(this.value)">
          <option value="CUSTOMER" ${currentPersona === 'CUSTOMER' ? 'selected' : ''}>👤 Customer (Alex)</option>
          <option value="REPAIR_CENTRE" ${currentPersona === 'REPAIR_CENTRE' ? 'selected' : ''}>🔧 Repair Tech (Apex)</option>
          <option value="LIFECYCLE_PARTNER" ${currentPersona === 'LIFECYCLE_PARTNER' ? 'selected' : ''}>♻️ Recycler (EcoCycle)</option>
          <option value="ADMIN" ${currentPersona === 'ADMIN' ? 'selected' : ''}>🛡️ Auditor (Admin)</option>
          <option value="BUYER" ${currentPersona === 'BUYER' ? 'selected' : ''}>🛒 Buyer (Privacy View)</option>
        </select>
        <button class="demo-btn-danger" onclick="resetDemoData()" title="Reset database to initial state">↺ Reset</button>
      </div>
    </div>
  `;
  document.body.insertBefore(bar, document.body.firstChild);
}

function switchPersona(persona) {
  localStorage.setItem('reclaim_persona', persona);
  currentPersona = persona;

  if (persona === 'CUSTOMER') {
    window.location.href = '/customer.html';
  } else if (persona === 'REPAIR_CENTRE') {
    window.location.href = '/repair-centre.html';
  } else if (persona === 'LIFECYCLE_PARTNER') {
    window.location.href = '/partner.html';
  } else if (persona === 'ADMIN') {
    window.location.href = '/admin.html';
  } else if (persona === 'BUYER') {
    window.location.href = '/passport.html?token=REC-MBP-9011&buyerMode=true';
  }
}

// Document Ready
document.addEventListener('DOMContentLoaded', () => {
  initDemoBar();
});
