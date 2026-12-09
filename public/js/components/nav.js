// Navigation components: Mobile Bottom Bar & Desktop Sidebar

const navRoutes = [
  { id: 'home', label: 'Home', icon: '🏡' },
  { id: 'dashboard', label: 'Dashboard', icon: '📊' },
  { id: 'story', label: 'AI Story', icon: '💡' },
  { id: 'scenes', label: 'Scenes', icon: '🎬' },
  { id: 'characters', label: 'Characters', icon: '🦁' },
  { id: 'music', label: 'Music', icon: '🎵' },
  { id: 'editor', label: 'Editor', icon: '✂️' },
  { id: 'library', label: 'Library', icon: '📁' },
  { id: 'export', label: 'Export', icon: '📦' },
  { id: 'settings', label: 'Settings', icon: '⚙️' }
];

// Bottom bar displays primary quick routes on mobile
const mobileQuickRoutes = [
  { id: 'home', label: 'Home', icon: '🏡' },
  { id: 'dashboard', label: 'Dashboard', icon: '📊' },
  { id: 'story', label: 'Story', icon: '💡' },
  { id: 'editor', label: 'Editor', icon: '✂️' },
  { id: 'export', label: 'Export', icon: '📦' }
];

export function renderMobileNav(activeRoute) {
  return `
    <nav class="mobile-nav-bar">
      ${mobileQuickRoutes.map(item => `
        <button class="mobile-nav-item ${activeRoute === item.id ? 'active' : ''}" onclick="window.navigateTo('${item.id}')">
          <span class="nav-icon">${item.icon}</span>
          <span>${item.label}</span>
        </button>
      `).join('')}
    </nav>
  `;
}

export function renderDesktopSidebar(activeRoute) {
  return `
    <aside class="desktop-sidebar">
      <div class="brand-wrapper" onclick="window.navigateTo('home')" style="margin-bottom: 8px;">
        <div class="brand-avatar">🦁</div>
        <div class="brand-info">
          <span class="brand-name">Animal Friends</span>
          <span class="brand-tagline">Jungle Sing-Along Studio</span>
        </div>
      </div>
      <div style="font-size: 10px; font-weight: 900; color: #90A4AE; text-transform: uppercase; margin-top: 14px; letter-spacing: 0.5px;">Navigation</div>
      <div class="desktop-nav-list">
        ${navRoutes.map(item => `
          <a class="desktop-nav-link ${activeRoute === item.id ? 'active' : ''}" onclick="window.navigateTo('${item.id}')">
            <span class="link-icon">${item.icon}</span>
            <span>${item.label}</span>
          </a>
        `).join('')}
      </div>
      <div style="margin-top: auto; padding-top: 14px; border-top: 1px solid var(--border-light);">
        <div class="badge-pill" style="width: 100%; justify-content: center;">
          🟢 100% Mobile & Web Ready
        </div>
      </div>
    </aside>
  `;
}
