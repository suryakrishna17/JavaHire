// Minimal progressive enhancement — zero framework runtime required
document.addEventListener('DOMContentLoaded', () => {
  // Mobile nav toggle
  const header = document.querySelector('.site-header');
  const toggle = document.querySelector('[data-nav-toggle]');
  if (header && toggle) {
    toggle.addEventListener('click', () => {
      const open = header.classList.toggle('nav-open');
      toggle.setAttribute('aria-expanded', String(open));
    });
  }

  // Dismiss flash banners
  document.querySelectorAll('[data-dismiss]').forEach((btn) => {
    btn.addEventListener('click', () => btn.closest('.alert')?.remove());
  });

  // Registration role toggle (show company fields only for Recruiter)
  const roleInputs = document.querySelectorAll('input[name="role"]');
  const companyBlock = document.getElementById('recruiter-company-fields');
  if (roleInputs.length && companyBlock) {
    const syncRole = () => {
      const checked = document.querySelector('input[name="role"]:checked');
      const isRecruiter = checked && checked.value === 'RECRUITER';
      companyBlock.hidden = !isRecruiter;
      companyBlock.querySelectorAll('input[data-required-recruiter]').forEach((el) => {
        el.required = isRecruiter;
      });
    };
    roleInputs.forEach((input) => input.addEventListener('change', syncRole));
    syncRole();
  }

  // One-click demo account fill on login page
  document.querySelectorAll('[data-fill-email]').forEach((btn) => {
    btn.addEventListener('click', () => {
      const emailEl = document.getElementById('username');
      const passEl = document.getElementById('password');
      if (emailEl && passEl) {
        emailEl.value = btn.getAttribute('data-fill-email');
        passEl.value = btn.getAttribute('data-fill-password');
        emailEl.focus();
      }
    });
  });

  // Resume file selection hint
  document.querySelectorAll('input[type="file"][data-filename-target]').forEach((input) => {
    input.addEventListener('change', () => {
      const target = document.getElementById(input.getAttribute('data-filename-target'));
      if (target && input.files && input.files[0]) {
        target.textContent = 'Selected: ' + input.files[0].name;
      }
    });
  });

  // Confirm destructive actions
  document.querySelectorAll('[data-confirm]').forEach((el) => {
    el.addEventListener('submit', (e) => {
      if (!window.confirm(el.getAttribute('data-confirm'))) {
        e.preventDefault();
      }
    });
  });
});
