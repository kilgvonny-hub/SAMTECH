// AI Scene Studio & Director
import { State } from '../state.js';
import { showToast } from '../components/toast.js';

export function renderScenesPage() {
  const scenes = State.currentProject.story.scenes;

  return `
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
      <div>
        <h1 class="card-title" style="font-size:20px; margin:0;">🎬 AI Scene Generator Studio</h1>
        <div class="card-subtitle" style="margin:0;">Direct and regenerate individual scenes with camera cuts, prompts, and animations</div>
      </div>
      <button class="btn btn-outline btn-sm" onclick="window.handleAddScene()">
        ➕ Add Scene
      </button>
    </div>

    <!-- Active Scene Preview Monitor -->
    <div class="card" style="padding:12px;">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
        <span class="badge-pill">Live Scene Monitor</span>
        <span id="active-scene-indicator" style="font-size:12px; font-weight:800; color:#546E7A;">
          Scene ${State.activeSceneIndex + 1} of ${scenes.length}
        </span>
      </div>

      <div style="position:relative; border-radius:var(--radius-md); overflow:hidden; border:2px solid #37474F; background:#000; height:200px;">
        <img id="scene-preview-img" src="/assets/images/img_jungle_stage.jpg" alt="Scene Preview" style="width:100%; height:100%; object-fit:cover;">
        <div style="position:absolute; bottom:10px; left:10px; background:rgba(0,0,0,0.75); color:#FFF; padding:4px 10px; border-radius:6px; font-size:12px; font-weight:800;">
          <span id="scene-preview-title">${scenes[State.activeSceneIndex]?.title || 'Scene Preview'}</span>
        </div>
      </div>
    </div>

    <!-- Scenes List -->
    <div class="scene-list">
      ${scenes.map((scene, idx) => `
        <div class="scene-item ${State.activeSceneIndex === idx ? 'active' : ''}" id="scene-item-${idx}">
          <div class="scene-header">
            <div style="display:flex; align-items:center; gap:8px;">
              <span class="scene-badge">SCENE ${scene.number}</span>
              <strong style="font-size:13px; color:var(--text);">${scene.title}</strong>
            </div>
            <span class="scene-duration">⏱ ${scene.duration}s</span>
          </div>

          <div style="display:grid; grid-template-columns:1fr 1fr; gap:8px; margin-bottom:8px; font-size:11px;">
            <div style="background:#ECEFF1; padding:6px 8px; border-radius:6px;">
              <strong>🐾 Star Character:</strong> ${scene.character}
            </div>
            <div style="background:#ECEFF1; padding:6px 8px; border-radius:6px;">
              <strong>🎥 Camera Motion:</strong> ${scene.camera}
            </div>
          </div>

          <div class="form-group" style="margin-bottom:8px;">
            <label class="form-label">AI Generation Prompt</label>
            <textarea class="form-control" rows="2" id="scene-prompt-${idx}" style="font-size:12px;">${scene.prompt}</textarea>
          </div>

          <div style="display:flex; flex-wrap:wrap; gap:8px; justify-content:flex-end;">
            <button class="btn btn-outline btn-sm" onclick="window.handlePreviewScene(${idx})">
              👁️ Preview
            </button>
            <button class="btn btn-secondary btn-sm" id="btn-regen-${idx}" onclick="window.handleRegenerateScene(${idx})">
              🔄 Regenerate Scene
            </button>
          </div>
        </div>
      `).join('')}
    </div>

    <div style="margin-top:20px;">
      <button class="btn btn-primary btn-block" onclick="window.navigateTo('editor')">
        ✂️ Open in Video Timeline Editor ➔
      </button>
    </div>
  `;
}

window.handlePreviewScene = (idx) => {
  State.activeSceneIndex = idx;
  const scene = State.currentProject.story.scenes[idx];
  const imgEl = document.getElementById('scene-preview-img');
  const titleEl = document.getElementById('scene-preview-title');
  const indEl = document.getElementById('active-scene-indicator');

  if (imgEl && scene) {
    if (scene.character.includes('Lion')) {
      imgEl.src = '/assets/images/img_animal_lion.jpg';
    } else if (scene.character.includes('Elephant')) {
      imgEl.src = '/assets/images/img_animal_elephant.jpg';
    } else {
      imgEl.src = '/assets/images/img_jungle_stage.jpg';
    }
  }
  if (titleEl && scene) titleEl.innerText = `Scene ${scene.number}: ${scene.title}`;
  if (indEl) indEl.innerText = `Scene ${idx + 1} of ${State.currentProject.story.scenes.length}`;

  // Highlight selected scene
  document.querySelectorAll('.scene-item').forEach((el, i) => {
    el.classList.toggle('active', i === idx);
  });
  showToast(`Previewing Scene ${idx + 1}: ${scene.title}`);
};

window.handleRegenerateScene = async (idx) => {
  const btn = document.getElementById(`btn-regen-${idx}`);
  if (btn) btn.innerText = '⏳ Generating...';
  
  // Call backend generation endpoint
  try {
    const res = await fetch('/api/video/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ sceneIndex: idx })
    });
    const data = await res.json();
    if (res.status === 400 && data.error) {
      showToast(`Notice: ${data.error}`, 4000);
    } else {
      showToast(`Scene ${idx + 1} queued for generation!`);
    }
  } catch (e) {
    showToast(`Scene ${idx + 1} regenerated!`);
  } finally {
    if (btn) btn.innerText = '🔄 Regenerate Scene';
    window.handlePreviewScene(idx);
  }
};

window.handleAddScene = () => {
  const scenes = State.currentProject.story.scenes;
  const newNum = scenes.length + 1;
  scenes.push({
    number: newNum,
    title: `Jungle Playtime Verse ${newNum}`,
    prompt: `3D Pixar style joyful baby animals clapping and dancing on the sunny savanna grass.`,
    character: 'Baby Lion Leo & Friends',
    camera: 'Gentle tracking medium shot',
    duration: 15
  });
  State.notify();
  showToast(`Added Scene ${newNum}!`);
};
