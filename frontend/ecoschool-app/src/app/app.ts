import { Component } from '@angular/core';
import { EcoApiService } from './services/eco-api';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  standalone: false,
  styleUrl: './app.css'
})
export class App {
  title = 'EcoSchool TN Dashboard';

  schools: any[] = [];
  actions: any[] = [];
  rewards: any[] = [];
  prediction: any = null;

  statusMessage = '';
  errorMessage = '';

  // Form data for Python AI Predictor
  aiInput = {
    student_count: 120,
    water_actions: 15,
    waste_actions: 20,
    energy_actions: 10,
    avg_quiz_score: 85
  };

  constructor(private ecoApi: EcoApiService) {}

  loadSchools(): void {
    this.clearMessages();
    this.ecoApi.getSchools().subscribe({
      next: (data) => {
        this.schools = [data];
        this.statusMessage = `School response: ${data}`;
      },
      error: (err) => this.handleError('Schools', err)
    });
  }

  loadActions(): void {
    this.clearMessages();
    this.ecoApi.getActions().subscribe({
      next: (data) => {
        this.actions = [data];
        this.statusMessage = `Action response: ${data}`;
      },
      error: (err) => this.handleError('Actions', err)
    });
  }

  loadRewards(): void {
    this.clearMessages();
    this.ecoApi.getRewards().subscribe({
      next: (data) => {
        this.rewards = [data];
        this.statusMessage = `Reward response: ${data}`;
      },
      error: (err) => this.handleError('Rewards', err)
    });
  }
  runPrediction(): void {
    this.clearMessages();
    this.ecoApi.predictBadge(this.aiInput).subscribe({
      next: (res) => {
        this.prediction = res;
        this.statusMessage = 'AI prediction received via Gateway!';
      },
      error: (err) => this.handleError('AI Predictor', err)
    });
  }

  private clearMessages(): void {
    this.statusMessage = '';
    this.errorMessage = '';
  }

  private handleError(service: string, err: any): void {
    if (err.status === 401) {
      this.errorMessage = `${service}: 401 Unauthorized (Missing or invalid token)`;
    } else if (err.status === 403) {
      this.errorMessage = `${service}: 403 Forbidden (Wrong role)`;
    } else {
      this.errorMessage = `${service} error (${err.status}): ${err.message || 'Check Gateway / CORS'}`;
    }
  }
}
