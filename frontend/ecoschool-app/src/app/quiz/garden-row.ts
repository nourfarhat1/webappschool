import { Component, computed, input } from '@angular/core';

// One plant per question. Empty = not answered, flower = correct, sprout = wrong.
@Component({
  selector: 'app-garden-row',
  template: `
    <div class="row" role="img" [attr.aria-label]="label()">
      @for (plant of plants(); track $index) {
        <svg viewBox="0 0 80 120" [class.now]="$index === results().length">
          @if (plant !== 'empty') {
            <g class="grow">
              @if (plant === 'flower') {
                <path class="stem" d="M40 104V46" />
                <path class="leaf" d="M40 88C26 88 18 80 16 70c13 0 22 6 24 18zM40 78c14 0 21-7 23-17-13 0-21 6-23 17z" />
                @for (angle of petals; track angle) {
                  <ellipse class="petal" cx="40" cy="17" rx="7.5" ry="13" [attr.transform]="'rotate(' + angle + ' 40 34)'" />
                }
                <circle class="heart" cx="40" cy="34" r="11" />
                <path class="face" d="M36 32v1M44 32v1M35.5 37c2.5 3 6.5 3 9 0" />
              } @else {
                <path class="stem" d="M40 104V78" />
                <path class="leaf" d="M40 82C28 82 21 75 20 65c12 0 19 6 20 17zM40 82c12 0 19-7 20-17-12 0-19 6-20 17z" />
              }
            </g>
          }
          <path class="mound" d="M10 112c4-12 16-16 30-16s26 4 30 16z" />
        </svg>
      }
    </div>
  `,
  styles: `
    .row { display: flex; justify-content: center; gap: clamp(0px, 2vw, 22px); }
    svg { width: clamp(44px, 12vw, 92px); height: auto; stroke: none; fill: none; display: block; }
    .stem { stroke: #2c8a4b; stroke-width: 5; stroke-linecap: round; }
    .leaf { fill: #3fae62; }
    .petal { fill: #ffd166; stroke: #eeb32f; stroke-width: 1; }
    .heart { fill: #8a4f2a; }
    .face { stroke: #fff; stroke-width: 2.2; stroke-linecap: round; }
    .mound { fill: #6a3f25; }
    .now .mound { fill: #a9693f; }
    .grow { transform-origin: 40px 108px; animation: grow .55s cubic-bezier(.3, 1.5, .5, 1); }
    @keyframes grow { from { transform: scale(.05); } }
  `,
})
export class GardenRow {
  results = input.required<boolean[]>();
  total = input.required<number>();
  petals = [0, 45, 90, 135, 180, 225, 270, 315];

  plants = computed(() =>
    Array.from({ length: this.total() }, (_, i) => {
      const result = this.results()[i];
      return result === undefined ? 'empty' : result ? 'flower' : 'sprout';
    }),
  );
  label = computed(() => `${this.results().filter(Boolean).length} flowers, ${this.results().length} of ${this.total()} answered`);
}
