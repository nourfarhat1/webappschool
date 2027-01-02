import { Component, HostListener, inject, signal } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { EcoApiService } from './services/eco-api';
import { hasRole, keycloak } from './core/keycloak';

@Component({ selector: 'app-root', templateUrl: './app.html', standalone: false, styleUrl: './app.css' })
export class App {
  private api = inject(EcoApiService);
  private router = inject(Router);
  nav = [
    { id: 'overview', label: 'Overview', about: 'Programme totals and service health.', icon: 'M4 4h7v7H4zM13 4h7v7h-7zM4 13h7v7H4zM13 13h7v7h-7z' },
    { id: 'classes', label: 'Classes', about: 'Participating school classes.', icon: 'M3 20V9l9-5 9 5v11zM9 20v-6h6v6' },
    { id: 'rewards', label: 'Rewards', about: 'Badges and points by governorate.', icon: 'M12 3a6 6 0 1 0 0 12 6 6 0 0 0 0-12zM8 14l-1 7 5-3 5 3-1-7' },
    { id: 'activity', label: 'Activity', about: 'Record eco-actions and quiz results.', icon: 'M3 12h4l3-8 4 16 3-8h4' },
    { id: 'tips', label: 'Tips', about: 'Eco-friendly advice for schools.', icon: 'M9 18h6M10 21h4M12 3a6 6 0 0 0-3 11v1h6v-1a6 6 0 0 0-3-11z' },
    { id: 'predictor', label: 'Badge predictor', about: 'Estimate a class badge and its impact.', icon: 'M4 20V4M4 20h16M8 16l4-5 3 3 5-7' },
  ];
  page = signal(this.nav[0]);
  username = keycloak.tokenParsed?.['preferred_username'];
  logout() { keycloak.logout({ redirectUri: location.origin + '/' }); }
  canEdit() {
    if (this.page().id === 'tips') return hasRole('COORDINATOR');
    return this.page().id === 'classes' ? hasRole('SCHOOL_ADMIN') : hasRole('SCHOOL_ADMIN', 'COORDINATOR');
  }
  classes = signal<any[]>([]);
  rewards = signal<any[]>([]);
  tips = signal<any[]>([]);
  health = signal<[string, string][]>([]);
  errors = signal<Record<string, string>>({});
  toast = signal('');
  draft = signal<any>(null);
  prediction = signal<any>(null);
  busy = signal(false);
  query = '';
  badge = '';
  eco = { classroomId: null as number | null, category: 'WATER', description: '', pointsEarned: 10 };
  isTeacher = hasRole('TEACHER');
  recordAction() {
    this.api.save('actions', { ...this.eco, loggedById: keycloak.subject } as { id?: number }).subscribe({
      next: () => { this.eco.description = ''; this.notify('Action recorded'); },
      error: (e) => this.notify(this.message(e)),
    });
  }  quiz = 'Quiz completed with score 90%';
  ai: Record<string, number> = { student_count: 30, water_actions: 15, waste_actions: 20, energy_actions: 10, avg_quiz_score: 85 };
  aiFields = [['student_count', 'Students'], ['water_actions', 'Water actions'], ['waste_actions', 'Waste actions'], ['energy_actions', 'Energy actions'], ['avg_quiz_score', 'Average quiz score (%)']];
  private timer?: ReturnType<typeof setTimeout>;

  constructor() {
    this.router.events.subscribe((e) => {
      if (!(e instanceof NavigationEnd)) return;
      this.page.set(this.nav.find((n) => e.urlAfterRedirects === '/' + n.id) ?? this.nav[0]);
      this.draft.set(null);
      this.query = this.badge = '';
    });
    this.load();
  }

  load() {
    this.errors.set({});
    this.api.list<any[]>('classes').subscribe({ next: (d) => this.classes.set(d), error: (e) => this.fail('classes', e) });
    this.api.list<any[]>('tips').subscribe({ next: (d) => this.tips.set(d), error: (e) => this.fail('tips', e) });
    this.api.list<any[]>('rewards').subscribe({ next: (d) => this.rewards.set(d), error: (e) => this.fail('rewards', e) });
    this.api.list<Record<string, string>>('rewards/test/clients').subscribe({ next: (d) => this.health.set(Object.entries(d)), error: (e) => this.fail('health', e) });
  }

  private message(e: any) {
    if (e.status === 401) return 'You are not signed in. Sign in, then retry.';
    if (e.status === 403) return 'Your role does not allow this.';
    return `The request failed (${e.status || 'no response'}). Check that the gateway and service are running.`;
  }
  private fail(key: string, e: any) { this.errors.update((x) => ({ ...x, [key]: this.message(e) })); }
  notify(text: string) {
    clearTimeout(this.timer);
    this.toast.set(text);
    this.timer = setTimeout(() => this.toast.set(''), 5000);
  }

  rows() {
    const q = this.query.toLowerCase();
    if (this.page().id === 'tips') return this.tips().filter((t) => `${t.title} ${t.category}`.toLowerCase().includes(q));
    const list = this.page().id === 'classes' ? this.classes() : this.rewards().filter((r) => !this.badge || r.badge === this.badge);
    return list.filter((r) => `${r.schoolName ?? r.rewardName} ${r.className ?? ''} ${r.governorate}`.toLowerCase().includes(q));
  }
  students() { return this.classes().reduce((n, c) => n + c.studentCount, 0); }
  activeRewards() { return this.rewards().filter((r) => r.active).length; }

  edit(row?: any) {
    const tip = this.page().id === 'tips';
    this.draft.set(row ? { ...row } : tip ? { category: 'WATER' } : this.page().id === 'classes' ? { studentCount: 30 } : { points: 100, badge: 'BRONZE', active: true });
  }
  @HostListener('document:keydown.escape') close() { this.draft.set(null); }

  save() {
    const path = this.page().id;
    this.busy.set(true);
    this.api.save(path, this.draft()).subscribe({
      next: () => { this.busy.set(false); this.close(); this.notify('Changes saved'); this.load(); },
      error: (e) => { this.busy.set(false); this.notify(this.message(e)); },
    });
  }
  remove(row: any) {
    if (!confirm(`Delete ${row.title ?? row.rewardName ?? row.schoolName + ', ' + row.className}?`)) return;
    this.api.remove(this.page().id, row.id).subscribe({
      next: () => { this.notify('Deleted'); this.load(); },
      error: (e) => this.notify(this.message(e)),
    });
  }
  publish(path: string, text: string) {
    this.api.publish(path, text).subscribe({ next: () => this.notify('Event sent'), error: (e) => this.notify(this.message(e)) });
  }
  predict() {
    this.busy.set(true);
    this.prediction.set(null);
    this.api.predict(this.ai).subscribe({
      next: (r) => { this.busy.set(false); this.prediction.set(r); },
      error: (e) => { this.busy.set(false); this.notify(this.message(e)); },
    });
  }
}
