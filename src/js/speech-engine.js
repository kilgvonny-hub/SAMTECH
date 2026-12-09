// Animal Friends – Jungle Sing-Along Studio
// Web Speech API Voice Engine

export function speakCharacterLine(name, text, pitch = 1.3, rate = 0.95) {
  if (!('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.pitch = pitch;
    utterance.rate = rate;
    const voices = window.speechSynthesis.getVoices();
    const childOrFemaleVoice = voices.find(v => v.lang.startsWith('en') && (v.name.includes('Child') || v.name.includes('Junior') || v.name.includes('Natural') || v.name.includes('Female')));
    if (childOrFemaleVoice) utterance.voice = childOrFemaleVoice;
    window.speechSynthesis.speak(utterance);
  } catch (e) {
    console.warn('Speech synthesis error:', e);
  }
}
