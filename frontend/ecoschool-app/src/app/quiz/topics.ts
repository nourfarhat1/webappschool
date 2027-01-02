// Icon and name of each topic, shared by the game and the Questions tab
const ICONS: Record<string, string> = {
  WATER: 'M32 8C22 22 14 30 14 40a18 18 0 0 0 36 0C50 30 42 22 32 8z',
  WASTE: 'M14 20h36l-4 34a4 4 0 0 1-4 4H22a4 4 0 0 1-4-4zM10 10h16l3-4h6l3 4h16v6H10z',
  ENERGY: 'M36 4 12 36h16l-4 24 26-34H33z',
};
const LEAF = 'M10 54C6 24 24 8 56 8c0 32-14 48-38 42l-4 8z';

export function topicIcon(topic: string) { return ICONS[topic] ?? LEAF; }
export function topicLabel(topic: string) { return topic ? topic.charAt(0).toUpperCase() + topic.slice(1).toLowerCase() : 'Other'; }
