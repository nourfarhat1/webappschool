import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Option, Question, QuestionType, QuizApi, errorText } from './quiz-api';
import { topicIcon, topicLabel } from './topics';

// The coordinator's table: add, edit and delete questions
@Component({
  selector: 'app-question-manager',
  imports: [FormsModule],
  templateUrl: './question-manager.html',
  styleUrl: './question-manager.css',
})
export class QuestionManager {
  private api = inject(QuizApi);
  private keys = new WeakMap<Option, number>();
  private lastKey = 0;

  questions = signal<Question[]>([]);
  draft = signal<Question | null>(null);
  query = signal('');
  topic = signal('');
  icon = topicIcon;
  label = topicLabel;
  loading = signal(true);
  busy = signal(false);
  error = signal('');
  formError = signal('');

  rows = computed(() => {
    const q = this.query().toLowerCase();
    return this.questions().filter((x) => (!this.topic() || x.topic === this.topic()) && `${x.topic} ${x.questionText}`.toLowerCase().includes(q));
  });
  topics = computed(() => [...new Set(['WATER', 'WASTE', 'ENERGY', ...this.questions().map((q) => q.topic)])]);

  // The topic buttons above the cards, with the number of questions in each
  filters = computed(() => {
    const counts = new Map<string, number>();
    this.questions().forEach((q) => counts.set(q.topic, (counts.get(q.topic) ?? 0) + 1));
    return [...counts].sort().map(([name, count]) => ({ name, count }));
  });

  constructor() { this.load(); }

  load() {
    this.error.set('');
    this.api.questions().subscribe({
      next: (list) => { this.questions.set(list); this.loading.set(false); if (!list.some((q) => q.topic === this.topic())) this.topic.set(''); },
      error: (e) => { this.loading.set(false); this.error.set(errorText(e)); },
    });
  }

  edit(question?: Question) {
    this.formError.set('');
    this.draft.set(question
      ? { ...question, explanation: question.explanation ?? '', options: question.options.map((o) => ({ ...o })) }
      : { topic: 'WATER', questionText: '', type: 'MULTIPLE_CHOICE', explanation: '', options: [this.blank(true), this.blank(), this.blank()] });
  }
  close() { this.draft.set(null); }

  changeType(d: Question, type: QuestionType) {
    d.type = type;
    d.options = type === 'TRUE_FALSE'
      ? [{ optionText: 'True', isCorrect: true }, { optionText: 'False', isCorrect: false }]
      : [this.blank(true), this.blank(), this.blank()];
  }
  addOption(d: Question) { d.options.push(this.blank()); }
  removeOption(d: Question, index: number) { d.options.splice(index, 1); }
  setCorrect(d: Question, index: number, value: boolean) {
    if (d.type === 'TRUE_FALSE') d.options.forEach((o, i) => (o.isCorrect = (i === index) === value));
    else d.options[index].isCorrect = value;
  }

  save(d: Question) {
    if (!d.options.some((o) => o.isCorrect)) { this.formError.set('Tick at least one correct answer.'); return; }
    this.busy.set(true);
    this.formError.set('');
    this.api.save({ ...d, topic: d.topic.trim().toUpperCase() }).subscribe({
      next: () => { this.busy.set(false); this.close(); this.load(); },
      error: (e) => { this.busy.set(false); this.formError.set(errorText(e)); },
    });
  }
  remove(q: Question) {
    if (!confirm(`Delete "${q.questionText}"?`)) return;
    this.api.remove(q.id!).subscribe({ next: () => this.load(), error: (e) => this.error.set(errorText(e)) });
  }

  // A stable name for each answer field, even when answers are added or removed
  key(o: Option) {
    if (!this.keys.has(o)) this.keys.set(o, ++this.lastKey);
    return this.keys.get(o)!;
  }

  private blank(isCorrect = false) { return { optionText: '', isCorrect }; }
}
