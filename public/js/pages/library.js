// Project Library Page
import { State } from '../state.js';
import { showToast } from '../components/toast.js';

export function renderLibraryPage() {
  const p = State.currentProject;

  return `
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
      <div>
        <h1 class="card-title" style="font-size:20px; margin:0;">📁 My Video Project Library</h1>
        <div class="card-subtitle" style="margin:0;">Stored local and cloud animations, draft nursery rhymes, and exports</div>
      </div>
      <button class="btn btn-primary btn-sm" onclick="window.navigateTo('dashboard')">
        ➕ New Project
      </button>
    </div>

    <!-- Project List -->
    <div class="card card-highlight">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
        <span class="badge-pill">ACTIVE PROJECT</span>
        <span style="font-size:11px; font-weight:800; color:#546E7A;">Last edited: Today</span>
      </div>

      <h2 style="font-size:16px; font-weight:900; color:var(--primary-dark);">${p.title}</h2>
      <p style="font-size:12px; color:#546E7A; margin-bottom:12px;">
        ${p.story.scenes.length} Scenes • 110 Seconds • 120 BPM • ${p.targetAudience}
      </p>

      <div style="display:flex; flex-wrap:wrap; gap:8px;">
        <button class="btn btn-secondary btn-sm" onclick="window.navigateTo('editor')">
          ✂️ Open Editor
        </button>
        <button class="btn btn-outline btn-sm" onclick="window.navigateTo('export')">
          📦 Export MP4
        </button>
        <button class="btn btn-outline btn-sm" onclick="window.handleDuplicateProject()">
          📑 Duplicate
        </button>
      </div>
    </div>

    <!-- Sample Archived Projects -->
    <div class="card">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
        <span style="font-size:11px; font-weight:900; color:#78909C; background:#ECEFF1; padding:2px 8px; border-radius:10px;">ARCHIVED</span>
        <span style="font-size:11px; color:#78909C;">Saved draft</span>
      </div>
      <h3 style="font-size:15px; font-weight:900; color:#37474F;">🦁 Little Lion Goes to the Waterhole</h3>
      <p style="font-size:12px; color:#78909C; margin-bottom:12px;">
        4 Scenes • 60 Seconds • Toddler Rhyme
      </p>
      <div style="display:flex; gap:8px;">
        <button class="btn btn-outline btn-sm" onclick="window.handleLoadArchived()">
          📂 Load Draft
        </button>
      </div>
    </div>
  `;
}

window.handleDuplicateProject = () => {
  showToast(`Duplicated: "${State.currentProject.title} (Copy)"`);
};

window.handleLoadArchived = () => {
  State.currentProject.title = "Little Lion Goes to the Waterhole";
  State.notify();
  showToast("Loaded archived project!");
  window.navigateTo('editor');
};
