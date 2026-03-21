import { session } from './api.js';

export function requireAuth(adminOnly = false) {
  const user = session.load();
  if (!user) { location.href = 'login.html'; return null; }
  if (adminOnly && user.role !== 'admin') { location.href = 'dashboard.html'; return null; }
  return user;
}

export function initLayout(activePage) {
  const user = session.load();
  if (!user) return;

  const isAdmin = user.role === 'admin';

  const customerLinks = [
    { href: 'dashboard.html',   icon: iconDashboard(), label: 'Dashboard'  },
    { href: 'passbook.html',    icon: iconBook(),       label: 'Passbook'   },
    { href: 'transfer.html',    icon: iconTransfer(),   label: 'Transfer'   },
    { href: 'profile.html',     icon: iconUser(),       label: 'Profile'    },
  ];
  const adminLinks = [
    { href: 'admin-panel.html',   icon: iconUsers(),   label: 'Manage Users' },
    { href: 'admin-history.html', icon: iconHistory(), label: 'Audit Log'    },
    { href: 'profile.html',       icon: iconUser(),    label: 'Profile'      },
  ];
  const links = isAdmin ? adminLinks : customerLinks;

  const navHtml = links.map(l => `
    <a href="${l.href}" class="nav-link ${l.href === activePage ? 'active' : ''}">
      ${l.icon} ${l.label}
    </a>`).join('');

  document.getElementById('sidebar').innerHTML = `
    <div class="sidebar-logo">
      <div class="sidebar-logo-inner">
        <div class="flex items-center gap-3">
          <div class="logo-icon">${iconLandmark()}</div>
          <div>
            <div class="logo-text">VBS</div>
            <div class="logo-sub">Virtual Bank</div>
          </div>
        </div>
        <button class="theme-toggle" id="themeToggle" title="Toggle theme">
          <svg id="themeIconSun" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" style="display:none"><circle cx="12" cy="12" r="4"/><path d="M12 2v2M12 20v2M4.93 4.93l1.41 1.41M17.66 17.66l1.41 1.41M2 12h2M20 12h2M6.34 17.66l-1.41 1.41M19.07 4.93l-1.41 1.41"/></svg>
          <svg id="themeIconMoon" xmlns="http://www.w3.org/2000/svg" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/></svg>
        </button>
      </div>
    </div>
    <div class="user-pill">
      <div class="user-pill-label">Signed in as</div>
      <div class="user-pill-name">${user.name || user.username}</div>
      <span class="role-badge ${user.role}">${user.role}</span>
    </div>
    <nav class="sidebar-nav">${navHtml}</nav>
    <div class="sidebar-footer">
      <button class="nav-link sign-out-btn w-full" id="logoutBtn">
        ${iconLogout()} Sign out
      </button>
    </div>`;

  const html = document.documentElement;
  let dark = true;
  const applyTheme = () => {
    html.classList.toggle('light', !dark);
    document.getElementById('themeIconSun').style.display  = dark ? 'none' : '';
    document.getElementById('themeIconMoon').style.display = dark ? '' : 'none';
  };
  document.getElementById('themeToggle').onclick = () => { dark = !dark; applyTheme(); };
  applyTheme();

  document.getElementById('logoutBtn').onclick = () => {
    session.clear();
    location.href = 'login.html';
  };
}

const svg = (d) => `<svg xmlns="http://www.w3.org/2000/svg" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">${d}</svg>`;
const iconLandmark = () => svg('<line x1="3" y1="22" x2="21" y2="22"/><line x1="6" y1="18" x2="6" y2="11"/><line x1="10" y1="18" x2="10" y2="11"/><line x1="14" y1="18" x2="14" y2="11"/><line x1="18" y1="18" x2="18" y2="11"/><polygon points="12 2 20 7 4 7"/>');
const iconDashboard = () => svg('<rect width="7" height="9" x="3" y="3" rx="1"/><rect width="7" height="5" x="14" y="3" rx="1"/><rect width="7" height="9" x="14" y="12" rx="1"/><rect width="7" height="5" x="3" y="16" rx="1"/>');
const iconBook      = () => svg('<path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>');
const iconTransfer  = () => svg('<path d="m16 3 4 4-4 4"/><path d="M20 7H4"/><path d="m8 21-4-4 4-4"/><path d="M4 17h16"/>');
const iconUser      = () => svg('<circle cx="12" cy="8" r="5"/><path d="M20 21a8 8 0 1 0-16 0"/>');
const iconUsers     = () => svg('<path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M22 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/>');
const iconHistory   = () => svg('<path d="M3 3v5h5"/><path d="M3.05 13A9 9 0 1 0 6 5.3L3 8"/><path d="M12 7v5l4 2"/>');
const iconLogout    = () => svg('<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/>');

export { iconLandmark, iconDashboard, iconBook, iconTransfer, iconUser, iconUsers, iconHistory, iconLogout };
