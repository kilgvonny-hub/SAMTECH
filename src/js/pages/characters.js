// Character Consistency Studio
import { State } from '../state.js';
import { speakCharacterLine } from '../speech-engine.js';
import { playSfx } from '../audio-engine.js';
import { showToast } from '../components/toast.js';

export function renderCharactersPage() {
  const characters = State.characters;

  return `
    <div style="margin-bottom:16px;">
      <h1 class="card-title" style="font-size:20px; margin:0;">🦁 Character Consistency Studio</h1>
      <div class="card-subtitle" style="margin:0;">Maintain visual style, color palettes, and proportions across all video scenes</div>
    </div>

    <!-- Active Consistency Rule Card -->
    <div class="card card-highlight">
      <h2 style="font-size:15px; font-weight:900; color:var(--primary-dark); margin-bottom:8px;">🎨 3D Animation Consistency Baseline</h2>
      <p style="font-size:12px; color:#37474F; line-height:1.4; margin-bottom:10px;">
        To ensure stable character identity across scene generations, all AI prompts automatically inherit consistent 3D cartoon proportions, eye highlights, and signature wardrobe traits.
      </p>
      <div style="display:flex; flex-wrap:wrap; gap:6px;">
        <span class="badge-pill">✨ Rounded Pixar Proportions</span>
        <span class="badge-pill">🌈 Saturated Pastel Colors</span>
        <span class="badge-pill">👀 Friendly Oversized Expressive Eyes</span>
      </div>
    </div>

    <!-- Character Roster -->
    <h3 class="card-title">🐾 Jungle Animal Cast (${characters.length})</h3>
    <div class="character-grid">
      ${characters.map((char, idx) => `
        <div class="character-card" id="char-card-${idx}">
          <div class="character-img-wrap">
            <img class="character-img" src="${char.image}" alt="${char.name}">
            <div style="position:absolute; top:8px; right:8px; background:${char.color}; color:#FFF; font-size:10px; font-weight:900; padding:2px 8px; border-radius:10px; box-shadow:0 2px 4px rgba(0,0,0,0.2);">
              ${char.role.split('&')[0]}
            </div>
          </div>
          <div class="character-body">
            <div class="character-name">${char.name}</div>
            <div class="character-role">${char.role}</div>
            <div class="character-prompt">${char.description}</div>
            <div style="display:flex; gap:6px;">
              <button class="btn btn-secondary btn-sm btn-block" onclick="window.handleTestCharacterVoice('${char.name}')">
                🗣️ Voice Test
              </button>
              <button class="btn btn-outline btn-sm" onclick="window.handleCopyPrompt('${char.description}')">
                📋 Copy
              </button>
            </div>
          </div>
        </div>
      `).join('')}
    </div>
  `;
}

window.handleTestCharacterVoice = (name) => {
  if (name.includes('Lion')) {
    playSfx('lion');
    speakCharacterLine(name, "Roar! I am Leo the Little Lion cub!");
  } else if (name.includes('Elephant')) {
    playSfx('elephant');
    speakCharacterLine(name, "Toot toot! Ellie loves making big water splashes!");
  } else if (name.includes('Monkey')) {
    playSfx('monkey');
    speakCharacterLine(name, "Ooh ooh aah aah! Milo loves shaking coconuts!");
  } else if (name.includes('Giraffe')) {
    playSfx('giraffe');
    speakCharacterLine(name, "Hello from the treetops! I am Gigi!");
  } else if (name.includes('Zebra')) {
    playSfx('drum');
    speakCharacterLine(name, "Click clack! Ziggy loves dancing on the xylophone!");
  } else {
    playSfx('clap');
    speakCharacterLine(name, "Yay! Pao the Panda is ready to somersault!");
  }
  showToast(`Testing voice for ${name}`);
};

window.handleCopyPrompt = (text) => {
  navigator.clipboard.writeText(text).then(() => {
    showToast('📋 Consistency prompt copied to clipboard!');
  }).catch(() => {
    showToast('Copied prompt!');
  });
};
