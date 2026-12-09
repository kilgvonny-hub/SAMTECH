// Animal Friends – Jungle Sing-Along Studio
// Global State Store

const initialProject = {
  id: 'proj_' + Date.now(),
  title: 'Jungle Sing-Along Adventure',
  targetAudience: 'Toddlers (1-4 yrs)',
  language: 'English',
  durationSeconds: 110,
  bpm: 120,
  animationStyle: '3D Pixar Cartoon Style',
  numberOfCharacters: 4,
  story: {
    title: 'Jungle Sing-Along Adventure',
    introduction: 'Golden morning sunlight shines through the lush green leaves. Dewdrops glisten on giant tropical vines as a cheerful rainbow arches over the sparkling river. Four baby animal friends peek out with friendly smiles, ready for music!',
    scenes: [
      {
        number: 1,
        title: 'Morning Sun & Intro Call',
        prompt: '3D Pixar style baby lion cub with golden fluffy mane waking up on a sunny grass hill, stretching paws and smiling happily at camera.',
        character: 'Baby Lion Leo',
        camera: 'Gentle pan right into medium close-up',
        duration: 15
      },
      {
        number: 2,
        title: 'Ellie Splashes at the River',
        prompt: 'Cute baby elephant with pastel blue skin and flower crown splashing crystal water with trunk, dancing to 120 BPM drum beat.',
        character: 'Baby Elephant Ellie',
        camera: 'Low angle wide shot with sparkling water droplets',
        duration: 20
      },
      {
        number: 3,
        title: 'Milo Swings and Rattles',
        prompt: 'Baby monkey in red baseball cap swinging upside down on jungle vine, holding coconut shakers with big playful grin.',
        character: 'Baby Monkey Milo',
        camera: 'Dynamic tracking shot following vine arc',
        duration: 20
      },
      {
        number: 4,
        title: 'Gigi Strums the Acacia',
        prompt: 'Baby giraffe with honey spots and sunny yellow bowtie plucking a tiny ukulele beside blooming hibiscus flowers.',
        character: 'Baby Giraffe Gigi',
        camera: 'Slow tilt up from hoof tapping to cheerful face',
        duration: 20
      },
      {
        number: 5,
        title: 'Group Musical Chorus',
        prompt: 'All four baby animals together on a wooden jungle stage, dancing in sync, clapping paws, colorful musical notes floating in air.',
        character: 'All Animal Friends',
        camera: 'Wide panoramic stage shot with festival lights',
        duration: 20
      },
      {
        number: 6,
        title: 'Savanna Sunset Finale',
        prompt: 'Golden hour savanna sunset, fireflies glowing, baby animals waving goodbye and hugging, joyful celebratory freeze frame.',
        character: 'All Animal Friends',
        camera: 'Slow crane pull-back into warm sunset glow',
        duration: 15
      }
    ],
    musicalChorus: 'We are Animal Friends, singing in the sun! 🦁🐘🐵🦒 Having so much musical adventure and fun! Clap your paws, stomp your feet, dancing to the happy jungle beat! 🎵',
    finale: 'Joyful freeze-frame jump with sparkle fireworks and warm savanna sunset!'
  }
};

const charactersList = [
  {
    id: 'char_lion',
    name: 'Baby Lion Leo',
    role: 'Lead Singer & Bongos',
    image: '/assets/images/img_animal_lion.jpg',
    color: '#FFB300',
    description: 'Golden yellow cub fur, fluffy orange mane, green eyes, safari vest with compass patch. Gentle cheerful baby roar.'
  },
  {
    id: 'char_elephant',
    name: 'Baby Elephant Ellie',
    role: 'Trumpet Horn & Water Splash',
    image: '/assets/images/img_animal_elephant.jpg',
    color: '#42A5F5',
    description: 'Pastel baby blue skin, oversized floppy pink-blushed ears, daisy flower crown, curly trunk with water sparkle.'
  },
  {
    id: 'char_monkey',
    name: 'Baby Monkey Milo',
    role: 'Coconut Shakers & Acrobat',
    image: '/assets/images/img_animal_friends.jpg',
    color: '#FF7043',
    description: 'Chestnut brown fur, cream belly, red backwards cap, expressive hazel eyes, spiral tail used for rhythmic swinging.'
  },
  {
    id: 'char_giraffe',
    name: 'Baby Giraffe Gigi',
    role: 'Savanna Ukulele & Tall Twirls',
    image: '/assets/images/img_jungle_stage.jpg',
    color: '#FDD835',
    description: 'Soft cream coat with honey-amber spots, yellow satin bowtie, tufted ossicones, long graceful neck.'
  },
  {
    id: 'char_zebra',
    name: 'Baby Zebra Ziggy',
    role: 'Rainbow Xylophone Tap',
    image: '/assets/images/img_animal_friends.jpg',
    color: '#26A69A',
    description: 'Black and white cartoon stripes, turquoise sneakers, punk-style bristly mane, cheerful tapping hooves.'
  },
  {
    id: 'char_panda',
    name: 'Baby Panda Pao',
    role: 'Bamboo Flute & Somersaults',
    image: '/assets/images/img_jungle_stage.jpg',
    color: '#AB47BC',
    description: 'Plush black and white fur, green bamboo leaf backpack, rosy chubby cheeks, friendly ear wiggles.'
  }
];

export const State = {
  currentRoute: 'home',
  currentProject: initialProject,
  characters: charactersList,
  activeSceneIndex: 0,
  isPlayingTimeline: false,
  timelineCurrentTime: 0,
  timelineDuration: 110,
  activeLyricIndex: 0,
  clapCount: 0,
  projectsList: [initialProject],
  
  listeners: [],
  subscribe(fn) {
    this.listeners.push(fn);
  },
  notify() {
    this.listeners.forEach(fn => fn(this));
  },
  setRoute(route) {
    this.currentRoute = route;
    this.notify();
  },
  updateProject(newProj) {
    this.currentProject = { ...this.currentProject, ...newProj };
    this.notify();
  }
};
