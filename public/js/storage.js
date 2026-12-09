// Animal Friends – Jungle Sing-Along Studio
// Local & Cloud Project Persistence

const STORAGE_KEY = 'animal_friends_projects_v2';

export function loadProjects() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (_) {}
  return null;
}

export function saveProject(project) {
  try {
    let list = loadProjects() || [];
    const idx = list.findIndex(p => p.id === project.id);
    if (idx !== -1) {
      list[idx] = project;
    } else {
      list.unshift(project);
    }
    localStorage.setItem(STORAGE_KEY, JSON.stringify(list));
    
    // Also sync to cloud/backend if available
    fetch('/api/projects', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(project)
    }).catch(() => {});
  } catch (_) {}
}
