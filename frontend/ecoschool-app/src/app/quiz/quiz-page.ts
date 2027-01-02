import { Component, signal } from '@angular/core';
import { QuestionManager } from './question-manager';
import { QuizGame } from './quiz-game';
import { WasteGame } from './waste-game';

type Tab = 'play' | 'waste' | 'questions';

// The Quiz page: three tabs, one component for each
@Component({
  selector: 'app-quiz-page',
  imports: [QuizGame, WasteGame, QuestionManager],
  template: `
    <div class="tabs" role="group" aria-label="Quiz sections">
      @for (t of tabs; track t.id) {
        <button type="button" [class.on]="tab() === t.id" [attr.aria-pressed]="tab() === t.id" (click)="tab.set(t.id)">{{ t.label }}</button>
      }
    </div>
    @switch (tab()) {
      @case ('play') { <app-quiz-game /> }
      @case ('waste') { <app-waste-game (menu)="tab.set('play')" /> }
      @case ('questions') { <app-question-manager /> }
    }
  `,
  styles: `
    .tabs { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 14px; }
    .tabs button { padding: 8px 16px; font-weight: 600; }
    .tabs button.on { background: var(--accent); border-color: var(--accent); }
  `,
})
export class QuizPage {
  tabs: { id: Tab; label: string }[] = [
    { id: 'play', label: 'Play' },
    { id: 'waste', label: 'Sort the waste' },
    { id: 'questions', label: 'Questions' },
  ];
  tab = signal<Tab>('play');
}
