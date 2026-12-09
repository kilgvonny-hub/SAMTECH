const fs = require('fs');
const path = require('path');

const ROOT_DIR = path.resolve(__dirname, '..');
const SRC_DIR = path.join(ROOT_DIR, 'src');
const DIST_DIR = path.join(ROOT_DIR, 'dist');
const PUBLIC_DIR = path.join(ROOT_DIR, 'public');

console.log('🚀 Starting Production Website Build for Animal Friends – Jungle Sing-Along Studio...');

// 1. Clean and ensure dist directory
if (fs.existsSync(DIST_DIR)) {
  fs.rmSync(DIST_DIR, { recursive: true, force: true });
}
fs.mkdirSync(DIST_DIR, { recursive: true });
fs.mkdirSync(path.join(DIST_DIR, 'css'), { recursive: true });
fs.mkdirSync(path.join(DIST_DIR, 'js'), { recursive: true });
fs.mkdirSync(path.join(DIST_DIR, 'js', 'components'), { recursive: true });
fs.mkdirSync(path.join(DIST_DIR, 'js', 'pages'), { recursive: true });
fs.mkdirSync(path.join(DIST_DIR, 'assets', 'images'), { recursive: true });

// Helper to copy directory recursively
function copyDir(src, dest) {
  if (!fs.existsSync(src)) return;
  if (!fs.existsSync(dest)) fs.mkdirSync(dest, { recursive: true });
  const entries = fs.readdirSync(src, { withFileTypes: true });
  for (const entry of entries) {
    const srcPath = path.join(src, entry.name);
    const destPath = path.join(dest, entry.name);
    if (entry.isDirectory()) {
      copyDir(srcPath, destPath);
    } else {
      fs.copyFileSync(srcPath, destPath);
    }
  }
}

// 2. Copy static public assets (images, icons, manifest, service-worker)
if (fs.existsSync(PUBLIC_DIR)) {
  const publicFiles = fs.readdirSync(PUBLIC_DIR);
  for (const file of publicFiles) {
    if (file === 'index.html') continue; // Will be built from src or generated
    const srcFile = path.join(PUBLIC_DIR, file);
    const destFile = path.join(DIST_DIR, file);
    if (fs.statSync(srcFile).isDirectory()) {
      copyDir(srcFile, destFile);
    } else {
      fs.copyFileSync(srcFile, destFile);
    }
  }
}

// 3. Copy source CSS files
if (fs.existsSync(path.join(SRC_DIR, 'css'))) {
  copyDir(path.join(SRC_DIR, 'css'), path.join(DIST_DIR, 'css'));
}

// 4. Copy source JS files
if (fs.existsSync(path.join(SRC_DIR, 'js'))) {
  copyDir(path.join(SRC_DIR, 'js'), path.join(DIST_DIR, 'js'));
}

// 5. Build index.html & 404.html fallback
const srcHtmlPath = path.join(SRC_DIR, 'index.html');
if (fs.existsSync(srcHtmlPath)) {
  const htmlContent = fs.readFileSync(srcHtmlPath, 'utf8');
  fs.writeFileSync(path.join(DIST_DIR, 'index.html'), htmlContent);
  // Create 404.html for SPA fallback on GitHub Pages / Netlify / Vercel
  fs.writeFileSync(path.join(DIST_DIR, '404.html'), htmlContent);
  
  // Also sync to public/index.html so immediate dev server serves the upgraded modular site
  fs.writeFileSync(path.join(PUBLIC_DIR, 'index.html'), htmlContent);
  // Also copy css and js to public so dev server can access them directly
  copyDir(path.join(DIST_DIR, 'css'), path.join(PUBLIC_DIR, 'css'));
  copyDir(path.join(DIST_DIR, 'js'), path.join(PUBLIC_DIR, 'js'));
}

// 6. Generate sitemap.xml
const sitemap = `<?xml version="1.0" encoding="UTF-8"?>
<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">
  <url>
    <loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/</loc>
    <lastmod>${new Date().toISOString().split('T')[0]}</lastmod>
    <changefreq>daily</changefreq>
    <priority>1.0</priority>
  </url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/home</loc><priority>0.9</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/dashboard</loc><priority>0.9</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/story</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/scenes</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/characters</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/music</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/editor</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/library</loc><priority>0.7</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/export</loc><priority>0.8</priority></url>
  <url><loc>https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/#/settings</loc><priority>0.6</priority></url>
</urlset>`;
fs.writeFileSync(path.join(DIST_DIR, 'sitemap.xml'), sitemap);
fs.writeFileSync(path.join(PUBLIC_DIR, 'sitemap.xml'), sitemap);

// 7. Generate robots.txt
const robots = `User-agent: *
Allow: /
Sitemap: https://ais-dev-exxvlqrrf2u43mc2sq5am4-504539852423.europe-west2.run.app/sitemap.xml
`;
fs.writeFileSync(path.join(DIST_DIR, 'robots.txt'), robots);
fs.writeFileSync(path.join(PUBLIC_DIR, 'robots.txt'), robots);

console.log('✅ Production Website Build Complete!');
console.log(`📦 Production Output Directory: ${DIST_DIR}`);
const distFiles = fs.readdirSync(DIST_DIR);
console.log(`📂 Output files count: ${distFiles.length}`);
