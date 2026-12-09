// Header Component for Website

export function renderHeader() {
  return `
    <header class="website-header">
      <div class="brand-wrapper" onclick="window.navigateTo('home')">
        <div class="brand-avatar">🦁</div>
        <div class="brand-info">
          <span class="brand-name">Animal Friends</span>
          <span class="brand-tagline">Jungle Sing-Along Studio</span>
        </div>
      </div>
      <div class="header-actions">
        <span class="badge-pill">🎶 120 BPM</span>
        <button class="btn btn-secondary btn-sm" onclick="window.navigateTo('editor')">
          🎬 Studio
        </button>
      </div>
    </header>
  `;
}
