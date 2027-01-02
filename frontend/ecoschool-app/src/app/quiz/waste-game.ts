import { Component, computed, inject, output, signal } from '@angular/core';
import { AnswerResult, Bin, QuizApi, WasteItem, errorText } from './quiz-api';

// Small pictures for the objects, found from a word in their name
const PICTURES: [string, string][] = [
  ['banana', '🍌'], ['apple', '🍎'], ['orange', '🍊'], ['bread', '🍞'], ['egg', '🥚'],
  ['newspaper', '📰'], ['cardboard', '📦'], ['book', '📓'], ['paper', '📄'],
  ['shampoo', '🧴'], ['jar', '🍯'], ['juice', '🍾'], ['water', '🥤'], ['bottle', '🍾'],
];

interface Answer { chosen: Bin; result?: AnswerResult; }

@Component({
  selector: 'app-waste-game',
  templateUrl: './waste-game.html',
  styleUrl: './games.css',
})
export class WasteGame {
  private api = inject(QuizApi);
  menu = output<void>();

  bins: { id: Bin; label: string }[] = [
    { id: 'PLASTIC', label: 'Plastic' },
    { id: 'PAPER', label: 'Paper' },
    { id: 'FOOD', label: 'Food' },
    { id: 'GLASS', label: 'Glass' },
  ];
  items = signal<WasteItem[]>([]);
  index = signal(0);
  answers = signal<Answer[]>([]);
  over = signal<Bin | null>(null);
  loading = signal(true);
  error = signal('');

  item = computed<WasteItem | undefined>(() => this.items()[this.index()]);
  // The answer already given to the object on screen, if there is one
  current = computed<Answer | undefined>(() => this.answers()[this.index()]);
  result = computed(() => this.current()?.result);
  score = computed(() => this.answers().filter((a) => a.result?.correct).length);
  finished = computed(() => this.items().length > 0 && this.index() >= this.items().length);

  constructor() { this.start(); }

  start() {
    this.loading.set(true);
    this.error.set('');
    this.api.wasteGame(8).subscribe({
      next: (list) => {
        this.index.set(0);
        this.answers.set([]);
        this.items.set(list);
        this.loading.set(false);
      },
      error: (e) => { this.loading.set(false); this.error.set(errorText(e)); },
    });
  }

  // Called when a bin is clicked, or when the object is dropped on it
  put(bin: Bin) {
    this.over.set(null);
    const item = this.item();
    if (!item || this.current()) return;
    const before = this.answers();
    this.error.set('');
    this.answers.set([...before, { chosen: bin }]);
    this.api.sort(item.id, bin).subscribe({
      next: (result) => {
        this.answers.set([...before, { chosen: bin, result }]);
        setTimeout(() => document.getElementById('waste-next')?.focus());
      },
      error: (e) => { this.answers.set(before); this.error.set(errorText(e)); },
    });
  }

  drag(event: DragEvent) { event.dataTransfer?.setData('text/plain', this.item()?.name ?? ''); }
  hover(event: DragEvent, bin: Bin) { event.preventDefault(); this.over.set(bin); }
  drop(event: DragEvent, bin: Bin) { event.preventDefault(); this.put(bin); }

  next() { this.index.update((i) => i + 1); }
  previous() { this.error.set(''); this.index.update((i) => i - 1); }

  state(bin: Bin): string {
    const r = this.result();
    if (!r) return this.over() === bin ? 'over' : '';
    if (bin === r.correctAnswer) return 'right';
    return bin === this.current()?.chosen ? 'wrong' : 'faded';
  }

  binName(id: string) { return this.bins.find((b) => b.id === id)?.label.toLowerCase() ?? id; }
  picture(name: string) { return PICTURES.find(([word]) => name.toLowerCase().includes(word))?.[1] ?? '♻️'; }
}
