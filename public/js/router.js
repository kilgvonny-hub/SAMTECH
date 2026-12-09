// Client-Side Router for Animal Friends Studio
import { State } from './state.js';
import { renderHomePage } from './pages/home.js';
import { renderDashboardPage } from './pages/dashboard.js';
import { renderStoryPage } from './pages/story.js';
import { renderScenesPage } from './pages/scenes.js';
import { renderCharactersPage } from './pages/characters.js';
import { renderMusicPage } from './pages/music.js';
import { renderEditorPage } from './pages/editor.js';
import { renderLibraryPage } from './pages/library.js';
import { renderExportPage } from './pages/export.js';
import { renderSettingsPage } from './pages/settings.js';
import { renderHeader } from './components/header.js';
import { renderMobileNav, renderDesktopSidebar } from './components/nav.js';

const routes = {
  home: renderHomePage,
  dashboard: renderDashboardPage,
  story: renderStoryPage,
  scenes: renderScenesPage,
  characters: renderCharactersPage,
  music: renderMusicPage,
  editor: renderEditorPage,
  library: renderLibraryPage,
  export: renderExportPage,
  settings: renderSettingsPage
};

export function getRouteFromHash() {
  const hash = window.location.hash.replace(/^#\/?/, '').toLowerCase();
  return routes[hash] ? hash : 'home';
}

export function navigateTo(routeName) {
  const target = routes[routeName] ? routeName : 'home';
  if (window.location.hash !== `#/${target}`) {
    window.location.hash = `#/${target}`;
  } else {
    renderApp();
  }
}

export function renderApp() {
  const route = getRouteFromHash();
  State.currentRoute = route;

  const appEl = document.getElementById('app');
  if (!appEl) return;

  const pageRenderer = routes[route] || renderHomePage;
  const pageHtml = pageRenderer();

  appEl.innerHTML = `
    <div class="app-layout">
      ${renderDesktopSidebar(route)}
      <div style="flex:1; display:flex; flex-direction:column; min-width:0;">
        ${renderHeader()}
        <main class="main-content">
          ${pageHtml}
        </main>
      </div>
    </div>
    ${renderMobileNav(route)}
  `;

  window.scrollTo(0, 0);
}

// Global exposure for inline onclick handlers
window.navigateTo = navigateTo;
window.addEventListener('hashchange', renderApp);
