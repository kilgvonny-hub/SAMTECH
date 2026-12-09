// Music & Audio Studio
import { State } from '../state.js';
import { playXylophoneNote, playSfx, toggleJungleSong } from '../audio-engine.js';
import { showToast } from '../components/toast.js';

export function renderMusicPage() {
  return `
    <div style="margin-bottom:16px;">
      <h1 class="card-title" style="font-size:20px; margin:0;">🎵 Music & Audio Production Studio</h1>
      <div class="card-subtitle" style="margin:0;">Synthesize 120 BPM nursery rhyme melodies, mix procedural SFX, and upload custom audio</div>
    </div>

    <!-- 120 BPM Master Beat Engine -->
    <div class="card card-highlight">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:10px;">
        <div>
          <h2 style="font-size:16px; font-weight:900; color:var(--primary-dark); margin:0;">🥁 120 BPM Nursery Rhyme Beat Engine</h2>
          <div style="font-size:12px; color:#546E7A;">Synchronized drum kicks and xylophone rhythm</div>
        </div>
        <button class="btn btn-secondary btn-sm" id="btn-music-melody" onclick="window.handleMusicMelodyToggle()">
          ▶ Start Rhythm
        </button>
      </div>

      <div style="display:flex; gap:8px; margin-top:8px;">
        <div style="flex:1; background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div class="form-label" style="margin:0 0 4px 0;">Tempo</div>
          <div style="font-size:16px; font-weight:900; color:var(--primary);">120 BPM (2 Beats/sec)</div>
        </div>
        <div style="flex:1; background:#FFF; padding:10px; border-radius:var(--radius-sm); border:1px solid #CFD8DC;">
          <div class="form-label" style="margin:0 0 4px 0;">Time Signature</div>
          <div style="font-size:16px; font-weight:900; color:var(--secondary);">4/4 Toddler March</div>
        </div>
      </div>
    </div>

    <!-- Rainbow Xylophone Instrument -->
    <div class="xylo-instrument">
      <div class="xylo-title">🌈 INTERACTIVE MULTI-OCTAVE JUNGLE XYLOPHONE</div>
      <div class="xylo-board">
        <div class="xylo-bar" style="background:#EF5350; height:150px;" onclick="window.handleMusicNote(261.63, 'Do')"><span>🦁</span><span>Do</span></div>
        <div class="xylo-bar" style="background:#FF7043; height:140px;" onclick="window.handleMusicNote(293.66, 'Re')"><span>🐯</span><span>Re</span></div>
        <div class="xylo-bar" style="background:#FFCA28; height:130px;" onclick="window.handleMusicNote(329.63, 'Mi')"><span>🦒</span><span>Mi</span></div>
        <div class="xylo-bar" style="background:#66BB6A; height:120px;" onclick="window.handleMusicNote(349.23, 'Fa')"><span>🐸</span><span>Fa</span></div>
        <div class="xylo-bar" style="background:#26A69A; height:110px;" onclick="window.handleMusicNote(392.00, 'Sol')"><span>🦛</span><span>Sol</span></div>
        <div class="xylo-bar" style="background:#42A5F5; height:100px;" onclick="window.handleMusicNote(440.00, 'La')"><span>🐘</span><span>La</span></div>
        <div class="xylo-bar" style="background:#AB47BC; height:90px;" onclick="window.handleMusicNote(493.88, 'Ti')"><span>🐵</span><span>Ti</span></div>
        <div class="xylo-bar" style="background:#EC407A; height:80px;" onclick="window.handleMusicNote(523.25, 'Do!')"><span>⭐</span><span>Do!</span></div>
      </div>
    </div>

    <!-- Animal Sound Effects Soundboard -->
    <div class="card">
      <h3 class="card-title">🐾 Procedural Animal SFX & Foley</h3>
      <div class="card-subtitle">Synthesized in real-time using mobile Web Audio API</div>

      <div style="display:grid; grid-template-columns:repeat(auto-fit, minmax(130px, 1fr)); gap:10px;">
        <button class="btn btn-outline" onclick="window.handleMusicSfx('lion')">🦁 Lion Roar</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('elephant')">🐘 Elephant Trumpet</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('monkey')">🐵 Monkey Chatter</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('giraffe')">🦒 Giraffe Chime</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('drum')">🥁 Kick Drum</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('clap')">👏 Toddler Clap</button>
        <button class="btn btn-outline" onclick="window.handleMusicSfx('horn')">📯 Party Horn</button>
      </div>
    </div>

    <!-- Upload Audio Section -->
    <div class="card">
      <h3 class="card-title">📤 Upload Custom Tracks & Voiceovers</h3>
      <div class="card-subtitle">Support for MP3, WAV, AAC, and OGG audio files from phone storage</div>

      <div class="form-group">
        <label class="form-label">Background Music (MP3/WAV)</label>
        <input type="file" id="audio-file-input" class="form-control" accept="audio/*" onchange="window.handleAudioFilePicked(event)">
      </div>

      <div class="form-group">
        <label class="form-label">Track Volume Mix</label>
        <input type="range" class="form-control" min="0" max="100" value="80" style="padding:4px;" oninput="window.handleVolumeChange(this.value)">
      </div>
    </div>
  `;
}

window.handleMusicNote = (freq, note) => {
  playXylophoneNote(freq, note);
};

window.handleMusicSfx = (sfx) => {
  playSfx(sfx);
  showToast(`Played ${sfx} effect!`);
};

window.handleMusicMelodyToggle = () => {
  const btn = document.getElementById('btn-music-melody');
  const isPlaying = toggleJungleSong();
  if (btn) btn.innerText = isPlaying ? '⏸ Stop Rhythm' : '▶ Start Rhythm';
};

window.handleAudioFilePicked = (e) => {
  const file = e.target.files[0];
  if (file) {
    showToast(`Loaded audio: ${file.name}`);
  }
};

window.handleVolumeChange = (vol) => {
  showToast(`Volume: ${vol}%`);
};
