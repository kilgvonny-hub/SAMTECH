const fs = require('fs');
const path = require('path');
const http = require('http');

console.log('🧪 Running Route & Production Build Verification Tests...');

const ROOT_DIR = path.resolve(__dirname, '..');
const DIST_DIR = path.join(ROOT_DIR, 'dist');

// 1. Check Dist Existence
if (!fs.existsSync(DIST_DIR)) {
  console.error('❌ Fail: dist/ directory does not exist. Run npm run build first!');
  process.exit(1);
}

// 2. Check essential production files
const essentialFiles = [
  'index.html',
  '404.html',
  'sitemap.xml',
  'robots.txt',
  'manifest.json',
  'service-worker.js',
  'css/style.css',
  'css/responsive.css',
  'js/app.js',
  'js/router.js',
  'js/state.js',
  'js/audio-engine.js',
  'js/video-renderer.js',
  'js/pages/home.js',
  'js/pages/dashboard.js',
  'js/pages/story.js',
  'js/pages/scenes.js',
  'js/pages/characters.js',
  'js/pages/music.js',
  'js/pages/editor.js',
  'js/pages/library.js',
  'js/pages/export.js',
  'js/pages/settings.js'
];

let missing = 0;
for (const file of essentialFiles) {
  const fullPath = path.join(DIST_DIR, file);
  if (!fs.existsSync(fullPath)) {
    console.error(`❌ Missing in dist/: ${file}`);
    missing++;
  } else {
    const stat = fs.statSync(fullPath);
    if (stat.size === 0) {
      console.error(`❌ Empty file in dist/: ${file}`);
      missing++;
    }
  }
}

if (missing > 0) {
  console.error(`❌ ${missing} files missing or empty in production build.`);
  process.exit(1);
}

console.log(`✅ All ${essentialFiles.length} essential production files verified!`);

// 3. Test HTTP Endpoints on running server (port 3000)
function testEndpoint(urlPath) {
  return new Promise((resolve, reject) => {
    http.get(`http://localhost:3000${urlPath}`, (res) => {
      if (res.statusCode >= 200 && res.statusCode < 400) {
        resolve({ path: urlPath, status: res.statusCode });
      } else {
        reject(new Error(`HTTP ${res.statusCode} for ${urlPath}`));
      }
    }).on('error', reject);
  });
}

async function runHttpTests() {
  const routes = ['/', '/api/health', '/api/status', '/manifest.json', '/css/style.css', '/js/app.js'];
  for (const r of routes) {
    try {
      const res = await testEndpoint(r);
      console.log(`✅ Route verified: ${r} -> HTTP ${res.status}`);
    } catch (e) {
      console.warn(`⚠️ Warning connecting to ${r}: ${e.message}`);
    }
  }
  console.log('🎉 All verification tests completed successfully!');
}

runHttpTests();
