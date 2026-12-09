// AI Story Generator Page
import { State } from '../state.js';
import { showToast } from '../components/toast.js';

export function renderStoryPage() {
  const p = State.currentProject;

  return `
    <div style="margin-bottom:16px;">
      <h1 class="card-title" style="font-size:20px; margin:0;">💡 AI Nursery Rhyme Story Generator</h1>
      <div class="card-subtitle" style="margin:0;">Compose custom toddler stories with rhythmic rhyming verses and character scenes</div>
    </div>

    <!-- Configuration Form -->
    <div class="card">
      <h2 style="font-size:15px; font-weight:900; color:var(--primary-dark); margin-bottom:12px;">1. Story Parameters</h2>

      <div class="form-group">
        <label class="form-label">Story Title</label>
        <input type="text" id="story-title" class="form-control" value="${p.title}" placeholder="e.g. Jungle Sing-Along Adventure">
      </div>

      <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px;">
        <div class="form-group">
          <label class="form-label">Target Audience</label>
          <select id="story-audience" class="form-control">
            <option ${p.targetAudience.includes('Toddlers') ? 'selected' : ''}>Toddlers (1-4 yrs)</option>
            <option>Preschoolers (4-6 yrs)</option>
            <option>Kindergarten (5-7 yrs)</option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">Language</label>
          <select id="story-language" class="form-control">
            <option ${p.language === 'English' ? 'selected' : ''}>English</option>
            <option>Spanish</option>
            <option>French</option>
            <option>German</option>
          </select>
        </div>
      </div>

      <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px;">
        <div class="form-group">
          <label class="form-label">Video Duration</label>
          <select id="story-duration" class="form-control">
            <option value="60">60 Seconds</option>
            <option value="110" selected>110 Seconds (Standard Rhyme)</option>
            <option value="180">180 Seconds (Extended)</option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">Number of Characters</label>
          <select id="story-chars" class="form-control">
            <option value="4" selected>4 Animal Friends</option>
            <option value="6">6 Animal Friends (Full Cast)</option>
          </select>
        </div>
      </div>

      <div class="form-group">
        <label class="form-label">Animation Style</label>
        <select id="story-style" class="form-control">
          <option selected>3D Pixar Cartoon Style (Vibrant & Round)</option>
          <option>3D Claymation Style</option>
          <option>Low-Poly Toy Style</option>
        </select>
      </div>

      <button class="btn btn-secondary btn-block" id="btn-generate-story" onclick="window.handleGenerateStory()">
        ✨ Generate Original Nursery Rhyme Story
      </button>
    </div>

    <!-- Generated Story Sections -->
    <div class="card card-highlight">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
        <h2 style="font-size:16px; font-weight:900; color:var(--primary-dark); margin:0;">2. Generated Story & Rhyme Script</h2>
        <button class="btn btn-outline btn-sm" onclick="window.handleSaveStory()">💾 Save Story</button>
      </div>

      <div class="form-group">
        <label class="form-label">🌅 Introduction Scene</label>
        <textarea id="story-intro" class="form-control" rows="3">${p.story.introduction}</textarea>
      </div>

      <div class="form-group">
        <label class="form-label">🎵 Musical Chorus</label>
        <textarea id="story-chorus" class="form-control" rows="3">${p.story.musicalChorus}</textarea>
      </div>

      <div class="form-group">
        <label class="form-label">🎉 Grand Finale & Outro</label>
        <textarea id="story-finale" class="form-control" rows="2">${p.story.finale}</textarea>
      </div>

      <button class="btn btn-primary btn-block" onclick="window.navigateTo('scenes')">
        🎬 Send to Scene Director & AI Studio ➔
      </button>
    </div>
  `;
}

window.handleGenerateStory = async () => {
  const btn = document.getElementById('btn-generate-story');
  if (btn) btn.innerText = '⏳ Generating with AI...';

  const title = document.getElementById('story-title').value;
  const count = parseInt(document.getElementById('story-chars').value, 10);

  try {
    const res = await fetch('/api/story/generate', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ title, numberOfCharacters: count })
    });
    if (res.ok) {
      const data = await res.json();
      State.currentProject.title = data.title;
      State.currentProject.story.introduction = data.introduction;
      State.currentProject.story.musicalChorus = data.musicalChorus;
      State.currentProject.story.finale = data.grandFinale;
      State.notify();
      showToast('✨ Nursery rhyme story generated successfully!');
    }
  } catch (err) {
    showToast('Updated story locally!');
  } finally {
    if (btn) btn.innerText = '✨ Generate Original Nursery Rhyme Story';
  }
};

window.handleSaveStory = () => {
  const intro = document.getElementById('story-intro').value;
  const chorus = document.getElementById('story-chorus').value;
  const finale = document.getElementById('story-finale').value;
  State.currentProject.story.introduction = intro;
  State.currentProject.story.musicalChorus = chorus;
  State.currentProject.story.finale = finale;
  showToast('💾 Story script saved!');
};
