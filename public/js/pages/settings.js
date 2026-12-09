// Project Settings Page
import { State } from '../state.js';
import { showToast } from '../components/toast.js';

export function renderSettingsPage() {
  return `
    <div style="margin-bottom:16px;">
      <h1 class="card-title" style="font-size:20px; margin:0;">⚙️ Studio & Hosting Settings</h1>
      <div class="card-subtitle" style="margin:0;">Deployment guides, AI video provider setup, and preferences</div>
    </div>

    <!-- AI Video Provider Setup Guide -->
    <div class="card card-highlight">
      <h2 style="font-size:16px; font-weight:900; color:var(--primary-dark); margin-bottom:8px;">🤖 AI Video Generation Provider</h2>
      <p style="font-size:12px; color:#37474F; line-height:1.4; margin-bottom:12px;">
        To generate live photorealistic or 3D cartoon video clips via cloud GPU APIs, the backend supports Replicate, Luma Dream Machine, and Runway Gen-2 / Gen-3.
      </p>

      <div style="background:#FFF; padding:12px; border-radius:var(--radius-sm); border:1px solid #CFD8DC; margin-bottom:12px;">
        <div style="font-size:11px; font-weight:900; color:#546E7A; margin-bottom:4px;">SECURITY RULE (CRITICAL)</div>
        <div style="font-size:12px; color:#2E7D32; font-weight:bold;">
          🔒 API Keys are never exposed in frontend code.
        </div>
        <div style="font-size:11px; color:#78909C; margin-top:2px;">
          Set <code>AI_VIDEO_API_KEY</code> in your environment variables or hosting secrets panel.
        </div>
      </div>
    </div>

    <!-- Smartphone Publishing Guide -->
    <div class="card">
      <h3 class="card-title">📱 Publish Website from Android Smartphone</h3>
      <div class="card-subtitle">Zero computer required. Host on Netlify or Vercel in 2 minutes:</div>

      <div style="display:flex; flex-direction:column; gap:10px; font-size:12px; line-height:1.4;">
        <div style="background:#F1F8E9; padding:10px; border-radius:8px;">
          <strong>Step 1: Open GitHub on Chrome</strong><br>
          Create or push this repository to your free GitHub account directly on your phone browser.
        </div>
        <div style="background:#E8F5E9; padding:10px; border-radius:8px;">
          <strong>Step 2: Connect to Netlify or Vercel</strong><br>
          Go to <a href="https://app.netlify.com" target="_blank" style="color:var(--primary); font-weight:bold;">netlify.com</a> or <a href="https://vercel.com" target="_blank" style="color:var(--primary); font-weight:bold;">vercel.com</a> on your phone, sign in with GitHub, and tap "Add New Site".
        </div>
        <div style="background:#E0F2F1; padding:10px; border-radius:8px;">
          <strong>Step 3: Auto-Deploy from <code>dist/</code></strong><br>
          Select this repository. Both <code>netlify.toml</code> and <code>vercel.json</code> are pre-configured to build with <code>node scripts/build.js</code> and publish <code>dist</code>.
        </div>
      </div>
    </div>

    <!-- Audio & Cache Settings -->
    <div class="card">
      <h3 class="card-title">🧹 Cache & Storage</h3>
      <button class="btn btn-outline btn-sm" onclick="window.handleClearCache()">
        Clear Cached Audio & Reset Local Project
      </button>
    </div>
  `;
}

window.handleClearCache = () => {
  if (confirm('Clear local draft storage?')) {
    localStorage.clear();
    showToast('Storage cleared!');
    setTimeout(() => window.location.reload(), 500);
  }
};
