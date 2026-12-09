// Dashboard Page View
import { State } from '../state.js';
import { showToast } from '../components/toast.js';

export function renderDashboardPage() {
  const p = State.currentProject;

  return `
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
      <div>
        <h1 class="card-title" style="font-size:20px; margin:0;">📊 Creator Studio Dashboard</h1>
        <div class="card-subtitle" style="margin:0;">Manage and direct your 3D cartoon nursery rhyme production</div>
      </div>
      <button class="btn btn-primary btn-sm" onclick="window.handleNewProject()">
        ➕ New Project
      </button>
    </div>

    <!-- Active Project Overview Card -->
    <div class="card card-highlight">
      <div style="display:flex; justify-content:space-between; align-items:flex-start; margin-bottom:12px;">
        <div>
          <span class="badge-pill" style="margin-bottom:6px;">Current Active Production</span>
          <h2 style="font-size:18px; font-weight:900; color:var(--primary-dark);">${p.title}</h2>
          <div style="font-size:12px; color:#546E7A;">Audience: <b>${p.targetAudience}</b> • Language: <b>${p.language}</b></div>
        </div>
        <button class="btn btn-secondary btn-sm" onclick="window.navigateTo('editor')">
          ✂️ Open Editor
        </button>
      </div>

      <!-- Quick Metrics Grid -->
      <div style="display:grid; grid-template-columns:repeat(4, 1fr); gap:8px; margin-top:12px; text-align:center;">
        <div style="background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div style="font-size:18px; font-weight:900; color:var(--primary);">${p.story.scenes.length}</div>
          <div style="font-size:10px; font-weight:800; color:#78909C;">SCENES</div>
        </div>
        <div style="background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div style="font-size:18px; font-weight:900; color:var(--secondary);">${p.numberOfCharacters}</div>
          <div style="font-size:10px; font-weight:800; color:#78909C;">ANIMALS</div>
        </div>
        <div style="background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div style="font-size:18px; font-weight:900; color:var(--accent-blue);">${p.durationSeconds}s</div>
          <div style="font-size:10px; font-weight:800; color:#78909C;">DURATION</div>
        </div>
        <div style="background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div style="font-size:18px; font-weight:900; color:#E91E63;">${p.bpm}</div>
          <div style="font-size:10px; font-weight:800; color:#78909C;">BPM</div>
        </div>
      </div>
    </div>

    <!-- Production Workflow Section -->
    <h3 class="card-title" style="margin-bottom:12px;">🎬 Animation Production Pipeline</h3>
    <div class="hub-grid">
      <div class="hub-card" onclick="window.navigateTo('story')">
        <div class="hub-icon-box" style="background:#E8F5E9; color:#2E7D32;">💡</div>
        <div class="hub-name">1. Story & Rhymes</div>
        <div class="hub-desc">Generate AI lyrics & verses</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('scenes')">
        <div class="hub-icon-box" style="background:#E1F5FE; color:#0288D1;">🎬</div>
        <div class="hub-name">2. Scene Director</div>
        <div class="hub-desc">Prompts & camera cuts</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('characters')">
        <div class="hub-icon-box" style="background:#FFF8E1; color:#F57F17;">🦁</div>
        <div class="hub-name">3. Character Studio</div>
        <div class="hub-desc">Maintain consistency</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('music')">
        <div class="hub-icon-box" style="background:#FCE4EC; color:#C2185B;">🎵</div>
        <div class="hub-name">4. Music & Audio</div>
        <div class="hub-desc">120 BPM beat sync & sfx</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('editor')">
        <div class="hub-icon-box" style="background:#EDE7F6; color:#512DA8;">✂️</div>
        <div class="hub-name">5. Timeline Editor</div>
        <div class="hub-desc">Multi-track composition</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('export')">
        <div class="hub-icon-box" style="background:#E0F2F1; color:#00796B;">📦</div>
        <div class="hub-name">6. Export Center</div>
        <div class="hub-desc">Render & download MP4</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('library')">
        <div class="hub-icon-box" style="background:#ECEFF1; color:#455A64;">📁</div>
        <div class="hub-name">My Video Library</div>
        <div class="hub-desc">Archived project drafts</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('settings')">
        <div class="hub-icon-box" style="background:#FFF3E0; color:#E65100;">⚙️</div>
        <div class="hub-name">Project Settings</div>
        <div class="hub-desc">AI API & preferences</div>
      </div>
    </div>
  `;
}

window.handleNewProject = () => {
  const title = prompt('Enter New Project Title:', 'Animal Friends – Safari Party');
  if (title) {
    State.currentProject.title = title;
    State.notify();
    showToast(`Created new project: "${title}"`);
  }
};
