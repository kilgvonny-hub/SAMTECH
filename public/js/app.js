// Animal Friends – Jungle Sing-Along Studio
// Main Website Application Entry Point

import { State } from './state.js';
import { renderApp, getRouteFromHash } from './router.js';
import { loadProjects } from './storage.js';

document.addEventListener('DOMContentLoaded', () => {
  // 1. Initialize local projects cache if existing
  const saved = loadProjects();
  if (saved && saved.length > 0) {
    State.currentProject = saved[0];
    State.projectsList = saved;
  }

  // 2. Initial route render
  renderApp();

  // 3. Register Service Worker for offline capability & fast caching
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('/service-worker.js').catch(() => {});
  }
});
