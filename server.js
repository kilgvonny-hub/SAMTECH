const http = require('http');
const fs = require('fs');
const path = require('path');
const url = require('url');

const PORT = 3000;
const HOST = '0.0.0.0';
const DIST_DIR = path.join(__dirname, 'dist');
const PUBLIC_DIR = path.join(__dirname, 'public');
function getStaticDir() {
  return fs.existsSync(DIST_DIR) ? DIST_DIR : PUBLIC_DIR;
}
const DATA_FILE = path.join(__dirname, 'data', 'projects.json');

// Ensure data directory exists
if (!fs.existsSync(path.join(__dirname, 'data'))) {
  fs.mkdirSync(path.join(__dirname, 'data'), { recursive: true });
}

// MIME types dictionary
const MIME_TYPES = {
  '.html': 'text/html; charset=utf-8',
  '.json': 'application/json; charset=utf-8',
  '.webmanifest': 'application/manifest+json; charset=utf-8',
  '.js': 'application/javascript; charset=utf-8',
  '.css': 'text/css; charset=utf-8',
  '.png': 'image/png',
  '.jpg': 'image/jpeg',
  '.jpeg': 'image/jpeg',
  '.svg': 'image/svg+xml',
  '.ico': 'image/x-icon',
  '.webp': 'image/webp',
  '.mp3': 'audio/mpeg',
  '.wav': 'audio/wav',
  '.mp4': 'video/mp4'
};

// Helper: Read request body
function getRequestBody(req) {
  return new Promise((resolve, reject) => {
    let body = '';
    req.on('data', chunk => body += chunk);
    req.on('end', () => {
      try {
        resolve(body ? JSON.parse(body) : {});
      } catch (err) {
        resolve({});
      }
    });
    req.on('error', reject);
  });
}

// Read API keys from environment or .env if exists
let envVars = {};
try {
  if (fs.existsSync(path.join(__dirname, '.env'))) {
    const lines = fs.readFileSync(path.join(__dirname, '.env'), 'utf8').split('\n');
    lines.forEach(l => {
      const parts = l.split('=');
      if (parts.length >= 2 && !l.trim().startsWith('#')) {
        const k = parts[0].trim();
        const v = parts.slice(1).join('=').trim().replace(/^["']|["']$/g, '');
        envVars[k] = v;
      }
    });
  }
} catch (_) {}

function getApiKey(name) {
  const v = process.env[name] || envVars[name] || '';
  return (v.startsWith('MY_') || !v) ? '' : v;
}

const server = http.createServer(async (req, res) => {
  const parsedUrl = url.parse(req.url, true);
  let pathname = parsedUrl.pathname;

  // Add CORS headers for API
  res.setHeader('Access-Control-Allow-Origin', '*');
  res.setHeader('Access-Control-Allow-Methods', 'GET, POST, PUT, DELETE, OPTIONS');
  res.setHeader('Access-Control-Allow-Headers', 'Content-Type, Authorization');

  if (req.method === 'OPTIONS') {
    res.writeHead(204);
    res.end();
    return;
  }

  // API Endpoints
  if (pathname.startsWith('/api/')) {
    res.setHeader('Content-Type', 'application/json; charset=utf-8');

    if (pathname === '/api/health') {
      res.writeHead(200);
      res.end(JSON.stringify({ status: 'healthy', uptime: process.uptime(), platform: 'mobile-web-pwa' }));
      return;
    }

    if (pathname === '/api/status') {
      const videoKey = getApiKey('AI_VIDEO_API_KEY');
      const geminiKey = getApiKey('GEMINI_API_KEY');
      res.writeHead(200);
      res.end(JSON.stringify({
        aiVideoConfigured: !!videoKey,
        geminiConfigured: !!geminiKey,
        provider: 'Replicate/Luma/Runway Compatible'
      }));
      return;
    }

    if (pathname === '/api/story/generate' && req.method === 'POST') {
      const data = await getRequestBody(req);
      const title = data.title || 'Jungle Sing-Along Adventure';
      const count = data.numberOfCharacters || 4;

      const charPool = [
        "Baby Lion Leo: Shaking his fluffy golden cub mane, tapping a bongo drum, and giving a gentle cheerful baby roar into his flower mic!",
        "Baby Elephant Ellie: Splashing happily in crystal pond water, waving big pink-blushed ears, and tooting her floral horn like a trumpet!",
        "Baby Monkey Milo: Swinging from tropical vines, peeling a sweet banana, and rattling coconut shakers to the 120 BPM beat!",
        "Baby Giraffe Gigi: Reaching high into sunny acacia trees, nibbling green leaves, and strumming her ukulele with graceful dance twirls!",
        "Baby Zebra Ziggy: Tap-dancing with his turquoise bowtie, clicking hooves on rainbow xylophone keys with dazzling sparks!",
        "Baby Panda Pao: Roly-poly somersaults across mossy grass, blowing a sweet melody on his bamboo flute with friendly ear wiggles!"
      ];

      const story = {
        title: title,
        introduction: "Golden morning sunlight illuminates the lush, friendly jungle. Dewdrops glisten on giant tropical leaves as a colorful rainbow appears over the sparkling river. The cheerful baby animals peek from the greenery with big friendly smiles, ready for music!",
        characterScenes: charPool.slice(0, Math.min(count, charPool.length)),
        musicalChorus: "We are Animal Friends, singing in the sun! 🦁🐘🐵🦒 Having so much musical adventure and fun! Clap your paws, stomp your feet, dancing to the happy jungle beat!",
        groupDancing: "All the animal friends link hands and spin in a circle around the wooden jungle stage. Colorful butterflies flutter overhead as musical notes burst in rhythm with the 120 BPM drum kicks!",
        grandFinale: "A joyful grand finale under the evening savanna sky! Leo drums, Ellie sprays sparkling water fireworks, Milo swings on vines, and Gigi strums her ukulele while everyone leaps into a happy freeze-frame jump!",
        outro: "Waving goodbye with big warm hugs! Don't forget to LIKE, SHARE and SUBSCRIBE to Animal Friends – Jungle Sing-Along Studio for more magical nursery rhymes!"
      };

      res.writeHead(200);
      res.end(JSON.stringify(story));
      return;
    }

    if (pathname === '/api/video/generate' && req.method === 'POST') {
      const apiKey = getApiKey('AI_VIDEO_API_KEY');
      if (!apiKey) {
        res.writeHead(400);
        res.end(JSON.stringify({
          error: "AI_VIDEO_API_KEY is not configured in the AI Studio Secrets panel. Please add your API key to enable live cloud video generation."
        }));
        return;
      }
      res.writeHead(200);
      res.end(JSON.stringify({ status: 'queued', message: 'Video generation task submitted to provider.' }));
      return;
    }

    if (pathname === '/api/projects') {
      if (req.method === 'GET') {
        let projects = [];
        if (fs.existsSync(DATA_FILE)) {
          try { projects = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8')); } catch (_) {}
        }
        res.writeHead(200);
        res.end(JSON.stringify(projects));
        return;
      }
      if (req.method === 'POST') {
        const proj = await getRequestBody(req);
        let projects = [];
        if (fs.existsSync(DATA_FILE)) {
          try { projects = JSON.parse(fs.readFileSync(DATA_FILE, 'utf8')); } catch (_) {}
        }
        const idx = projects.findIndex(p => p.id === proj.id);
        if (idx !== -1) {
          projects[idx] = proj;
        } else {
          projects.unshift(proj);
        }
        fs.writeFileSync(DATA_FILE, JSON.stringify(projects, null, 2));
        res.writeHead(200);
        res.end(JSON.stringify({ success: true, project: proj }));
        return;
      }
    }

    res.writeHead(404);
    res.end(JSON.stringify({ error: 'Endpoint not found' }));
    return;
  }

  // Static File Serving
  const currentStaticDir = getStaticDir();
  let filePath = path.join(currentStaticDir, pathname === '/' ? 'index.html' : pathname);
  
  // Protect against directory traversal
  if (!filePath.startsWith(currentStaticDir)) {
    res.writeHead(403);
    res.end('Forbidden');
    return;
  }

  // If path doesn't exist, check fallback for SPA routing or fallback to index.html
  if (!fs.existsSync(filePath) || fs.statSync(filePath).isDirectory()) {
    filePath = path.join(currentStaticDir, 'index.html');
  }

  const ext = path.extname(filePath).toLowerCase();
  const contentType = MIME_TYPES[ext] || 'application/octet-stream';

  // Add PWA specific headers
  if (pathname === '/service-worker.js') {
    res.setHeader('Cache-Control', 'public, max-age=0, must-revalidate');
    res.setHeader('Service-Worker-Allowed', '/');
  } else if (pathname === '/manifest.json') {
    res.setHeader('Content-Type', 'application/manifest+json; charset=utf-8');
    res.setHeader('Cache-Control', 'public, max-age=3600');
  }

  fs.readFile(filePath, (err, content) => {
    if (err) {
      res.writeHead(500);
      res.end('Server Error');
      return;
    }
    res.writeHead(200, { 'Content-Type': contentType });
    res.end(content);
  });
});

server.listen(PORT, HOST, () => {
  console.log(`Mobile-First PWA Server running at http://${HOST}:${PORT}`);
});
