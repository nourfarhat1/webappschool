import { Component, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { EcoApiService } from './services/eco-api';
import { hasRole } from './core/keycloak';

@Component({
  selector: 'app-action-history',
  imports: [FormsModule],
  template: `
    <div class="panel table">
      <h2>Recorded actions</h2>
      <button type="button" (click)="load()">Refresh</button>
      @if (error()) { <p role="alert">{{ error() }}</p> }
      <table>
        <thead><tr><th>Date</th><th>Class</th><th>Type</th><th>Description</th><th>Points</th>@if (isTeacher) { <th>Actions</th> }</tr></thead>
        <tbody>
          @for (a of actions(); track a.id) {
            <tr><td>{{ a.actionDate }}</td><td>{{ className(a.classroomId) }}</td><td>{{ a.category }}</td><td>{{ a.description }}</td><td>{{ a.pointsEarned }}</td>
              @if (isTeacher) { <td><button type="button" (click)="edit(a)">Edit</button> <button type="button" (click)="remove(a)">Delete</button></td> }
            </tr>
          } @empty { <tr><td colspan="6">No actions yet.</td></tr> }
        </tbody>
      </table>
    </div>

    @if (draft(); as d) {
      <div class="shade" (click)="close()"></div>
      <form class="drawer" role="dialog" aria-modal="true" aria-label="Edit action" #f="ngForm" (ngSubmit)="save()">
        <h2>Edit action</h2>
        <label>Class <select name="classroomId" [(ngModel)]="d.classroomId" required>
          @for (c of classes(); track c.id) { <option [ngValue]="c.id">{{ c.schoolName }} - {{ c.className }}</option> }
        </select></label>
        <label>Type <select name="category" [(ngModel)]="d.category"><option value="WATER">Water</option><option value="WASTE">Waste</option><option value="ENERGY">Energy</option></select></label>
        <label>Description <input name="description" [(ngModel)]="d.description" required pattern=".*\\S.*" /></label>
        <label>Points <input type="number" name="pointsEarned" [(ngModel)]="d.pointsEarned" required min="1" /></label>
        <div><button class="primary" [disabled]="f.invalid">Save changes</button> <button type="button" (click)="close()">Cancel</button></div>
      </form>
    }
  `,
})
export class ActionHistory {
  private api = inject(EcoApiService);
  classes = input<any[]>([]);
  actions = signal<any[]>([]);
  error = signal('');
  draft = signal<any>(null);
  isTeacher = hasRole('TEACHER');

  constructor() { this.load(); }

  load() {
    this.error.set('');
    this.api.list<any[]>('actions').subscribe({
      next: (d) => this.actions.set([...d].reverse()),
      error: (e) => this.error.set(`Could not load actions (${e.status}).`),
    });
  }

  edit(a: any) { this.draft.set({ ...a }); }
  close() { this.draft.set(null); }

  save() {
    this.api.save('actions', this.draft()).subscribe({
      next: () => { this.close(); this.load(); },
      error: (e) => { this.close(); this.error.set(`Could not save the action (${e.status}).`); },
    });
  }

  remove(a: any) {
    if (!confirm(`Delete "${a.description}"?`)) return;
    this.api.remove('actions', a.id).subscribe({
      next: () => this.load(),
      error: (e) => this.error.set(`Could not delete the action (${e.status}).`),
    });
  }

  className(id: number) {
    const c = this.classes().find((x) => x.id === id);
    return c ? `${c.schoolName} - ${c.className}` : `Class ${id}`;
  }
}
