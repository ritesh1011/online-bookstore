/* Online Book Store - Main JS */

// ── Alert auto-dismiss ────────────────────
document.querySelectorAll('.alert[data-dismiss]').forEach(el => {
  setTimeout(() => el.style.display = 'none', 4000);
});

// ── Cart quantity controls ────────────────
function adjustQty(bookId, delta) {
  const input = document.getElementById('qty-' + bookId);
  if (!input) return;
  let v = parseInt(input.value) + delta;
  if (v < 1) v = 1;
  if (v > 99) v = 99;
  input.value = v;
}

// ── Form validation helpers ───────────────
function validateRegisterForm(form) {
  const username = form.username.value.trim();
  const email    = form.email.value.trim();
  const password = form.password.value;
  const confirm  = form.confirmPassword.value;
  const fullName = form.fullName.value.trim();

  if (username.length < 3) {
    showError('Username must be at least 3 characters.'); return false;
  }
  if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    showError('Username: letters, numbers, underscore only.'); return false;
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    showError('Enter a valid email address.'); return false;
  }
  if (fullName.length < 2) {
    showError('Full name is required.'); return false;
  }
  if (password.length < 8) {
    showError('Password must be at least 8 characters.'); return false;
  }
  if (!/[A-Z]/.test(password)) {
    showError('Password must contain at least one uppercase letter.'); return false;
  }
  if (!/[0-9]/.test(password)) {
    showError('Password must contain at least one number.'); return false;
  }
  if (password !== confirm) {
    showError('Passwords do not match.'); return false;
  }
  return true;
}

function showError(msg) {
  let el = document.getElementById('js-error');
  if (!el) {
    el = document.createElement('div');
    el.id = 'js-error';
    el.className = 'alert alert-danger';
    const form = document.querySelector('form');
    form && form.prepend(el);
  }
  el.textContent = '⚠ ' + msg;
  el.style.display = 'flex';
  el.scrollIntoView({ behavior: 'smooth', block: 'nearest' });
}

// ── Password strength indicator ───────────
const pwInput = document.getElementById('password');
const pwStrength = document.getElementById('pw-strength');
if (pwInput && pwStrength) {
  pwInput.addEventListener('input', () => {
    const v = pwInput.value;
    let score = 0;
    if (v.length >= 8)        score++;
    if (/[A-Z]/.test(v))      score++;
    if (/[0-9]/.test(v))      score++;
    if (/[^A-Za-z0-9]/.test(v)) score++;
    const labels = ['', 'Weak', 'Fair', 'Good', 'Strong'];
    const colors = ['', '#e74c3c', '#e67e22', '#f1c40f', '#27ae60'];
    pwStrength.textContent = v ? labels[score] : '';
    pwStrength.style.color  = colors[score];
  });
}

// ── Checkout address validation ───────────
const checkoutForm = document.getElementById('checkout-form');
if (checkoutForm) {
  checkoutForm.addEventListener('submit', e => {
    const addr = checkoutForm.shippingAddress.value.trim();
    if (addr.length < 10) {
      e.preventDefault();
      showError('Please enter a complete shipping address (at least 10 characters).');
    }
  });
}

// ── Admin: confirm delete / toggle ───────
document.querySelectorAll('[data-confirm]').forEach(btn => {
  btn.addEventListener('click', e => {
    if (!confirm(btn.dataset.confirm)) e.preventDefault();
  });
});

// ── Quantity input: allow only numbers ────
document.querySelectorAll('input[type=number]').forEach(input => {
  input.addEventListener('keydown', e => {
    if (['-','e','E','+'].includes(e.key)) e.preventDefault();
  });
});

// ── Auto-submit qty change form on blur ───
document.querySelectorAll('.qty-auto-submit').forEach(input => {
  input.addEventListener('change', () => {
    input.closest('form') && input.closest('form').submit();
  });
});

// ── Toast notification ────────────────────
function showToast(msg, type='success') {
  const t = document.createElement('div');
  t.className = `alert alert-${type}`;
  t.style.cssText = 'position:fixed;bottom:24px;right:24px;z-index:9999;min-width:280px;animation:slideUp .3s ease';
  t.textContent = msg;
  document.body.appendChild(t);
  setTimeout(() => t.remove(), 3500);
}
