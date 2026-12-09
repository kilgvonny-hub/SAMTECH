// Home Page View
import { State } from '../state.js';
import { playXylophoneNote, playSfx, toggleJungleSong } from '../audio-engine.js';
import { speakCharacterLine } from '../speech-engine.js';
import { showToast } from '../components/toast.js';

export function renderHomePage() {
  return `
    <div class="hero-card">
      <span class="hero-tag">🌟 Magical Kids Animation & Nursery Rhymes</span>
      <h1 class="hero-heading">Animal Friends – Jungle Sing-Along Studio</h1>
      <p class="hero-text">
        Welcome to the joyful musical adventure! Join our baby lion, elephant, monkey, and giraffe in an educational 3D cartoon nursery rhyme experience. Create, produce, and sing along directly in your mobile web browser!
      </p>
      <div class="hero-pills-row">
        <span class="hero-pill">🎵 120 BPM Beat Sync</span>
        <span class="hero-pill">🦁 6 Consistent Characters</span>
        <span class="hero-pill">🎬 4K / 1080p Video Export</span>
        <span class="hero-pill">📱 Mobile Browser Native</span>
      </div>
      <div class="hero-btn-group">
        <button class="btn btn-secondary" onclick="window.navigateTo('dashboard')">
          🚀 Open Studio Dashboard
        </button>
        <button class="btn btn-outline" style="border-color: #FFF; color: #FFF;" onclick="window.navigateTo('editor')">
          ✂️ Multi-Track Editor
        </button>
      </div>
    </div>

    <!-- Quick Tool Hub -->
    <h2 class="card-title" style="margin-bottom: 12px;">🌟 Production Quick Launch</h2>
    <div class="hub-grid">
      <div class="hub-card" onclick="window.navigateTo('story')">
        <div class="hub-icon-box" style="background:#E8F5E9; color:#2E7D32;">💡</div>
        <div class="hub-name">AI Story Generator</div>
        <div class="hub-desc">Rhymes & Scripting</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('scenes')">
        <div class="hub-icon-box" style="background:#E1F5FE; color:#0288D1;">🎬</div>
        <div class="hub-name">AI Scene Studio</div>
        <div class="hub-desc">Prompt & Camera Director</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('characters')">
        <div class="hub-icon-box" style="background:#FFF8E1; color:#F57F17;">🦁</div>
        <div class="hub-name">Character Studio</div>
        <div class="hub-desc">Consistency & Models</div>
      </div>
      <div class="hub-card" onclick="window.navigateTo('music')">
        <div class="hub-icon-box" style="background:#FCE4EC; color:#C2185B;">🎵</div>
        <div class="hub-name">Music Studio</div>
        <div class="hub-desc">Xylophone & SFX</div>
      </div>
    </div>

    <!-- Kids Sing-Along Interactive Stage -->
    <div class="card card-highlight">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
        <h3 class="card-title" style="margin:0;">🎤 Toddler Karaoke Sing-Along Playroom</h3>
        <button class="btn btn-secondary btn-sm" id="btn-toggle-song" onclick="window.handleToggleMelody()">
          ▶ Start Rhyme
        </button>
      </div>

      <div style="position:relative; border-radius:var(--radius-md); overflow:hidden; border:2px solid #FFB300; margin-bottom:14px;">
        <img src="/assets/images/img_jungle_stage.jpg" alt="Jungle Stage" style="width:100%; height:180px; object-fit:cover;">
        <div style="position:absolute; bottom:8px; left:10px; background:rgba(0,0,0,0.7); color:white; padding:4px 8px; border-radius:6px; font-weight:800; font-size:12px;">
          🦁 Baby Animals Jungle Stage
        </div>
      </div>

      <div class="karaoke-box">
        <div style="font-size:11px; font-weight:900; color:#E65100; letter-spacing:1px; margin-bottom:6px;">🎵 SING WITH LEO, ELLIE, MILO & GIGI 🎵</div>
        <div class="karaoke-lyric active" id="karaoke-line">"Welcome to the magical Animal Friends! 🦁🐘🐵🦒"</div>
        <div style="margin-top:10px; display:flex; justify-content:center; gap:8px;">
          <button class="btn btn-secondary btn-sm" onclick="window.handleClapHands()">
            👏 Clap Hands! (<span id="home-clap-count">0</span>)
          </button>
          <button class="btn btn-outline btn-sm" onclick="window.handleNextLyric()">
            ⏭ Next Lyric
          </button>
        </div>
      </div>

      <!-- Quick Xylophone -->
      <div class="xylo-instrument">
        <div class="xylo-title">🌈 TAP TO PLAY JUNGLE XYLOPHONE</div>
        <div class="xylo-board">
          <div class="xylo-bar" style="background:#EF5350; height:150px;" onclick="window.handleXylo(261.63, 'Do')"><span>🦁</span><span>Do</span></div>
          <div class="xylo-bar" style="background:#FF7043; height:140px;" onclick="window.handleXylo(293.66, 'Re')"><span>🐯</span><span>Re</span></div>
          <div class="xylo-bar" style="background:#FFCA28; height:130px;" onclick="window.handleXylo(329.63, 'Mi')"><span>🦒</span><span>Mi</span></div>
          <div class="xylo-bar" style="background:#66BB6A; height:120px;" onclick="window.handleXylo(349.23, 'Fa')"><span>🐸</span><span>Fa</span></div>
          <div class="xylo-bar" style="background:#26A69A; height:110px;" onclick="window.handleXylo(392.00, 'Sol')"><span>🦛</span><span>Sol</span></div>
          <div class="xylo-bar" style="background:#42A5F5; height:100px;" onclick="window.handleXylo(440.00, 'La')"><span>🐘</span><span>La</span></div>
          <div class="xylo-bar" style="background:#AB47BC; height:90px;" onclick="window.handleXylo(493.88, 'Ti')"><span>🐵</span><span>Ti</span></div>
          <div class="xylo-bar" style="background:#EC407A; height:80px;" onclick="window.handleXylo(523.25, 'Do!')"><span>⭐</span><span>Do!</span></div>
        </div>
      </div>
    </div>
  `;
}

// Attach window handlers for page events
window.handleXylo = (freq, note) => {
  playXylophoneNote(freq, note);
};

window.handleClapHands = () => {
  State.clapCount++;
  playSfx('clap');
  const countEl = document.getElementById('home-clap-count');
  if (countEl) countEl.innerText = State.clapCount;
  showToast('👏 Clap! Great job dancing!');
};

const lyrics = [
  "Welcome to the magical Animal Friends! 🦁🐘🐵🦒",
  "Singing in the sunny jungle where the fun never ends! ☀️",
  "Clap your hands (clap, clap!) and stomp your feet! 🐾",
  "Everybody dance to the happy jungle beat! 🎵"
];
let currentLyricIdx = 0;

window.handleNextLyric = () => {
  currentLyricIdx = (currentLyricIdx + 1) % lyrics.length;
  const lineEl = document.getElementById('karaoke-line');
  if (lineEl) lineEl.innerText = `"${lyrics[currentLyricIdx]}"`;
  speakCharacterLine('Sing-Along', lyrics[currentLyricIdx]);
};

window.handleToggleMelody = () => {
  const btn = document.getElementById('btn-toggle-song');
  const isPlaying = toggleJungleSong((step) => {
    const lineEl = document.getElementById('karaoke-line');
    if (lineEl && step === 0) {
      window.handleNextLyric();
    }
  });
  if (btn) {
    btn.innerText = isPlaying ? '⏸ Stop Rhyme' : '▶ Start Rhyme';
  }
};
