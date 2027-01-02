import { Component, computed, inject, signal } from '@angular/core';
import { GardenRow } from './garden-row';
import { AnswerResult, PlayOption, PlayQuestion, QuizApi, errorText } from './quiz-api';
import { topicIcon, topicLabel } from './topics';

interface Answer { chosen: number; result?: AnswerResult; }

@Component({
  selector: 'app-quiz-game',
  imports: [GardenRow],
  templateUrl: './quiz-game.html',
  styleUrl: './games.css',
})
export class QuizGame {
  private api = inject(QuizApi);
  private topic?: string;

  topics = signal<{ name: string; label: string; icon: string; count: number }[]>([]);
  questions = signal<PlayQuestion[]>([]);
  index = signal(0);
  answers = signal<Answer[]>([]);
  loading = signal(true);
  error = signal('');

  question = computed<PlayQuestion | undefined>(() => this.questions()[this.index()]);
  finished = computed(() => this.questions().length > 0 && this.index() >= this.questions().length);
  // The answer already given to the question on screen, if there is one
  current = computed<Answer | undefined>(() => this.answers()[this.index()]);
  result = computed(() => this.current()?.result);
  results = computed(() => this.answers().flatMap((a) => (a.result ? [a.result.correct] : [])));
  score = computed(() => this.results().filter(Boolean).length);

  constructor() { this.loadTopics(); }

  // Reads the topics from the questions, so a new topic appears by itself
  loadTopics() {
    this.questions.set([]);
    this.answers.set([]);
    this.index.set(0);
    this.loading.set(true);
    this.error.set('');
    this.api.play(1000).subscribe({
      next: (all) => {
        const counts = new Map<string, number>();
        all.forEach((q) => counts.set(q.topic, (counts.get(q.topic) ?? 0) + 1));
        this.topics.set([...counts].sort().map(([name, count]) => ({
          name, count, label: topicLabel(name), icon: topicIcon(name),
        })));
        this.loading.set(false);
      },
      error: (e) => this.fail(e),
    });
  }

  start(topic?: string) {
    this.topic = topic;
    this.error.set('');
    this.api.play(5, topic).subscribe({
      next: (list) => {
        this.index.set(0);
        this.answers.set([]);
        this.questions.set(list);
      },
      error: (e) => this.fail(e),
    });
  }
  previous() { this.error.set(''); this.index.update((i) => i - 1); }
  again() { this.start(this.topic); }

  choose(option: PlayOption) {
    if (this.current()) return;
    const before = this.answers();
    this.error.set('');
    this.answers.set([...before, { chosen: option.id }]);
    this.api.answer(this.question()!.id, option.id).subscribe({
      next: (result) => {
        this.answers.set([...before, { chosen: option.id, result }]);
        setTimeout(() => document.getElementById('quiz-next')?.focus());
      },
      error: (e) => { this.answers.set(before); this.fail(e); },
    });
  }

  next() { this.index.update((i) => i + 1); }

  state(option: PlayOption): string {
    const r = this.result();
    if (!r) return '';
    if (option.id === this.current()?.chosen) return r.correct ? 'right' : 'wrong';
    return option.optionText === r.correctAnswer ? 'right' : 'faded';
  }

  message() {
    const ratio = this.score() / this.questions().length;
    if (ratio === 1) return 'Your whole garden is in bloom!';
    if (ratio >= 0.6) return 'What a lovely garden!';
    return 'Your garden is growing. Play again to see more flowers!';
  }

  private fail(e: any) { this.loading.set(false); this.error.set(errorText(e)); }
}
