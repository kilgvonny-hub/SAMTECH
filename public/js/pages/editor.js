// Video Timeline Editor Page
import { State } from '../state.js';
import { playXylophoneNote, playSfx } from '../audio-engine.js';
import { showToast } from '../components/toast.js';

let timelineTimer = null;

export function renderEditorPage() {
  const p = State.currentProject;
  const scenes = p.story.scenes;

  return `
    <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:16px;">
      <div>
        <h1 class="card-title" style="font-size:20px; margin:0;">✂️ Video Timeline Editor</h1>
        <div class="card-subtitle" style="margin:0;">110s multi-track sequencer with 120 BPM beat sync & live monitor</div>
      </div>
      <button class="btn btn-secondary btn-sm" onclick="window.navigateTo('export')">
        📦 Export MP4
      </button>
    </div>

    <!-- Live Preview Monitor -->
    <div class="video-monitor">
      <img id="editor-monitor-img" src="/assets/images/img_jungle_stage.jpg" alt="Video Monitor" class="monitor-canvas">
      <div class="monitor-overlay-hud" id="editor-timecode">00:00 / 01:50</div>
      <div class="monitor-bpm-badge">🥁 120 BPM</div>
    </div>

    <!-- Transport Controls Bar -->
    <div class="card" style="padding:12px; margin-bottom:14px;">
      <div style="display:flex; align-items:center; justify-content:space-between;">
        <button class="btn btn-outline btn-sm" onclick="window.handleEditorRewind()">⏮ 00:00</button>
        <button class="play-round-btn" id="btn-editor-play" onclick="window.handleEditorPlayToggle()">
          ▶
        </button>
        <button class="btn btn-outline btn-sm" onclick="window.handleEditorForward()">⏩ +10s</button>
      </div>
    </div>

    <!-- Multi-Track Sequencer Panel -->
    <div class="timeline-panel">
      <div class="timeline-header">
        <span style="font-size:12px; font-weight:800; color:#81D4FA;">MULTI-TRACK SEQUENCE</span>
        <span style="font-size:11px; font-family:monospace; color:#A7FFEB;">SNAP: 1/4 BEAT (500ms)</span>
      </div>

      <!-- Track 1: Video Scenes -->
      <div class="track-label">🎬 Video Track (Scenes & Cuts)</div>
      <div class="track-row">
        ${scenes.map((scene, i) => `
          <div class="timeline-clip ${State.activeSceneIndex === i ? 'active' : ''}" onclick="window.handleClipClick(${i})">
            <div style="font-size:10px; font-weight:900; color:#FFE082;">SCENE ${scene.number}</div>
            <div style="font-size:11px; font-weight:bold; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">
              ${scene.title}
            </div>
            <div style="font-size:10px; color:#B0BEC5;">⏱ ${scene.duration}s</div>
          </div>
        `).join('')}
      </div>

      <!-- Track 2: Nursery Rhyme Music -->
      <div class="track-label" style="color:#C5E1A5;">🎵 Melody & Rhyme Track (120 BPM)</div>
      <div class="track-row">
        <div class="timeline-clip" style="background:#2E7D32; min-width:320px; border-color:#81C784;">
          <div style="font-size:11px; font-weight:bold;">🎹 Animal Friends Jungle Rhyme (C Major)</div>
          <div style="font-size:10px; color:#C8E6C9;">Procedural Marimba & Flute • 120 BPM</div>
        </div>
      </div>

      <!-- Track 3: Sound Effects Foley -->
      <div class="track-label" style="color:#FFE082;">💥 Animal SFX Track</div>
      <div class="track-row">
        <div class="timeline-clip" style="min-width:100px; background:#455A64;">🦁 Roar (0:15)</div>
        <div class="timeline-clip" style="min-width:100px; background:#455A64;">🐘 Splash (0:35)</div>
        <div class="timeline-clip" style="min-width:100px; background:#455A64;">🐵 Rattle (0:55)</div>
        <div class="timeline-clip" style="min-width:100px; background:#455A64;">👏 Claps (1:15)</div>
      </div>

      <!-- Track 4: Karaoke Subtitles -->
      <div class="track-label" style="color:#FFAB91;">💬 Subtitles & Lyrics Track</div>
      <div class="track-row">
        <div class="timeline-clip" style="min-width:180px; background:#D84315;">
          <div style="font-size:10px; font-weight:bold;">Welcome to Animal Friends!</div>
        </div>
        <div class="timeline-clip" style="min-width:180px; background:#D84315;">
          <div style="font-size:10px; font-weight:bold;">Clap paws and stomp feet!</div>
        </div>
      </div>
    </div>
  `;
}

window.handleClipClick = (i) => {
  State.activeSceneIndex = i;
  const scene = State.currentProject.story.scenes[i];
  const monitorImg = document.getElementById('editor-monitor-img');
  if (monitorImg && scene) {
    if (scene.character.includes('Lion')) {
      monitorImg.src = '/assets/images/img_animal_lion.jpg';
    } else if (scene.character.includes('Elephant')) {
      monitorImg.src = '/assets/images/img_animal_elephant.jpg';
    } else {
      monitorImg.src = '/assets/images/img_jungle_stage.jpg';
    }
  }
  showToast(`Scrubbed to Scene ${i + 1}: ${scene.title}`);
};

window.handleEditorPlayToggle = () => {
  const btn = document.getElementById('btn-editor-play');
  const hud = document.getElementById('editor-timecode');

  if (State.isPlayingTimeline) {
    clearInterval(timelineTimer);
    State.isPlayingTimeline = false;
    if (btn) btn.innerText = '▶';
  } else {
    State.isPlayingTimeline = true;
    if (btn) btn.innerText = '⏸';
    timelineTimer = setInterval(() => {
      State.timelineCurrentTime += 1;
      if (State.timelineCurrentTime > 110) State.timelineCurrentTime = 0;

      const mins = Math.floor(State.timelineCurrentTime / 60).toString().padStart(2, '0');
      const secs = (State.timelineCurrentTime % 60).toString().padStart(2, '0');
      if (hud) hud.innerText = `${mins}:${secs} / 01:50`;

      // Cycle active scene preview
      const idx = Math.floor(State.timelineCurrentTime / 20) % State.currentProject.story.scenes.length;
      window.handleClipClick(idx);
    }, 1000);
  }
};

window.handleEditorRewind = () => {
  State.timelineCurrentTime = 0;
  const hud = document.getElementById('editor-timecode');
  if (hud) hud.innerText = `00:00 / 01:50`;
  window.handleClipClick(0);
  showToast('Rewound to 00:00');
};

window.handleEditorForward = () => {
  State.timelineCurrentTime = Math.min(110, State.timelineCurrentTime + 10);
  const mins = Math.floor(State.timelineCurrentTime / 60).toString().padStart(2, '0');
  const secs = (State.timelineCurrentTime % 60).toString().padStart(2, '0');
  const hud = document.getElementById('editor-timecode');
  if (hud) hud.innerText = `${mins}:${secs} / 01:50`;
};
