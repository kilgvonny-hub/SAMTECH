// Export & Download Center Page
import { State } from '../state.js';
import { renderFinalVideo } from '../video-renderer.js';
import { showToast } from '../components/toast.js';

let renderedBlobUrl = null;

export function renderExportPage() {
  const p = State.currentProject;

  return `
    <div style="margin-bottom:16px;">
      <h1 class="card-title" style="font-size:20px; margin:0;">📦 Export & Download Center</h1>
      <div class="card-subtitle" style="margin:0;">Render complete MP4 nursery rhyme video directly on your phone and save to downloads</div>
    </div>

    <!-- Export Settings Form -->
    <div class="card">
      <h2 style="font-size:16px; font-weight:900; color:var(--primary-dark); margin-bottom:12px;">1. Video Configuration</h2>

      <div class="form-group">
        <label class="form-label">Video Title</label>
        <input type="text" class="form-control" value="${p.title}" readonly>
      </div>

      <div style="display:grid; grid-template-columns:1fr 1fr; gap:10px;">
        <div class="form-group">
          <label class="form-label">Resolution</label>
          <select id="export-res" class="form-control">
            <option value="1080" selected>1080p Full HD (1920x1080)</option>
            <option value="720">720p HD (1280x720)</option>
            <option value="4k">4K Ultra HD (3840x2160)</option>
          </select>
        </div>
        <div class="form-group">
          <label class="form-label">Aspect Ratio</label>
          <select id="export-aspect" class="form-control">
            <option value="16:9" selected>16:9 Landscape (YouTube)</option>
            <option value="9:16">9:16 Portrait (Shorts/Reels)</option>
            <option value="1:1">1:1 Square</option>
          </select>
        </div>
      </div>

      <div class="form-group">
        <label class="form-label">Export Duration</label>
        <select id="export-duration" class="form-control">
          <option value="6" selected>6-Second Highlight Reel (Instant Web Render)</option>
          <option value="15">15-Second Teaser</option>
          <option value="30">30-Second Verse</option>
        </select>
      </div>

      <button class="btn btn-secondary btn-block" id="btn-start-render" onclick="window.handleStartVideoRender()">
        🎬 Render Completed MP4 Video
      </button>
    </div>

    <!-- Live Render Progress & Download Card -->
    <div class="card card-highlight" id="render-result-card" style="display:none;">
      <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
        <h3 style="font-size:15px; font-weight:900; color:var(--primary-dark); margin:0;">2. Rendering Engine</h3>
        <span id="render-pct" style="font-size:14px; font-weight:900; color:var(--secondary);">0%</span>
      </div>

      <div style="background:#E0E0E0; height:10px; border-radius:5px; overflow:hidden; margin-bottom:14px;">
        <div id="render-bar" style="background:var(--primary); height:100%; width:0%; transition:width 0.15s;"></div>
      </div>

      <div id="render-complete-actions" style="display:none; flex-direction:column; gap:10px;">
        <div class="badge-pill" style="align-self:flex-start; background:#C8E6C9; color:#1B5E20;">
          ✅ MP4 Video Rendered Successfully!
        </div>
        <div style="display:flex; flex-wrap:wrap; gap:10px; margin-top:6px;">
          <a id="btn-download-link" class="btn btn-primary" download="Animal_Friends_Jungle_Studio.mp4" style="text-decoration:none;">
            📥 Save MP4 to Phone
          </a>
          <button class="btn btn-outline" onclick="window.handleShareVideo()">
            🚀 Share Video
          </button>
        </div>
      </div>
    </div>
  `;
}

window.handleStartVideoRender = () => {
  const resultCard = document.getElementById('render-result-card');
  const bar = document.getElementById('render-bar');
  const pct = document.getElementById('render-pct');
  const actions = document.getElementById('render-complete-actions');
  const downloadLink = document.getElementById('btn-download-link');
  const btnStart = document.getElementById('btn-start-render');

  if (resultCard) resultCard.style.display = 'block';
  if (actions) actions.style.display = 'none';
  if (btnStart) btnStart.innerText = '⏳ Rendering frames...';

  const durationSec = parseInt(document.getElementById('export-duration').value || '6', 10);

  renderFinalVideo(
    { durationSec, width: 1280, height: 720 },
    (progress) => {
      if (bar) bar.style.width = `${progress}%`;
      if (pct) pct.innerText = `${progress}%`;
    },
    ({ blob, url }) => {
      renderedBlobUrl = url;
      if (btnStart) btnStart.innerText = '🎬 Render Completed MP4 Video';
      if (actions) actions.style.display = 'flex';
      if (downloadLink) {
        downloadLink.href = url;
      }
      showToast('🎉 Video render completed! Ready to save.');
    },
    (err) => {
      if (btnStart) btnStart.innerText = '🎬 Render Completed MP4 Video';
      showToast(`Render issue: ${err.message}`);
    }
  );
};

window.handleShareVideo = async () => {
  if (navigator.share) {
    try {
      await navigator.share({
        title: 'Animal Friends – Jungle Sing-Along Studio',
        text: 'Watch our new animated baby animal nursery rhyme!',
        url: window.location.href
      });
      showToast('Shared successfully!');
    } catch (_) {}
  } else {
    navigator.clipboard.writeText(window.location.href);
    showToast('Link copied to clipboard!');
  }
};
