// Animal Friends – Jungle Sing-Along Studio
// HTML5 Canvas + MediaRecorder In-Browser MP4 Video Renderer

export async function renderFinalVideo(options = {}, onProgress, onComplete, onError) {
  const width = options.width || 1280;
  const height = options.height || 720;
  const fps = 30;
  const durationSec = options.durationSec || 6;

  const canvas = document.createElement('canvas');
  canvas.width = width;
  canvas.height = height;
  const ctx = canvas.getContext('2d');

  if (!ctx) {
    if (onError) onError(new Error('Canvas context could not be created'));
    return;
  }

  // Preload character and stage images
  const stageImg = new Image();
  stageImg.crossOrigin = 'anonymous';
  stageImg.src = '/assets/images/img_jungle_stage.jpg';

  const lionImg = new Image();
  lionImg.crossOrigin = 'anonymous';
  lionImg.src = '/assets/images/img_animal_lion.jpg';

  await new Promise(r => {
    let loaded = 0;
    const check = () => { loaded++; if (loaded >= 2) r(); };
    stageImg.onload = check; stageImg.onerror = check;
    lionImg.onload = check; lionImg.onerror = check;
    setTimeout(r, 1000); // 1s safety timeout
  });

  const stream = canvas.captureStream(fps);
  let mimeType = 'video/webm;codecs=vp9';
  if (!MediaRecorder.isTypeSupported(mimeType)) {
    mimeType = 'video/webm';
  }
  if (MediaRecorder.isTypeSupported('video/mp4;codecs=avc1')) {
    mimeType = 'video/mp4;codecs=avc1';
  }

  let recorder;
  try {
    recorder = new MediaRecorder(stream, { mimeType, videoBitsPerSecond: 3500000 });
  } catch (err) {
    recorder = new MediaRecorder(stream);
  }

  const chunks = [];
  recorder.ondataavailable = e => {
    if (e.data && e.data.size > 0) chunks.push(e.data);
  };

  recorder.onstop = () => {
    const blob = new Blob(chunks, { type: 'video/mp4' });
    const videoUrl = URL.createObjectURL(blob);
    if (onComplete) onComplete({ blob, url: videoUrl });
  };

  recorder.start();

  const totalFrames = fps * durationSec;
  let frame = 0;

  const renderFrame = () => {
    if (frame >= totalFrames) {
      recorder.stop();
      return;
    }

    const t = frame / totalFrames;
    const currentSec = (frame / fps).toFixed(1);

    // 1. Draw Background
    if (stageImg.complete && stageImg.naturalWidth > 0) {
      ctx.drawImage(stageImg, 0, 0, width, height);
    } else {
      ctx.fillStyle = '#1B5E20';
      ctx.fillRect(0, 0, width, height);
    }

    // 2. Add subtle animated zoom
    const zoom = 1 + Math.sin(t * Math.PI) * 0.05;

    // 3. Draw Character overlay in corner
    if (lionImg.complete && lionImg.naturalWidth > 0) {
      const charW = width * 0.35 * zoom;
      const charH = charW;
      const bounce = Math.sin(frame * 0.4) * 15;
      ctx.save();
      ctx.shadowColor = 'rgba(0,0,0,0.5)';
      ctx.shadowBlur = 20;
      ctx.drawImage(lionImg, 40, height - charH - 60 + bounce, charW, charH);
      ctx.restore();
    }

    // 4. Draw Title Header
    ctx.fillStyle = 'rgba(0, 0, 0, 0.65)';
    ctx.fillRect(0, 0, width, 90);

    ctx.fillStyle = '#FFD54F';
    ctx.font = 'bold 36px sans-serif';
    ctx.fillText('🦁 Animal Friends – Jungle Sing-Along Studio', 40, 58);

    // 5. Draw Karaoke Subtitle Lower Third
    const lyrics = [
      "Welcome to the magical Animal Friends! 🦁🐘🐵🦒",
      "Singing in the sunny jungle where the fun never ends!",
      "Clap your hands (clap, clap!) and stomp your feet!",
      "Everybody dance to the happy jungle beat! 🎵"
    ];
    const lyricIdx = Math.floor(t * lyrics.length) % lyrics.length;

    ctx.fillStyle = 'rgba(255, 179, 0, 0.9)';
    ctx.fillRect(width * 0.1, height - 120, width * 0.8, 70);

    ctx.fillStyle = '#3E2723';
    ctx.font = 'bold 30px sans-serif';
    ctx.textAlign = 'center';
    ctx.fillText(lyrics[lyricIdx], width / 2, height - 74);
    ctx.textAlign = 'start';

    // 6. Watermark & BPM indicator
    ctx.fillStyle = '#00E676';
    ctx.font = 'bold 22px monospace';
    ctx.fillText(`120 BPM • 00:${currentSec.padStart(4, '0')}`, width - 260, 58);

    if (onProgress) {
      onProgress(Math.round((frame / totalFrames) * 100));
    }

    frame++;
    requestAnimationFrame(renderFrame);
  };

  requestAnimationFrame(renderFrame);
}
